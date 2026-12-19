# Changelog

Release history follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).
Version numbers follow [Semantic Versioning](https://semver.org/spec/v2.0.0.html).
Dates use UTC.

## [Unreleased]

## [4.4.0] - 2026-12-19

### Added

- Support Minecraft 26.4 and 26.4.1 on Fabric and NeoForge with Sodium 0.9.4.
- Cull modded leaves in the `minecraft:leaves` tag, not only blocks that extend
  Minecraft's leaf block class, as the original Sodium Leaf Culling 2.0.1 does.

### Changed

- Publish builds for Minecraft 1.20.1, 1.21.1, 26.1.2, 26.4 and 26.4.1 on
  GitHub Releases only. The original Sodium Leaf Culling supports these
  versions again, so this fork no longer uploads them to Modrinth or
  CurseForge.
- Cut leaf culling time during chunk meshing by roughly 60% in profiling.
  The excluded-leaf check is cached per block, the Solid-mode result is reused
  for every quad of the same block, and the distance culling scan is skipped
  when nothing has changed since the last frame.
- Register the Leaf Culling settings page through Sodium's public config API
  on Minecraft 1.21.1, 1.21.11 and 26.x, instead of a Mixin into Sodium's
  settings code. Older Sodium releases and Embeddium keep the Mixin.
- Log a warning when `cancel_moreculling_leaves` cannot be read from
  `config/seleafculling.json`, instead of ignoring the setting silently.
- Stop writing `cancel_moreculling_leaves` to the config file on Forge and
  NeoForge, where it has no effect.
- Update the build to Gradle 9.9.4, Stonecutter 0.10.1, Fabric Loom 1.20.2,
  Fabric Loader 0.20.1 and MixinSquared 0.3.9.

### Fixed

- Keep bushy leaves see-through, as the original Sodium Leaf Culling 2.0.1
  does. Leaves whose models have quads outside the block faces, such as bushy
  leaves from resource packs or Better Foliage, are no longer rendered as
  solid, and faces behind them are no longer hidden.

## [4.3.1] - 2026-11-21

### Changed

- Allow MoreCulling's leaf modes alongside LeafCulling by default on Fabric.
  Set `cancel_moreculling_leaves` to `true` in `config/seleafculling.json` to
  disable them as before. This setting takes effect after restarting the game.

### Fixed

- Include the generated Mixin refmap in the shaded Forge 1.16.5 JAR, fixing
  crashes when creating or loading worlds. Check declared Mixin refmaps in
  every runtime JAR in CI.

## [4.3.0] - 2026-11-15

### Added

- Add `excluded_leaf_blocks` to `config/seleafculling.json` to exclude specific
  leaf blocks from all LeafCulling modes. This provides a workaround for models
  from resource packs or mods that do not render correctly with culling.

### Fixed

- Fix Fabric 1.17 and 1.17.1 builds by using the section emptiness method
  available before Minecraft 1.18.
- Stop repeated distance-culling rebuilds after a terrain section loses its
  last leaf, while preserving cancellation and stale-result handling.
- Report a clear client loading error when neither supported renderer is
  installed, or when both are installed, on NeoForge 1.21.1.
- Match the Minecraft 1.21.1 Sodium development runtime to the NeoForge version
  required by its Forgified Fabric API dependencies.
- Make the NeoForge renderer Mixin check compatible with Gradle's
  configuration cache and verify that both renderer Mixin sets are present
  in the packaged Minecraft 1.21.1 NeoForge JAR.
- Preserve release notes when reading dated Keep a Changelog headings in CI.

## [4.2.0] - 2026-11-07

### Added

- Store settings in `config/seleafculling.json` and add a dedicated Leaf Culling
  page to Sodium and Embeddium.
- Add an optional Solid mode optimization that skips solid block faces hidden
  by leaves already classified as enclosed, without scanning their neighbors
  again. It is disabled by default.

### Changed

- Use the mod's registered version in Sodium's dedicated settings category.
- Reuse Solid leaf enclosure checks within each terrain mesh build.

### Fixed

- Register Sodium's block render context accessor in the Minecraft 1.21.1
  NeoForge compatibility configuration, fixing crashes when loading a world
  with Sodium 0.8.13.

## [4.1.0] - 2026-11-06

### Added

- Support Sodium 0.8.13 and Embeddium 1.0.15 with the same Minecraft 1.21.1
  NeoForge JAR. LeafCulling selects the installed renderer at startup.
- Add Simplified Chinese translations based on Lumiko32's upstream contribution.

### Changed

- Update Stonecutter from 0.10-alpha.12 to 0.10-beta.1 in both the settings
  plugin and the buildSrc dependency.

### Fixed

- Assign IDs to the LeafCulling option group and settings in Embeddium so its
  video settings screen opens without crashing.
- Use MixinSquared's documented Maven mirror for Fabric builds to avoid
  dependency download failures on CI.

## [4.0.2] - 2026-10-21

### Changed

- Restore the MIT License, including the original copyright notices for toni
  and s12kuma01, in the repository and distributed JARs. Update the README and
  mod metadata to identify MIT as the license for this release.

### Fixed

- Include the mod's license in the shaded Forge 1.16.5 distribution as well as
  the regular JAR.

## [4.0.1] - 2026-10-21

### Changed

- Restore the original green/cyan leaf icon, resized to 128x128 pixels and
  optimized as a PNG.

### Fixed

- Keep leaf faces at distance-mode boundaries and between independently rebuilt
  terrain sections to prevent visible gaps during near/far transitions.
- Rebuild terrain only when recorded leaf blocks actually change distance mode.
  Limit rebuild requests independently of frame rate, deduplicate pending work, and
  ignore stale worker results to reduce transition-related rebuild spikes.
- Prioritize nearby leaves returning from Fast mode after rapid movement, and
  prevent deferred offscreen rebuilds from blocking updates to other sections.

## [4.0.0] - 2026-10-21

### Added

- Add optional distance-based leaf culling to Sodium and Embeddium settings.
  Disabled by default, it keeps the selected culling mode within a configurable
  distance (64 blocks by default) and renders farther leaves as opaque Fast
  leaves. Camera movement queues affected terrain sections for rebuilding.

### Changed

- Change the project license from MIT to Blue Oak Model License 1.0.0.
- Rename the mod to Sodium/Embeddium LeafCulling and unify its Fabric, Forge,
  and NeoForge mod IDs as `seleafculling`. Replace the old mod JAR when updating.
- Replace the mod icon with the new artwork from `icon.png`, resized to
  128x128 pixels and losslessly optimized as a PNG.
- Change the default Leaf Culling Mode from Solid Aggressive to Solid.
  Existing saved mode selections are preserved.
- Rewrite the README with updated features, requirements, credits, and
  the reason for maintaining this fork.

### Fixed

- Avoid duplicate shared/generated sources and resources when running config
  smoke tests for Stonecutter's active target, including Fabric 26.2. Pass the
  smoke-test classpath through a JVM argument file for long Windows paths.
- Implement Embeddium's additional option-name accessor on Forge 1.16.5 to
  fix compilation of the dependent distance slider.
- Retry transient dependency-download failures in CI, including upstream HTTP
  502 errors, while preserving immediate failures for compilation errors.
- Disable the distance slider while distance-based culling is off, following
  unapplied toggle changes in both modern and legacy settings screens.
- Set the modern distance slider's required value formatter to prevent
  configuration registration crashes, and add Fabric config registration
  smoke tests covering both settings API generations.
- Fix the performance-options Mixin for Sodium 0.9.3-beta.1 on Minecraft 26.3,
  accommodating its additional method argument while retaining compatibility
  with earlier Sodium versions.

## [3.3.0] - 2026-10-07

### Added

- Add Fabric support for Minecraft 26.2-rc-1/rc-2 and 26.3-rc-1/rc-2,
  including RC-aware target parsing, CI downloads and publishing filenames.

### Changed

- Move Java packages and the Maven group to `com.sumirelabs`, including Mixin
  entrypoints and the relocated MixinExtras copy for legacy Forge.
- Short-circuit leaf-depth checks, reuse neighbor positions and the selected
  quality, and remove redundant solid-side checks without changing culling rules.
- Omit empty renderer-accessor mixins on targets that do not use them and
  omit the Forge/NeoForge mod entry class from Fabric JARs.
- Losslessly compress the mod logo while preserving its dimensions and pixels.

## [3.2.0] - 2026-10-05

### Added

- Add Minecraft 26.3 support for Fabric and NeoForge, using Sodium 0.9.2.

### Changed

- Migrate to Stonecutter 0.10-alpha.12, including its structured-property API,
  lazy task aggregation and Gradle Property-based version configuration.
- Disable automatic Gradle project-property exposure and use Stonecutter's
  metadata API in all backends and the shared NeoForge resource convention.
- Connect source generation through source sets rather than internal task names.
- Consolidate all targets into the root Gradle build using shared Fabric Loom,
  TauMC ModDevGradle, NeoGradle and NeoLoom backends; remove nested wrappers
  and the duplicated Forge 1.16.5 source tree.
- Pin loader-specific Embeddium file IDs and share NeoForge resource handling.
- Update Stonecutter, Loom Back Compat, Loom, ModDevGradle, Gradle wrappers,
  Fabric Loader, MixinSquared, MixinExtras, and available stable dependencies
  for existing Minecraft targets.
- Run the root build on Java 25 and legacy Gradle 8 bridges on Java 21.
- Document the purpose and maintenance tradeoffs of legacy loader builds.

### Fixed

- Include library locations in NeoGradle's cache keys to prevent restored
  library lists from referencing removed nested builds or previous checkouts.
- Shade and initialize MixinExtras for Forge 1.16.5 and correct Forge 1.20.2
  development mappings without changing production remapping.
- Configure only the requested CI target and prefetch SHA-1-verified Mojang
  jars to avoid Loom's concurrent download progress failure on 1.18.2.
- Collect only the current version's runtime JAR from legacy builds, excluding
  artifacts left over from earlier builds.
- Expand legacy NeoForge 1.20.2/1.20.3 metadata and Mixin resources before
  launching their nested builds, using a shared resource convention.

## [3.1.1] - 2026-09-06

### Fixed

- Fix Xenon incompatibility metadata to reference the correct Embeddium fork on Modrinth and CurseForge.
- Correct Xenon's dependency type from optional to incompatible.

## [3.1.0] - 2026-09-02

### Added

- Expand Minecraft version support:
  - Fabric: 1.16.3 through 1.20, 1.20.2, 1.20.3, 1.20.5, 1.20.6, and 1.21.
  - Forge: 1.16.5, 1.18.2, 1.19.2, and 1.20.2.
  - NeoForge: 1.20.2, 1.20.3, 1.20.5, 1.20.6, and 1.21.
- Support multiple generations of the Sodium and Embeddium APIs.

### Fixed

- Fix loader-specific metadata, mixins, renderer integration, and runtime dependencies.

## [3.0.0] - 2026-08-26

### Added

- Support more Minecraft versions and loaders.

### Changed

- Rewrite the project using Stonecutter 9.x.
- Optimize the Embeddium rendering path for a small performance improvement.
- Mark Xenon as incompatible.

[Unreleased]: https://github.com/Sumire-Labs/SodiumLeafCulling-Unofficial/compare/4.4.0...stonecutter
[4.4.0]: https://github.com/Sumire-Labs/SodiumLeafCulling-Unofficial/compare/4.3.1...4.4.0
[4.3.1]: https://github.com/Sumire-Labs/SodiumLeafCulling-Unofficial/compare/4.3.0...4.3.1
[4.3.0]: https://github.com/Sumire-Labs/SodiumLeafCulling-Unofficial/compare/4.2.0...4.3.0
[4.2.0]: https://github.com/Sumire-Labs/SodiumLeafCulling-Unofficial/compare/4.1.0...4.2.0
[4.1.0]: https://github.com/Sumire-Labs/SodiumLeafCulling-Unofficial/compare/4.0.2...4.1.0
[4.0.2]: https://github.com/Sumire-Labs/SodiumLeafCulling-Unofficial/compare/4.0.1...4.0.2
[4.0.1]: https://github.com/Sumire-Labs/SodiumLeafCulling-Unofficial/compare/4.0.0...4.0.1
[4.0.0]: https://github.com/Sumire-Labs/SodiumLeafCulling-Unofficial/compare/3.3.0...4.0.0
[3.3.0]: https://github.com/Sumire-Labs/SodiumLeafCulling-Unofficial/compare/3.2.0...3.3.0
[3.2.0]: https://github.com/Sumire-Labs/SodiumLeafCulling-Unofficial/compare/3.1.1...3.2.0
[3.1.1]: https://github.com/Sumire-Labs/SodiumLeafCulling-Unofficial/compare/3.1.0...3.1.1
[3.1.0]: https://github.com/Sumire-Labs/SodiumLeafCulling-Unofficial/compare/3.0.0...3.1.0
[3.0.0]: https://github.com/Sumire-Labs/SodiumLeafCulling-Unofficial/releases/tag/3.0.0
