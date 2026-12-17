# Field Visits

A small native offline-first Android app for logging shop visits when the network is unavailable.

## Run it

1. Open this folder in Android Studio and let Gradle sync.
2. Create or select an Android emulator (API 26 or newer), then press **Run**.

The project uses the Android Gradle Plugin 8.7.3 and requires JDK 17 or newer. Android Studio's bundled JDK is suitable. The first sync needs internet access to download Gradle and dependencies.

## What it does

- Shows today's visits and a form for shop name, outcome, and optional note.
- Saves each visit to a Room database before scheduling sync, so the visit appears even when offline and remains after relaunch.
- Shows pending and synced states and provides a manual retry action.
- Uses WorkManager with a connected-network constraint and exponential backoff for retry.
- The sync client is a local demonstration stub: it simulates a transient failure on the first attempt and succeeds on retry. Replace `SyncVisitWorker`'s stub branch with a real API call for production.

## Unit tests

Run `./gradlew :app:testDebugUnitTest` after opening/syncing the project. `DemoSyncPolicyTest` checks that the first demo request fails and the next attempt can succeed. It tests the small deterministic policy directly, without launching Android components.

## What I'd do next

I would add a real authenticated API and make the server accept an idempotency key derived from each
local visit ID. That avoids creating duplicate visits if a response is lost and WorkManager retries the request.

