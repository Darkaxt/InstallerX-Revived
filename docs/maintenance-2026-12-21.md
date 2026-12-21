# Weekly upstream sync: 26.12.1002 (2026-12-21)

Owner: the Reframe scheduled task "Sync and release InstallerX Resigned" of the thread
"InstallerX Resigned". The Codex automation stays paused. "LLM Coordinator" is the deploying
manager for the pre-deployment audit.

## Merge

Upstream main `4c51e23f` (52 commits since `caccb787`) was merged without a rebase, in an
isolated worktree. Upstream split the UI into pluggable families: `ui/family/{md3,miuix}`, the
shared `ui/feature` package, and the modules `ui-core`, `ui-md3` and `ui-miuix`. It also moved
Miuix to 0.9.5-rc06 and Gradle to 9.9.4, and made Install carry `background`, so backgrounding
waits for biometric authentication.

Fork integration rulings:

- The signing settings ViewModel and file pickers are family-neutral, so they live in
  `ui/feature/settings/preferred/signing`. The Material and Miuix pages live in each family's
  `settings/preferred/signing`. Both `UiFamilyHost`s serve `Route.Signing`.
- `InstallerPatchActions` (the Morphe hand-off and the bandage Resign icon) is used by both
  families, so it lives in `ui/feature/installer/components`.
- The Material prepare dialog uses upstream's `Install(triggerAuth, background)` instead of the
  fork's old Install + Background dispatch pair.
- Gradle wrapper 9.9.4 keeps the official `distributionSha256Sum`.
- CI takes upstream's per-variant mapping paths. The manual stable workflow keeps the fork's
  validation, checks, naming and checksum, and keeps the mapping as a workflow artifact only.

**Miuix snapshot issue resolved.** 0.9.5-rc06 is a published version, so fresh and CI builds no
longer need the deleted 0.9.4 snapshot or a task-local repository.

## Audit

Astra 6.3 audited the change, request `installerxrevived-1797846904571`:

- At `cefbcb51` the verdict was BLOCK.
  - #1: a pending Resign leaked into a later install through a session-wide flag.
  - #2: the androidTest sources still used the removed `UiUseMiuix`.
  - #3: two malformed Thai strings.
- #1 to #3 were fixed in `44c2a292`. The Resign choice now travels with
  `Action.Install(resign)`, and a superseded request stops before signing.
- #4 to #6 were overruled, because their size growth belongs to upstream. #7 to #9 are
  maintenance issues and stay open.
- Final verdict: AUTHORIZE at `44c2a292`.

## Verification (source `44c2a292`, code 1678)

Gradle gate ticket `c75ff1bccc239f910d51cc1ad3f18c8c` (renewed from `76e9b021`, which recorded
the compile failures fixed in `59f1a994` and `44c2a292`). All runs used the default profile.

| Check | Result |
| --- | --- |
| `spotlessCheck` | passed |
| `testUnstableDebugUnitTest assemblePreviewDebug` | passed: 318 tests, 0 failures |
| `compileUnstableDebugAndroidTestKotlin` | passed |
| `assembleStableRelease -PVERSION_NAME=26.12.1002` | passed |

Independent SDK checks passed:

- package `com.darkaxt.installerx.resign`, version 26.12.1002 (1678)
- the existing release certificate `8dc0ebe8…55bf`
- non-debuggable
- 16 KB alignment
- SHA-256 `91e5e3a385538477eb8aaae67e337e99585c3fb4f37679ec8097686eb874712e`

The compiled Stable updater selects the asset and orders 26.12.1002 above 26.12.1001.

Emulator ticket `a862fd61831f98d334ddbfecd7dbd04c` used the disposable AVD
`InstallerXSync20261221` (API 35) and the exact Stable APK, with the authorizer set to No
Privilege. Results:

- **Material, first install:** Resign is visible. Resign installed the app with the personal
  identity (`5354b98b…`). A normal Install kept `CN=rsa-2048`, and the installed APK is
  byte-identical to the source.
- **Miuix OS3, first install:** Resign is visible and installed the app with the same identity.
- **Miuix, matching signer:** Resign is hidden; only Cancel and Reinstall are shown.
- **Signing pages, both families:** they render the fingerprint, and cancelling an identity
  replacement keeps the identity. Back navigation returns to Preferences.
- **Morphe:** the receiver is not installed, so no Morphe action is shown.

The emulator exited with code 0, its process tree exit was verified, and the lease was released.
No physical device was used. The `-attempt-2`/`-attempt-4` logs in the evidence folder are from
the renewed ticket. The failed attempts of `76e9b021` are in the Coordinator gate logs.

## Delivery

Normal release [26.12.1002](https://github.com/Darkaxt/InstallerX-Revived/releases/tag/26.12.1002)
is tagged at `44c2a292`. An anonymous download matched the APK SHA-256 and the checksum file, and
the published release is selected by the compiled updater. Evidence:
`D:\Artifacts\InstallerX-Revived\26.12.1002`.
