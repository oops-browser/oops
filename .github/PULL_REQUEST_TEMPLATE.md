<!--
Read CONTRIBUTING.md before opening a PR. Keep it to one problem per PR.
Use a conventional commit title in plain language, e.g.
"fix(tabs): keep scroll position after closing a tab".
-->

Closes #

## Problem

<!-- What's broken (or what needs changing), in a sentence or two, and how you found it. -->

## Change

<!-- How this PR addresses it. -->

## Verification

<!-- What you ran and what you actually saw. "Tests pass" alone isn't enough for UI or engine changes.
Include device/emulator model and Android version, and call out anything you couldn't check. -->

- [ ] 
- [ ] 

## UI Changes

<!-- Optional: remove this section if there are no visual changes. Upload screenshots/videos here; do not commit them. -->

| Before | After |
| --- | --- |
| <!-- Screenshot or video --> | <!-- Screenshot or video --> |

## Checklist

- [ ] One focused change per PR (no unrelated refactors or cleanup)
- [ ] Module boundaries respected (`:core:model` pure Kotlin/JVM, GeckoView isolated to `:core:browser`)
- [ ] Apache 2.0 license header included on new source files
- [ ] `./gradlew spotlessApply --no-daemon`
- [ ] `./gradlew testDebugUnitTest :app:assembleDebug --no-daemon`

<!-- If you used an AI coding tool, briefly note the tool/model and confirm you reviewed and tested the result. -->
