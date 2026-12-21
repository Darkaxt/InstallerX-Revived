# Fork release and weekly synchronization

Fork: https://github.com/Darkaxt/InstallerX-Revived
Upstream: https://github.com/wxxsfxyzm/InstallerX-Revived (main)
Application ID: `com.darkaxt.installerx.resign` (coexists with upstream).

## Signing identities

The fork's installer-release identity is persistent and different from the
personal APK identity generated separately on each device. Local release
credentials are stored outside Git in `D:\Artifacts\_private-signing\InstallerX-Revived\signing.json`
and `installerx-release.jks`. This directory is restricted to the current user
and SYSTEM. Never print, commit or replace this material during synchronization.
Future releases must use the same certificate to retain the installer UID and
its device-generated signing identity.

GitHub Actions uses the existing `SIGNING_KEY_STORE_BASE64`,
`SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS` and `SIGNING_KEY_PASSWORD` secrets.
`SIGNING_CERT_SHA256` is a public repository variable used to verify the release
certificate. If local credentials are unavailable, use the maintained manual
release workflow; do not generate a replacement release key.

Release certificate SHA-256:
`8dc0ebe83c9c991f6b05c0dd751f8d9673888b9e5f0a3aa93da0d8bfdc7655bf`.
The manual workflow verifies a signed draft; publish it only after inspecting
the artifact and completing the maintenance acceptance criteria. Automatic
upstream preview publishing is disabled for this fork.

## Verification and release

1. Preserve dirty/active work. Fetch `origin` and `upstream`, inspect exact missing
   commits, then merge upstream main without rebasing or force pushing. Use a
   clean temporary checkout under `D:\Temp` when the main checkout is active.
2. Reconcile [resigning-spec.md](resigning-spec.md) and retain generated-key
   signing, incoming-store exclusion, actual-current-signer detection,
   per-package retry retention, original-source handling and both UI actions.
   Keep the fork ID, update endpoint, version ordering and release identity.
   Also reconcile [signing-backup-spec.md](signing-backup-spec.md): preserve
   encrypted portable identity storage and both import/export UIs, keep existing
   legacy aliases unchanged, and verify password-protected backup round trips.
   Reconcile `morphe-signing-spec.md`: retain BKS import with separate key/store
   credentials, automatic Morphe-default inspection with manual fallback,
   explicit activation, and actual signer comparison for Resign
   visibility in both interfaces. Verify matching signers hide the action even
   when optional signature checks are disabled.
   Reconcile `morphe-handoff-spec.md`: retain the per-APK Morphe Extended action
   only for eligible standalone local inputs when its receiver is available,
   the adjacent labelled bandage Resign icon, original read-only URI handoff and
   preparation-session retention in both interfaces. Keep Morphe's Expert-mode
   prerequisite explicit; do not add package-catalogue filtering or automatic routing.
   Reconcile `branding-spec.md`: preserve InstallerX Resigned branding, fork-owned
   product links and the removal of unsupported community/helper/proxy presets.
   Never rotate either release or personal signing identities during a merge.
3. Use JDK 25 and installed SDK/Build Tools 37.0.0. Export local credential
   values to the current process's `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`,
   `KEY_ALIAS` and `KEY_PASSWORD`; never put them in tracked Gradle properties.
4. Run every Gradle command through the shared `gradle-build-gate` launcher
   (`Local\Darka.AndroidGradleBuildGate`), with two workers, no parallel projects,
   and initial 3 GB Gradle/Kotlin heaps. Inspect acquisition and effective profile.
   Run `spotlessCheck`, `testUnstableDebugUnitTest`, `assemblePreviewDebug` and
   `assembleStableRelease -PVERSION_NAME=<next numeric fork version>`. Run
   focused Android signing/update tests on an isolated emulator when available,
   especially after signing/session/source-boundary changes. Never target Thor
   or another physical device automatically. Record unavailable device evidence.
5. Verify package ID, version name/code, expected certificate with
   `apksigner verify --verbose --print-certs`, and alignment with `zipalign -c
   -P 16 -v 4`. Compute SHA-256. Only after successful verification, commit and
   push the completed sync, tag that exact commit, and publish a normal fork
   release with the APK, checksum and concise source-change notes. Inspect the
   published asset/signature/checksum and ensure the in-app updater selects it.
6. Use numeric tags such as `26.10.1001`, then `26.10.1002`. When the date prefix
   advances, start its suffix at 1001. The version must compare greater than the
   latest fork release under `OnlineUpdatePolicy`; Git commit count must also
   advance. Filename: `InstallerX-Resigned-online-<version>.apk`, retaining the
   `online` token required by the existing updater.
7. Leave tags/releases unchanged on unresolved conflicts or verification
   failure. Clean only reviewed task-generated expendable outputs, preserving
   deliverables, verification evidence and signing material.

## Initial verified release

`26.10.1001`, version code `1554`, was built from
`deea0e9d7d3998e0ac56f93415e0030ad4dca876` and published as a normal release:
https://github.com/Darkaxt/InstallerX-Revived/releases/tag/26.10.1001.
The uploaded APK was downloaded independently and matched the local verified
artifact, signing certificate and SHA-256:
`ab519a718fbe1624680645b7babdde8568ebf9b884dad32ca9d4fbe0140f2f1c`.

Local deliverable/evidence directory:
`D:\Artifacts\InstallerX-Revived\26.10.1001`. It includes host test XML,
emulator UI evidence, published feed, signature/identity/alignment checks and
`r8-retrace.zip` for diagnosing crashes from this optimized release. The hosted
manual workflow has YAML/Bash syntax verification; this initial release used the
verified local build and direct GitHub publication path.

## Schedule

Since 2026-12-12 the Reframe scheduled task "Sync and release InstallerX Resigned" of the thread
"InstallerX Resigned" runs this procedure. It watches upstream main and starts a run when new
commits land. It stays quiet when no upstream changes require action and publishes only a fully
verified integrated update. It reports meaningful completion, failure or required user action.
Do not create speculative releases or merge unmerged upstream PRs.

Before publishing changed behavior, the run hands a pre-deployment audit to the deploying manager
(the "LLM Coordinator" thread) and publishes only after AUTHORIZE for the exact commit. Build
the release once, from the audited commit.

The Codex automation `sync-and-release-installerx-resign` was paused by the user on 2026-12-12.
A run first checks its saved status and stands down if it is ACTIVE again.
