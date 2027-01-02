#!/usr/bin/env python3
"""Verify signed candidate and stable APK independently, without a signing key."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import subprocess

parser=argparse.ArgumentParser()
for name in ("aapt","apksigner","zipalign"):
    parser.add_argument("--"+name,required=True)
a=parser.parse_args()

def run(*args):
    return subprocess.check_output(args,text=True,stderr=subprocess.STDOUT)

def verify(folder,version,code):
    folder=Path(folder)
    name="Numera-"+version+".apk"
    apk=folder/name
    manifest=json.loads((folder/"update.json").read_text())
    sha=hashlib.sha256(apk.read_bytes()).hexdigest()
    assert manifest==dict(packageName="es.koalasan.numera",versionName=version,versionCode=code,apkName=name,sha256=sha),manifest
    badging=run(a.aapt,"dump","badging",str(apk))
    m=re.search(r"^package: name='([^']+)' versionCode='([^']+)' versionName='([^']+)'",badging,re.M)
    assert m and m.groups()==("es.koalasan.numera",str(code),version),badging
    assert "application-debuggable" not in badging
    cert=run(a.apksigner,"verify","--print-certs",str(apk))
    fingerprint=re.findall(r"Signer #\d+ certificate SHA-256 digest: ([0-9a-fA-F]+)",cert)
    assert len(fingerprint)==1 and len(fingerprint[0])==64,cert
    if version=="0.1.3":
        run(a.zipalign,"-c","-P","16","4",str(apk))
    return dict(manifest=manifest,certificateSha256=fingerprint[0].lower(),sizeBytes=apk.stat().st_size)

old=verify("previous","0.1.2",3)
new=verify("candidate","0.1.3",4)
assert old["certificateSha256"]==new["certificateSha256"],"APK signer changed"
assert old["manifest"]["sha256"]=="b1b102a91ae5f523b5221653de4b0132d0e571e5e29d9b571f3161f58f258ce6"
evidence=dict(previous=old,candidate=new,sameSigner=True,completeManifestValidated=True,signingRun=53296665423)
Path("upgrade-evidence/asset-verification.json").write_text(json.dumps(evidence,indent=2)+"\n")
print(json.dumps(evidence))
