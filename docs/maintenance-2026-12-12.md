# Toolchain maintenance: Gradle 9.9.3 (2026-12-12)

Request: `weekly-20261212-installerx-gradle` from the shared toolchain ledger
(`D:\Maintenance\Toolchains\README.md`). Owner: the Claude thread "InstallerX Resigned".
It took this project over from the Codex thread of the same name on 2026-12-12.

## Change

`gradle/wrapper/gradle-wrapper.properties`: Gradle 9.9.1 -> 9.9.3, and an added
`distributionSha256Sum` (`4f2135b7…2b1e4b`, the official services.gradle.org value).
Commit `79dbdc3f`, code 1621. Application source and the version catalog are unchanged.

Compatibility: 9.9.3 is a patch release in the 9.9 line, which the project already uses.
AGP 9.5.1 needs Gradle 9.6.0 or later. Kotlin 2.4.21's documented fully supported range ends at
Gradle 9.7.0, as it already did with 9.9.1, and every build passed. Upstream still pins 9.9.1 at
`caccb787`. Upstream updates Gradle through Renovate, and the fork takes those updates through its
upstream merges. A later upstream bump will merge trivially.

## Verification

Native receipt `533902bce14ce8c5253a71c16bd8a4b9`, with Gradle 9.9.3 and JDK 25.0.5.1+2.
These checks passed on the gate's default profile (two workers, 3 GB heaps, verified daemon exit):

- `spotlessCheck` (attempt 11)
- `testUnstableDebugUnitTest assemblePreviewDebug` (attempt 10): 287 tests, 0 failures
- `assembleStableRelease -PVERSION_NAME=26.12.1001` (attempt 12)

Independent SDK checks passed: package, version 26.12.1001 (1621), the existing release
certificate, non-debuggable and 16 KB alignment. SHA-256
`e14f66a3d7fd39aa481d91b39b74e831b76b93caab9d01a8f6c93d028bc4c870`. The compiled Stable
updater selects the published asset and orders 26.12.1001 above 26.11.1002.

Normal release [26.12.1001](https://github.com/Darkaxt/InstallerX-Revived/releases/tag/26.12.1001)
was published at `79dbdc3f`. An anonymous download matched the APK SHA-256 and the checksum file.
Emulator runtime suites were not rerun. Neither the application source nor the dependency bytes
changed from the runtime-verified 26.11.1002.

## Open issue: Miuix snapshot no longer published

`miuix = "0.9.4-9d4b9c85-SNAPSHOT"` is gone from GitHub Packages
(`compose-miuix-ui/miuix`), which now keeps only recent 0.9.5 snapshots. A fresh machine or CI
cannot resolve it with any Gradle version. These builds used the byte-identical cached artifacts,
served from a task-local repository that a private init script added. The init script was not
committed. The SHA-1 hashes were checked against the Gradle cache.

Upstream `dev` has moved to `0.9.5-rc05`, which renames modules (`miuix-icons-symbol`,
`miuix-nav`). Resolve this in the next upstream sync that brings that migration, and verify
both UI styles at that point. Until then, the manual GitHub release workflow cannot build.
