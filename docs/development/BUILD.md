# Building

Install a 64-bit Java 17 JDK and set JAVA_HOME.

- Windows: `./gradlew.bat clean build`
- Linux/macOS: `bash ./gradlew clean build`

The first build needs Internet access. Later builds can use `--offline` if all dependencies are cached. No local mod JARs are required.

The JAR is written to `build/libs/`; its corresponding source archive is in `build/distributions/`. The source archive can be unpacked and built without Git. Distribute it alongside the matching binary.

## Dependencies

The normal build uses Minecraft 1.20.1, Forge 47.4.0, MineColonies 1.1.1332 and Structurize 1.0.825-snapshot. Exact dependency coordinates and SHA-256 hashes are pinned in `gradle/baseline-mods.json`. A checksum mismatch fails the build.

The beta compatibility profile substitutes MineColonies 1.1.1339-snapshot using `gradle/compatibility-beta.json`:

```text
./gradlew.bat build -PcompatibilityProfile=beta
```

Its output is isolated in `build/compatibility-beta`. Normal builds continue using stable dependencies. All profiles run the same automated tests.

Use `-PcompatibilityProfile=minimum` to test MineColonies 1.1.1318. The minimum and beta profiles write to separate directories under `build/`.

## Checks

`build` runs unit tests, published-bytecode compatibility checks and packaging checks. These do not replace gameplay testing. Tests and development fixtures are excluded from the addon JAR.

Archive order and timestamps are normalized. Reproducibility has been checked on Windows with Java 17.0.18 and cached dependencies; this does not establish identical output on every OS/JDK combination.

The public source archive excludes internal reports, logs, worlds and caches. `preparePublicRepository` copies that reviewed archive to `build/public-repository` without local Git history.

## Wiki text

The Buildings Info converter is in `tools/wiki/`. Run `node tools/wiki/build.cjs --check` to check the committed generated text. Normal builds use the committed resources and do not access the Wiki or require Node.js.
