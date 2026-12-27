<img src="docs/images/banner.webp" alt="Oops — Android browser built with Mozilla GeckoView and Jetpack Compose" width="100%">

<p align="center">
  <strong>An open-source Android browser powered by Mozilla GeckoView and Jetpack Compose.</strong>
</p>

<p align="center">
  <strong><a href="https://github.com/oops-browser/oops/releases/latest">Download</a></strong> ·
  <a href="https://oops-browser.github.io/">Website</a> ·
  <a href="https://github.com/oops-browser/oops/releases">Releases</a> ·
  <a href="docs/Architecture.md">Architecture</a> ·
  <a href="CONTRIBUTING.md">Contributing</a> ·
  <a href="SECURITY.md">Security</a> ·
  <a href="https://oops-browser.github.io/privacy/">Privacy</a>
</p>

> [!WARNING]
> **This is an early alpha (`0.1.0-alpha.1`).** Use with caution — things will break, UI and settings will move around, and rough edges are guaranteed. Sorry in advance for the bumps while we get it into shape.

## What Oops is (and isn't)

Oops is an Android browser built on **Mozilla GeckoView** instead of Chromium, wrapped in a 100% **Jetpack Compose** Material 3 UI with built-in ad blocking, Dark Reader, and a bottom-first layout.

**Skip it for now if:**
- You need a rock-solid daily driver with zero surprises.
- You want cross-device sync or arbitrary third-party extensions.
- You're looking for desktop or iOS builds.

**Try it if:**
- You want GeckoView on Android with a modern Compose + Navigation 3 interface.
- You want **uBlock Origin**, **Dark Reader**, **Strict Enhanced Tracking Protection**, **HTTPS-Only**, cookie banner rejection, and **Global Privacy Control** on out of the box.
- You like testing early open-source software — or exploring a clean, modular Kotlin codebase.

## Screenshots

<p align="center">
  <img width="19%" src="docs/images/shots/onboarding.webp" alt="Oops onboarding highlights">
  <img width="19%" src="docs/images/shots/adblock.webp" alt="Oops built-in ad and tracker blocking">
  <img width="19%" src="docs/images/shots/home.webp" alt="Oops start screen with bottom bar">
  <img width="19%" src="docs/images/shots/browser.webp" alt="Oops browsing The Starry Night with live stacked tab preview">
  <img width="19%" src="docs/images/shots/tabs.webp" alt="Oops tab switcher with live light-mode previews">
</p>

## Install

Download the latest APK from [GitHub Releases](https://github.com/oops-browser/oops/releases/latest) (Android 8.0+). Checksums are attached if you want to verify the download.

Alpha releases (`v*`) are prereleases; the in-app updater only picks up stable releases (see [docs/Releasing.md](docs/Releasing.md)).

## What's inside

- **GeckoView (`153.0.20260810162159`):** Isolated in `:core:browser` with zero Compose dependencies.
- **Bundled extensions:** Modified **uBlock Origin** (`1.76.2`, GPL-3.0-only), **Dark Reader** (`4.9.136`, MIT), plus internal `oops_favicon` and `oops_zoom`.
- **UI & core features:** Bottom-first address bar, live tab previews, archive, foreground-service downloads, onboarding, and categorized settings.
- **Privacy defaults:** Ad blocking, Strict tracking protection, HTTPS-Only, cookie banner rejection, and Global Privacy Control are all on by default.

### Telemetry

Official **release** builds send 6 anonymous technical/usage event types **by default (opt-out)** to an insert-only Supabase table — never URLs, searches, or personal info. Turn it off anytime in **Settings → Privacy & security → Data collection → Usage and technical data**. `debug` and `benchmark` builds always have telemetry and self-updates disabled. Details live in [SECURITY.md](SECURITY.md).

## Status & limits

- **Works:** Browsing, tabs and live previews, archive, downloads, onboarding, uBlock Origin, Dark Reader, privacy controls, and settings.
- **Not built yet:** Sync/accounts, extension store installs, desktop/iOS, and nightly/beta channels.
- **Rough edges:** Self-updates wait on the first stable `android-v*` release, and not every Android version, OEM skin, or foldable layout has been tested yet.

## Build it yourself

You need **JDK 17+** and **Android SDK** (`compileSdk 37`, `minSdk 26`). Debug builds need no secrets or signing config.

```bash
./gradlew spotlessApply --no-daemon
./gradlew testDebugUnitTest :app:assembleDebug --no-daemon
```

Pass `-Poops.abiTarget=x86_64` for emulators (or `all` for every ABI). Release builds read `secrets.properties` and `signing.properties` (both gitignored) — never commit keys or keystores.

Oops follows a layered reactive architecture (`:app`, `:feature:*:{api,impl}`, `:core:*`). See [docs/Architecture.md](docs/Architecture.md).

## Help & Security

- Open an [issue](https://github.com/oops-browser/oops/issues) or read [CONTRIBUTING.md](CONTRIBUTING.md) before sending a PR.
- Follow our [Code of Conduct](CODE_OF_CONDUCT.md) and [STYLEGUIDE.md](STYLEGUIDE.md).
- Report security issues **privately** via [SECURITY.md](SECURITY.md).

## License

Oops is licensed under the [Apache License, Version 2.0](LICENSE).

Bundled WebExtensions under `core/browser/src/main/assets/`:
- **uBlock Origin (`1.76.2`, modified):** `GPL-3.0-only` — [upstream](https://github.com/gorhill/uBlock/tree/1.76.2) · [modification notice](app/config/libraries/ublock_origin.json).
- **Dark Reader (`4.9.136`):** `MIT` — [upstream](https://github.com/darkreader/darkreader/tree/v4.9.136) · [notice](app/config/libraries/darkreader.json).

Mozilla GeckoView is used under its own license. Oops is not made by or affiliated with Mozilla.
