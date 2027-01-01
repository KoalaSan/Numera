# Privacy — Numera

Numera is a free-software derivative of Unitto. Its calculator, conversion, history and preferences are based on the upstream app; this fork has its own Android application ID and its own local app storage. It does not import the original installation automatically. See [the upstream privacy information](https://sadellie.github.io/unitto/privacy) for the inherited features and external exchange-rate service.

The added native updater checks the public release metadata for `KoalaSan/Numera` on GitHub over HTTPS. This feature does not send calculation history, preferences or notes to GitHub. Network infrastructure and GitHub can process technical connection information such as IP addresses. Downloading and installing an update requires user action and Android's installation approval. The Android installer verifies app identity and signature compatibility.

## Optional diagnostics

In About → Report a problem, users can write a report and optionally include bounded crash classifications (exception class and code frame names with line numbers). No Logcat, exception messages, calculations, clipboard or personal application data are collected. The device keeps only a few local summaries; the reporting dialog can clear them. The diagnostics inclusion checkbox is off by default. The report must be reviewed before opening a prefilled GitHub issue; the user decides whether to publish it. Diagnostic reports may be public and should never contain private information. No GitHub token or automatic upload is used.
