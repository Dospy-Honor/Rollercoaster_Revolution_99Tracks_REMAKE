This directory is for your own original game file when running the optional desktop verifier.

Run `python tools/import_game.py PATH_TO_YOUR_JAR` from the project root.
The importer validates the exact v1.1.17 S60v5 SHA-256 before staging it.
`original.jar` and generated data are ignored by Git and must not be committed.

The public Android APK does not require this directory at build time.
On first launch, select your own JAR on your phone. It is converted locally
and retained in the app's private storage; no network upload is involved.
