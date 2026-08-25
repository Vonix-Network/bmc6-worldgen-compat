# BMC6 Worldgen Compatibility

## Scope

This repository contains the Vonix.Network compatibility patch source and release documentation. YUNG's API, Better MC 6, Minecraft, and NeoForge are separate third-party projects. Their JARs are not redistributed here.

## Target

- Minecraft 26.1.2
- NeoForge 26.1.2.93 and later versions accepted by the declared range
- Java 25
- Dedicated server
- YUNG's API 26.1.2-NeoForge-6.1.1

## License

The patch source and artifact are Vonix.Network work released under the MIT License. Third-party names and software remain subject to their respective licenses and attribution requirements.

## Reproducible build

The pinned Gradle wrapper and NeoForge ModDev toolchain are used. Obtain the separately distributed YUNG's API JAR and place it under `evidence/input-jars/` as documented in `evidence/README.md`, then run:

```text
./gradlew clean build --no-daemon --rerun-tasks
```
