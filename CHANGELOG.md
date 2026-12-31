# Changelog

All notable changes to `bureau-gradle` are documented in this file.

The format is based on [Keep a Changelog 1.1.0](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- Re-pinned workspace catalogue to 0.0.281 and conventions workspace plugin to 0.0.62; locks refreshed.
- Durable activation of `verifyNoGuardDuplication` guard.
- Workspace catalogue pin aligned to `0.279`, workspace BOM platform resolved
  through `WorkspaceCatalogCoordinates.workspaceBomNotation`, and
  `verifyWorkspaceBomPin` / `verifyCentralPortalCentralized` durably enabled in
  `gradle.properties`.
- Adoption of the `education.cccp.build.borough.plugin` convention facade
  (CNV-27 rollout): `gradle-plugin`, `publishing`, `quality`, `lint`, `kover`
  and `hygiene` are composed through a single plugin id; `functional-test` and
  `cucumber` remain explicit opt-ins.

### Added

- Adoption of the `education.cccp.build.hygiene` convention (CNV-HYG-3 rollout):
  `verifyActionsPinned` scans the repository `.github/` tree,
  `verifyChangelogEntry` validates this root `CHANGELOG.md`, and `verifyEvals`
  stays a zero-fixture no-op; all three are wired to `check`. The convention is
  consumed from the `conventions-gradle` source tree via a conditional
  `includeBuild` (`.deps/conventions-gradle/conventions-plugin` in CI, sibling
  `../../conventions-gradle/conventions-plugin` locally) with no release or
  version bump.

### Validation

- Local gates: `compileKotlin compileTestKotlin ktlintCheck validatePlugins --offline`
  and `verifyActionsPinned verifyChangelogEntry verifyEvals --offline` green
  (repository has no CI workflow; local proof only).
