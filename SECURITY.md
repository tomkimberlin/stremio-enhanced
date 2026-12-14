# Safe testing and reports

The source check runs offline. If you choose `--base`, use a local file outside this repository. No command needs root, a device connection, account access or a security-setting change.

Compare the archive’s SHA-256 with a separately trusted value before running source. `SHA256SUMS` detects changes relative to the included inventory. It cannot establish who produced an archive.

With both the source ZIP and its `.sha256` file in one folder, use the following command on macOS. Check the printed hash against the value you received separately. The second command checks for a damaged or incomplete download.

```sh
shasum -a 256 Stremio-Enhanced-0.1.0-rc.1-source.zip
shasum -a 256 -c Stremio-Enhanced-0.1.0-rc.1-source.zip.sha256
```

Stop if either check fails. Extract the ZIP into its own directory. Keep the checksum inventory in that folder.

For a reproducible report, include only the source version, operating system, Java and Python major versions, and a short description using invented track names. Never include credentials, signing files, full console logs, media, account codes, user profiles, app packages or private network details. Keep sensitive reports private.
