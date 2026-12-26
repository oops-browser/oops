# Security Policy

Report security issues **in private**: [open a GitHub Security Advisory](https://github.com/oops-browser/oops/security/advisories/new).
Please do **not** open a public issue or pull request for vulnerabilities. If you cannot use GitHub advisories, email [`oopsbrowser@proton.me`](mailto:oopsbrowser@proton.me) with **Security** in the subject line.

## Supported Versions

Oops is in early alpha. Only the latest release (`0.1.0-alpha.1`) and `main` receive fixes.

## What Oops Promises

- **Engine & data boundaries:** GeckoView stays isolated inside `:core:browser`; feature modules do not bypass repository boundaries to touch raw databases or network internals.
- **No automatic cloud backup of app data:** `android:allowBackup="false"` is set in `app/src/main/AndroidManifest.xml`.
- **Internal components stay private:** `DownloadForegroundService`, `AppUpdateInstallReceiver`, and `FileProvider` are all declared `android:exported="false"`.
- **Verified self-updates:** On signed release builds, the updater checks `https://` stable GitHub releases only (ignoring drafts and prereleases), requires a SHA-256 checksum (failing if a `.sha256` asset and GitHub digest disagree), compares hashes in constant time, deletes mismatched APKs, and installs through Android's `PackageInstaller` (which enforces signing continuity).
- **Scoped, anonymous telemetry (release builds only):**
  - Can be turned off under **Settings → Privacy & security → Data collection → Usage and technical data**.
  - Allow-lists only 6 event types: `app_launched`, `perf_launch`, `app_crashed`, `app_background_evicted`, `telemetry_preference_toggled`, and `usage_counts`.
  - Never includes browsing URLs, search queries, or personal info.
  - Writes to an insert-only Supabase table (`public.telemetry_events`) with forced RLS, column-level `INSERT` only for `anon` (no `SELECT`, `UPDATE`, or `DELETE`), CHECK constraints (including ≤ 2048-byte payloads and timestamp bounds), and 180-day auto-purge via `pg_cron`.
- **Non-release isolation:** `debug` and `benchmark` builds always compile with `TELEMETRY_ENABLED=false`, `SELF_UPDATE_ENABLED=false`, and inert telemetry placeholders.
- **No privileged backend secrets in builds:** Release builds reject placeholders and Supabase `service_role`/secret keys at configuration time.

A way around any of these — leaking URLs, searches, or history into telemetry, bypassing update checksum verification, exposing private app components, or sneaking privileged secrets into APKs — is a security vulnerability.

## What Is On Purpose

- **Release telemetry is default-on (opt-out).** Sending the 6 allow-listed anonymous events described above until the user toggles it off is documented and intentional.
- **The Supabase publishable/anon key is inside release APKs.** Client-injected keys can always be extracted from an APK. Security is enforced by Postgres RLS, column-level grants, and table CHECK constraints — not key secrecy.
- **Direct-insert telemetry has no Edge Function or server-side rate limiter.** Abuse is bounded by CHECK constraints and the Supabase Free plan's $0 ceiling (see [supabase/README.md](supabase/README.md)).
- **`RECORD_AUDIO` and `DETECT_SCREEN_CAPTURE` are declared in the manifest.** They support site microphone access prompts and the optional private-browsing screenshot-blocking feature.
- **Bundled third-party components:** Oops ships **Mozilla GeckoView**, modified **uBlock Origin** (`1.76.2`, GPL-3.0-only), and **Dark Reader** (`4.9.136`, MIT). Report upstream vulnerabilities directly to those projects unless the issue is in Oops's integration or modifications (for example, `core/browser/src/main/assets/ublock_origin/js/oops-bridge.js`).
- **Early alpha rough edges:** Oops is actively evolving; not every screen or edge case has had a formal security audit. Real bugs still matter — please report them privately.
