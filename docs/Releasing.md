# Releasing Oops (Self-Update Artifact Contract)

The in-app updater (`Settings → About & support`) discovers updates from GitHub Releases on
`oops-browser/oops`. Pre-releases (`v*` tags) are built and published by
`.github/workflows/release.yml`; this document defines the stable release contract the in-app
updater relies on.

## Tag and version convention

- Stable release tags: `android-v<major>.<minor>.<patch>` (for example `android-v0.2.0`), matching
  `app/build.gradle.kts` `versionName` with the `android-v` prefix.
- Only stable releases are offered: the GitHub release must be published (`draft = false`) and
  not marked prerelease (`prerelease = false`). Prerelease/draft tags and any tag not matching the
  configured `APP_UPDATE_TAG_PREFIX` + strict `major.minor.patch` are ignored.
- Bump `versionName` (and `versionCode`) before tagging. Version comparison is strict semantic
  `major.minor.patch`; downgrades and same-version releases are never offered.
- Single stable channel only; there is no nightly or beta channel in the app.

## Release artifacts

For the default `arm64-v8a` release APK (or per-ABI builds with `oops.abiTarget`), publish both
assets on the GitHub release:

```text
Oops-<versionName>.apk
Oops-<versionName>.apk.sha256
```

(The in-app updater also accepts `Oops-<versionName>-<abi>.apk` if multi-ABI assets are published.)

Example for `versionName = 0.2.0`:

```text
Oops-0.2.0.apk
Oops-0.2.0.apk.sha256
```

- Asset names must use the configured `APP_UPDATE_ASSET_PREFIX` (default `Oops`) and exact
  version name and ABI strings.
- APK assets must be non-empty and downloadable over `https://`.
- The `.sha256` asset contains the SHA-256 of the APK as 64 lowercase hex digits (optionally
  followed by whitespace and the filename, e.g. `<hex>  Oops-0.2.0-arm64-v8a.apk`).
- GitHub's own asset `digest` (`sha256:<hex>`) is accepted as an additional/alternative checksum
  source. If both the `.sha256` asset and GitHub digest are present, they must agree; otherwise
  verification fails and the downloaded APK is deleted.
- A release missing a matching ABI APK or any checksum source is not offered; the client reports
  "No compatible update available" for a newer stable release without a compatible asset pair.

## Signing continuity

Published APKs must be signed with the same stable release signing key used by installed Oops
builds. Otherwise Android's PackageInstaller rejects the update with a signature/package
mismatch (surfaced in the row as an installer failure).

- Keep the release keystore outside version control (never commit `*.jks`/`*.keystore` or
  passwords; they are ignored by `.gitignore`).
- Store the keystore and passwords only in maintainer custody / CI secrets.
- For local release testing, configure the signing key via Gradle properties in
  `local.properties` or `~/.gradle/gradle.properties`.

## Build configuration (never committed)

Oops uses Google's Secrets Gradle Plugin. Client keys and release config live in the root
`secrets.properties` (gitignored); `local.defaults.properties` is tracked with inert telemetry
placeholders and public legal/contact/update defaults. `debug.properties` and
`benchmark.properties` override telemetry values with inert placeholders. Optional per-variant
overrides use `<buildType>.properties` (for example `release.properties`, gitignored).

| `secrets.properties` key | Notes |
|---|---|
| `TELEMETRY_INGEST_URL` | Telemetry Supabase project base `https://` URL |
| `TELEMETRY_INGEST_KEY` | Publishable/anon key only; service-role/secret keys and placeholders are rejected for release |
| `TELEMETRY_ENVIRONMENT` | `production` (default for release) |
| `APP_UPDATE_REPOSITORY` | Default `oops-browser/oops` |
| `APP_UPDATE_TAG_PREFIX` | Default `android-v` |
| `APP_UPDATE_ASSET_PREFIX` | Default `Oops` |
| `TERMS_PRIVACY_URL` | Public default in `local.defaults.properties` |
| `CONTACT_TEAM_EMAIL` | Public default in `local.defaults.properties` |

The optional `oops.selfUpdateEnabled` boolean can still be set via Gradle property,
`OOPS_SELF_UPDATE_ENABLED`, or `local.properties`; it defaults to `true` for release.

Debug and benchmark builds always inject `TELEMETRY_ENABLED=false` and
`SELF_UPDATE_ENABLED=false` with inert telemetry URL/key placeholders; they never transmit
telemetry and never show the update row or contact GitHub.

## Publish checklist

1. Bump `versionName` / `versionCode` in `app/build.gradle.kts` and commit.
2. Build signed release APK(s) for each supported ABI and verify they are signed with the stable
   release key.
3. Generate checksum file(s):

   ```powershell
   $hash = (Get-FileHash "Oops-0.2.0-arm64-v8a.apk" -Algorithm SHA256).Hash.ToLower()
   "$hash  Oops-0.2.0-arm64-v8a.apk" | Set-Content -NoNewline "Oops-0.2.0-arm64-v8a.apk.sha256"
   ```

4. Create a GitHub Release with tag `android-v0.2.0`, mark it **not** a draft and **not** a
   prerelease, and upload every APK plus its matching `.apk.sha256` asset.
5. Verify the release metadata via the GitHub API (draft/prerelease false, asset names/sizes).
6. On a device with an older signed release installed, open Settings → About & support and
   confirm the update row offers the new version, downloads via DownloadManager, verifies the
   checksum, and hands off to Android's installer.
