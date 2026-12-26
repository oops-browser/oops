# Oops Architecture

Oops uses a three-layer reactive architecture and multi-module Gradle structure:

```text
UI Layer (:app, :core:ui, :core:designsystem, :core:navigation, :feature:*:impl/:api)
   │  observes StateFlow<*UiState> via ViewModel; passes events via callbacks
   ▼
Domain Layer (:core:domain, optional stateless UseCases & ports)
   │  combines/transforms repository Flows
   ▼
Data & Engine Layer (:core:data, :core:database, :core:datastore, :core:network, :core:browser)
   │  offline-first single source of truth exposing Flow<Model> and suspend mutators
   ▼
Pure Models (:core:model — pure Kotlin/JVM, zero Android dependencies)
```

## Module Dependency Rules

1. **Strict DAG / Zero Cycles**: No circular dependencies between modules.
2. **Core Purity**: `:core:*` modules MUST NEVER depend on `:app` or `:feature:*`. `:core:model` uses `oops.jvm.library` and has zero Android dependencies.
3. **Feature Split**:
   - `:feature:<name>:api` (`oops.android.feature.api`) exports typed Navigation 3 `NavKey` destinations and depends only on `:core:navigation` (and `:core:model` if keys carry domain IDs).
   - `:feature:<name>:impl` (`oops.android.feature.impl`, `oops.android.library.compose`) depends on its own `:api`, other `:feature:*:api` modules (never another `:impl`), and `:core:*`.
4. **Dependency Injection**: Dagger Hilt (`oops.hilt` via KSP) across `:app`, `:core:*`, and `:feature:*:impl`. Manual DI service locators and Koin are prohibited.
5. **100% Jetpack Compose + Navigation 3**: Zero XML layouts, zero `Fragment`s, zero `RecyclerView`/`ViewPager2`, and zero Redux-style state stores.

## GeckoView Engine Isolation (`:core:browser`)

1. **Repository & Dependency Scoping**: `maven.mozilla.org` is scoped to `includeGroup("org.mozilla.geckoview")` in `settings.gradle.kts`, and `org.mozilla.geckoview:geckoview` is declared only in `:core:browser` (and packaged via `:app`).
2. **Boundary Contract**: `:core:browser` encapsulates `GeckoRuntime`, `GeckoSession`, and GeckoView delegates (`NavigationDelegate`, `ContentDelegate`, `PromptDelegate`, `PermissionDelegate`, `ProgressDelegate`), translating engine callbacks into immutable `:core:model` types and Kotlin `Flow` / `suspend` APIs consumed by `:core:data` repositories and `ViewModel` `StateFlow<*UiState>`.
3. **UI Isolation**: `:feature:*` and `:core:ui` never import `org.mozilla.geckoview.*` directly; rendering hosts a Compose-wrapped surface provided through `:core:browser` / `:core:ui` interfaces.

## Anonymous Telemetry & Self-Update Boundaries

- **Models (`:core:model`)**: pure Kotlin telemetry types (`TelemetryMetric`, `TelemetryMetadata`, `TelemetryRecorder` interface, preference/change/exit enums) and updater types (`ReleaseDescriptor`, `UpdateInfo`, `UpdateState`, `UpdateError`, `PendingUpdate`, `TelemetryRuntimeConfig`, `AppUpdateRuntimeConfig`).
- **Domain port (`:core:domain`)**: `com.common.oops.core.domain.port.TelemetryRecorder` typealias over the pure model interface so `:core:browser`, `:core:data`, and feature modules can inject the typed recorder without cyclic dependencies. `TelemetryDomainModule` binds it to `TelemetryRepositoryImpl` in `:core:data`.
- **Persistence (`:core:database`, `:core:datastore`)**: Room queue tables (`telemetry_pending_counters`, `telemetry_pending_events`) with delta counters, lifecycle events, 7-day pruning, row caps, and delta-aware deletes; plus a dedicated `telemetry_update.pb` proto DataStore separate from `UserPreferences`.
- **Data (`:core:data`)**: `TelemetryRepositoryImpl` enforces the runtime-config + stored-preference gate, typed recording, queue pruning, single-flight direct-insert upload with bounded backoff, and opt-out transactional queue clearing. `AppUpdateRepositoryImpl` is the single updater state machine; `AppUpdateSelection` handles compatibility filtering; `AppUpdateVerifier` streams SHA-256 verification with constant-time comparison and deletes mismatched artifacts; `AppUpdateDownloadManager` wraps `DownloadManager`; `AppUpdateInstaller` wraps `PackageInstaller` sessions.
- **Network (`:core:network`)**: `TelemetryIngestClient` POSTs row arrays directly to `POST /rest/v1/telemetry_events` with `Prefer: return=minimal` over an anonymous cookie-less OkHttp client. `GithubReleaseNetworkDataSource` fetches public GitHub releases with typed error classification. No third-party analytics or update SDK is used.
- **App shell (`:app`)**: `OfficialRuntimeModule` maps BuildConfig fields into `TelemetryRuntimeConfig` and `AppUpdateRuntimeConfig` (debug, benchmark, and unofficial builds are always gated off). `OopsApplication` starts the main-process session tracker, upload scheduler, download-complete receiver, pending-update reconciliation, and delayed auto-check. `AppUpdateInstallReceiver` is a non-exported explicit broadcast receiver for `PackageInstaller` status callbacks.
- **Backend (`supabase/`)**: versioned SQL migrations for `public.telemetry_events` with forced RLS, a single `anon` INSERT policy and column-level INSERT grants only (no SELECT/UPDATE/DELETE), table `CHECK` constraints capping column sizes and payloads (≤ 2048 bytes), and 180-day raw retention via `pg_cron`. See `supabase/README.md` for details.
- **Settings UI (`:feature:settings:impl`)**: Privacy & security (`privacy/`) exposes the default-on "Usage and technical data" opt-out toggle and privacy link; About & support (`about/`) hosts the App updates row with per-state previews and visible-only 1-second download progress polling.
