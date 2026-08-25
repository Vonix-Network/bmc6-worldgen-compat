# BMC6 Worldgen Compat

A narrowly scoped server-side compatibility patch for the Better MC 6 world-generation crash path involving YUNG's API's shared Beardifier iterators.

## Affected compatibility boundary

The patch targets the interaction between:

- YUNG's API `26.1.2-NeoForge-6.1.1`, specifically `EnhancedBeardifierHelper.computeDensity`;
- Minecraft `26.1.2`;
- NeoForge `26.1.2.93` and later numeric versions accepted by the declared range;
- the dedicated-server world-generation path used by Better MC 6.

Better MC 6 is the reference pack where the failure was observed. This is a compatibility add-on, not a replacement for YUNG's API or the Better MC 6 pack.

## What it fixes

YUNG's API 6.1.1 keeps shared fastutil `ObjectListIterator` cursors on the Beardifier and rewinds them after `computeDensity`. Parallel or re-entrant world-generation calls can advance the same cursor between `hasNext()` and `next()`, producing `NoSuchElementException`/null-element failures.

This mod uses a narrow Mixin on the exact `computeDensity` descriptor to provide each call with independent iterators over a one-time snapshot. YUNG's density calculation remains in YUNG's API. The patch does not catch arbitrary world-generation exceptions or substitute arbitrary density values.

## Activation safety

The hook remains inert unless all of the following match:

- dedicated server;
- Minecraft `26.1.2`;
- NeoForge `26.1.2.93` or later numeric version;
- YUNG's API `26.1.2-NeoForge-6.1.1`;
- the pinned `EnhancedBeardifierHelper.class` SHA-256:
  `3a10845034f0fd7e0d848be2234fb74e062ef9c0164a480b4460335b08b69a9c`.

A changed YUNG's API helper, malformed NeoForge version, different Minecraft version, client distribution, or missing dependency leaves the patch inactive rather than rewriting unknown bytecode.

## Installation

1. Keep the original YUNG's API `26.1.2-NeoForge-6.1.1` JAR installed.
2. Put `bmc6-worldgen-compat-1.0.0.jar` in the dedicated server's `mods/` directory.
3. Do not install this JAR on clients; the dependency and mixin are server-side only.
4. Start the server and inspect the log for the activation message.

The patch is separate from the BMC6 e4mc compatibility patch. Do not replace or bundle e4mc, YUNG's API, Moog's Structures, or any other third-party JAR.

## Build

The separately obtained YUNG's API JAR is required as a compile-only input and is intentionally not committed or redistributed. See `evidence/README.md`.

```bash
./gradlew clean build --no-daemon --rerun-tasks
```

The release artifact is attached to the GitHub release rather than committed as a generated repository file.

## Compatibility boundary

This release widens the NeoForge dependency declaration beyond `26.1.2.93` for update compatibility, but it does not claim that every future NeoForge or YUNG's API build is compatible. The helper hash and exact Minecraft/YUNG's API checks intentionally keep activation fail-closed.

## License and attribution

The patch source and artifact are Vonix.Network work under the MIT License. YUNG's API, NeoForge, Minecraft, Better MC 6, and other referenced projects remain separate third-party software with their own licenses and attribution requirements.
