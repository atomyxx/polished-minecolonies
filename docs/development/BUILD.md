# Building

Install a 64-bit Java 21 JDK and set JAVA_HOME.

- Windows: `./gradlew.bat clean build`
- Linux/macOS: `bash ./gradlew clean build`

The first build needs Internet access. Later builds can use `--offline` if all dependencies are cached. No local mod JARs are required.

The JAR is written to `build/libs/`; its corresponding source archive is in `build/distributions/`. The source archive can be unpacked and built without Git. Distribute it alongside the matching binary.

## Dependencies

This branch builds against Minecraft 1.21.1, NeoForge 21.1.268 and MineColonies 1.1.1448. Gradle downloads the dependencies listed in `gradle/baseline-mods.json` and verifies their SHA-256 checksums.

Use `-PcheckMinimum` to test MineColonies 1.1.1420. Use `-PcheckBeta` for 1.1.1457-snapshot. Each profile writes to its own directory under `build/`.

## Checks

The compatibility profiles change only MineColonies. File names and checksums are pinned in `gradle/compatibility-minimum.json` and `gradle/compatibility-beta.json`.

`build` runs unit tests, published-bytecode compatibility checks and packaging checks. These do not replace gameplay testing. Tests and development fixtures are excluded from the addon JAR.

Archive order and timestamps are normalized.

The public source archive excludes internal reports, logs, worlds and caches. `preparePublicRepository` copies that reviewed archive to `build/public-repository` without local Git history.

## Wiki text

The Buildings Info converter is in `tools/wiki/`. Run `node tools/wiki/build.cjs --check` to check the committed generated text. Normal builds use the committed resources and do not access the Wiki or require Node.js.
