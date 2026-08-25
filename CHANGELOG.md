# Changelog

All notable changes to this project are documented here.

## [1.0.0] - 2026-08-25

- First public release of the BMC6 world-generation compatibility patch.
- Widened the declared NeoForge compatibility range from exact `26.1.2.93` to `26.1.2.93` and later versions.
- Kept activation fail-closed on Minecraft `26.1.2`, YUNG's API `26.1.2-NeoForge-6.1.1`, the dedicated-server side, and the pinned helper bytecode hash.
- Preserved the narrow per-call Beardifier iterator isolation hook; third-party JARs remain compile-only inputs.
