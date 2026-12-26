# Contributing to Oops

Thanks for wanting to help make **Oops** better.

We're a small project, so review capacity is our real bottleneck. A clear, reproducible bug report or a small, focused fix helps far more than a giant refactor.

By participating, you agree to follow our [Code of Conduct](CODE_OF_CONDUCT.md).

## Start with the best help

- **Bug reports** are gold. Search existing issues first, then open one in the [issue tracker](https://github.com/oops-browser/oops/issues) with reproduction steps, expected vs. actual behavior, device model, Android version, app version, and logs or screenshots if you have them.
- **Security vulnerabilities:** Do **not** open a public issue or PR. Follow [SECURITY.md](SECURITY.md) and report privately.
- **Triage & confirmation:** Confirming whether an open issue still reproduces on the latest release (with your device and version) or flagging duplicates is genuinely useful.

## What to open a PR for (and what to discuss first)

- **Open a PR directly:** Clear bug fixes, regressions, real performance fixes, and documentation fixes.
- **Open an issue first:** New features, large refactors, architecture/module changes, or changes to bundled WebExtensions (`ublock_origin`, `darkreader`) and GeckoView behavior. Agreeing on scope first saves everyone wasted work.

## Rules for a PR

1. **One problem per PR.** Include the tests and docs that fix needs. Unrelated cleanups, refactors, and bonus fixes belong in separate PRs.
2. **Respect the module boundaries** (see [docs/Architecture.md](docs/Architecture.md)):
   - Keep `:core:model` pure Kotlin/JVM (zero Android dependencies).
   - Keep GeckoView strictly inside `:core:browser` (zero Jetpack Compose dependencies).
   - Keep `:core:database`, `:core:datastore`, and `:core:network` hidden behind `:core:data`.
   - Keep `:feature:*:api` limited to public navigation keys/contracts; never import another feature's `:impl`.
   - Include the Apache 2.0 license header on new source files.
3. **Follow the style guide.** See [STYLEGUIDE.md](STYLEGUIDE.md). Spotless + ktlint handle formatting automatically.
4. **Show that it works.** Explain how you found the bug, what you changed, and what you verified — *"tests pass"* alone isn't enough for UI or browser behavior. Include your device/emulator and Android version, and say honestly what you couldn't check. Upload screenshots or recordings directly to the PR; don't commit them.
5. **Disclose AI assistance (if used).** If an AI coding tool helped write the change, name the tool/model briefly in the PR description and confirm you reviewed and tested the result.

## Local Workflow

1. Fork the repo and branch from `main`.
2. Make your focused change and add or update unit tests.
3. Format and verify locally:

   ```bash
   ./gradlew spotlessApply --no-daemon
   ./gradlew testDebugUnitTest :app:assembleDebug --no-daemon
   ```

   If you're testing on an `x86_64` emulator, add `-Poops.abiTarget=x86_64` to `:app:assembleDebug`.

4. Use conventional commit titles in plain language (for example: `fix(browser): ...`, `feat(tabs): ...`, `perf:`, `refactor:`, `docs:`, `chore:`).
5. Open a pull request against `main` using the PR template.

> [!NOTE]
> `main` moves fast during early alpha and may occasionally be rough. Users should install from [Releases](https://github.com/oops-browser/oops/releases/latest).

## License

No CLA is required. Under Section 5 of the [Apache License, Version 2.0](LICENSE), contributions intentionally submitted for inclusion in Oops are licensed under those same terms unless you state otherwise.

Note that modifications inside `core/browser/src/main/assets/ublock_origin/` remain under **GPL-3.0-only**, matching upstream uBlock Origin.
