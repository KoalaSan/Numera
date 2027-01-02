#!/usr/bin/env python3
"""Real stable APK replacement smoke test on an isolated Android emulator."""
import hashlib
import json
from pathlib import Path
import re
import subprocess
import time
import xml.etree.ElementTree as ET

PKG = "es.koalasan.numera"
ACTIVITY = PKG + "/com.sadellie.unitto.MainActivity"
OUT = Path("upgrade-evidence")
OUT.mkdir(exist_ok=True)
PREF = "/data/user/0/" + PKG + "/files/datastore/settings.preferences_pb"
KEY = b"STARTING_SCREEN_PREF_KEY"
ROUTE = b"converter_route"

def run(*cmd):
    p = subprocess.run(cmd, check=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    return p.stdout

def adb(*cmd):
    return run("adb", *cmd)

def snapshot(name):
    (OUT / (name + ".png")).write_bytes(adb("exec-out", "screencap", "-p"))

def ui():
    adb("shell", "uiautomator", "dump", "/sdcard/numera-test-ui.xml")
    return ET.fromstring(adb("shell", "cat", "/sdcard/numera-test-ui.xml"))

def nodes(tree, needle):
    return [n for n in tree.iter("node") if n.get("package")==PKG and
        (needle.casefold() in n.get("text","").casefold() or
         needle.casefold() in n.get("content-desc","").casefold())]

def wait_node(label, timeout=40):
    until = time.monotonic() + timeout
    while time.monotonic() < until:
        try:
            tree = ui()
            matches = nodes(tree, label)
            if matches:
                return matches[0]
        except (subprocess.CalledProcessError, ET.ParseError):
            pass
        time.sleep(0.7)
    raise RuntimeError("UI did not expose " + label)

def tap(label):
    n = wait_node(label)
    coords = list(map(int,re.findall(r"\d+", n.get("bounds",""))))
    assert len(coords)==4 and coords[0]<coords[2] and coords[1]<coords[3], n.attrib
    adb("shell","input","tap",str((coords[0]+coords[2])//2),str((coords[1]+coords[3])//2))
    time.sleep(0.5)

def boot():
    adb("shell", "am","force-stop",PKG)
    output=adb("shell","am","start","-W","-a","android.intent.action.MAIN","-c","android.intent.category.LAUNCHER","-n",ACTIVITY).decode()
    assert "Status: ok" in output, output
    wait_node("Open menu")

def package_info(expected_code, expected_name):
    dump = adb("shell","dumpsys","package",PKG).decode()
    values={}
    for prop in ("versionCode","versionName","firstInstallTime","lastUpdateTime"):
        m=re.search(r"^\s*"+prop+r"=([^\r\n]+)",dump,re.M)
        assert m, prop
        values[prop] = m[1].split(" ")[0] if prop=="versionCode" else m[1]
    assert values["versionCode"]==str(expected_code), values
    assert values["versionName"]==expected_name, values
    return values

def read_pref():
    # The disposable emulator contains no user data. Read the actual preference
    # written by the old UI; never inject preferences or overwrite the datastore.
    for _ in range(10):
        try:
            b=adb("exec-out","cat",PREF)
            if KEY in b and ROUTE in b:
                return b
        except subprocess.CalledProcessError:
            pass
        time.sleep(1)
    raise RuntimeError("Existing preference was not written by Settings")

try:
    adb("root")
    adb("wait-for-device")
    assert adb("shell","id","-u").strip() == b"0", "Need disposable userdebug emulator for read-only preference inspection"
    adb("shell","wm","size","1080x1920")
    adb("shell","wm","density","420")
    adb("shell","input","keyevent","82")
    output=adb("install","previous/Numera-0.1.1.apk").decode()
    assert "Success" in output,output
    before=package_info(2,"0.1.1")
    boot()
    snapshot("01-old-first-launch")
    tap("Open menu")
    tap("Settings")
    tap("Starting screen")
    tap("Unit converter")
    snapshot("02-old-starting-screen-selected")
    old_pref=read_pref()
    adb("shell","am","force-stop",PKG)
    time.sleep(2)
    # No uninstall, no clear-data: Android itself must accept replacement.
    output=adb("install","-r","candidate/Numera-0.1.2.apk").decode()
    assert "Success" in output,output
    after=package_info(3,"0.1.2")
    assert before["firstInstallTime"]==after["firstInstallTime"], (before,after)
    assert before["lastUpdateTime"]!=after["lastUpdateTime"], (before,after)
    preserved_before_start=read_pref()
    assert old_pref==preserved_before_start, "Existing datastore bytes changed during APK replacement"
    boot()
    snapshot("03-upgraded-normal-launch")
    t=ui()
    assert not nodes(t,"Where would you like to start?") and not nodes(t,"Welcome"), "Onboarding appeared on upgrade"
    read_pref()
    # A second normal cold launch must also skip the welcome.
    boot()
    t=ui()
    assert not nodes(t,"Where would you like to start?") and not nodes(t,"Welcome"), "Onboarding appeared on relaunch"
    snapshot("04-upgraded-cold-relaunch")
    new_pref=read_pref()
    proof={"oldPackage":before,"newPackage":after,"apkReplaceAccepted":True,
           "firstInstallTimePreserved":True,"datastoreBytesIdenticalImmediatelyAfterInstall":True,
           "startingScreen":"converter_route","preferencePreservedAfterNormalLaunch":True,
           "welcomeAbsentAfterUpgradeAndRelaunch":True,
           "oldPreferenceSha256":hashlib.sha256(old_pref).hexdigest(),
           "newPreferenceSha256":hashlib.sha256(new_pref).hexdigest()}
    (OUT/"device-verification.json").write_text(json.dumps(proof,indent=2)+"\n")
    print(json.dumps(proof))
finally:
    try:
        snapshot("99-last-screen")
        (OUT/"last-ui.xml").write_bytes(adb("shell","cat","/sdcard/numera-test-ui.xml"))
        (OUT/"device-log.txt").write_bytes(adb("logcat","-d","-t","500"))
    except subprocess.CalledProcessError:
        pass
