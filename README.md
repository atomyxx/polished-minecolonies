# Polished MineColonies

An unofficial MineColonies addon that improves everyday menus and adds optional colony-management tools while keeping the familiar parchment interface.

## Features

- Citizen skill and profession tooltips, plus a History tab.
- Searchable Resource Scroll with a pinned side panel and courier information.
- Recipe autofill with JEI, potion-chain teaching, and drag-to-reorder recipes.
- Editable minimum-stock quantities with total item counts.
- A single-screen research browser and Buildings Info in the Build Tool.
- Tavern guest lists and student management with skill progress.
- Warehouse inventory access through Simple Storage Network.
- Composter and Crusher stock controls, Town Hall job/home optimization, and optional Colony Map 2 teleportation.

Features can be enabled individually in **Mods → Polished MineColonies → Config**. Server-backed features follow the server configuration. See the [feature guide](docs/wiki/Features.md) and [configuration reference](docs/CONFIGURATION.md).

## Installation

Use Minecraft **1.20.1** with Forge **47.4.0 or newer**. The recommended MineColonies version is **1.20.1-1.1.1318**, with Structurize **1.20.1-1.0.825-snapshot or newer** and MineColonies' required companion mods. Forge **47.4.10** and Structurize **1.0.826** have also been tested together with MineColonies 1.1.1318.

The accepted MineColonies range ends at **1.20.1-1.1.1330-snapshot**. Stable and beta endpoints were checked; every intermediate snapshot has not been tested individually. This file does not support Minecraft 1.20 or 1.21.1.

Put one addon JAR in `mods/`. For the full feature set, install matching versions on the server and clients. Replace the previous JAR rather than keeping two versions installed. Back up your world before updating.

Optional integrations:

- **JEI 15.56.0.205** for recipe autofill.
- **Simple Storage Network 1.13.2**, with its own dependencies, for Warehouse inventory access.

MineColonies Compatibility and Tweaks are not required. See [installation](docs/wiki/Installation.md), [compatibility](docs/wiki/Compatibility.md) and [known limitations](docs/KNOWN-LIMITATIONS.md).

## Configuration

Client preferences are in `config/polishedminecolonies-client.toml`. Server settings are stored in the world's `serverconfig/polishedminecolonies-server.toml`. For manual edits, stop the world/server first.

Operators can change the two stock settings while the server is running:

```text
/polishedminecolonies stockconfig
/polishedminecolonies stockconfig composterStock false
/polishedminecolonies stockconfig crusherProcessing false
```

Use `true` to re-enable them and reopen the affected menu. Disabling a feature does not undo completed actions. Colony Map 2 is off by default; disabling it converts upgraded maps to ordinary Colony Maps and re-enabling does not reverse that conversion.

See [migration instructions](docs/MIGRATION.md) when upgrading older development versions or moving from the old `minecoloniesbeauty` Mod ID.

## Build

Install Java 17, then run `./gradlew.bat build` on Windows or `bash ./gradlew build` on Linux/macOS. The first build downloads the pinned dependencies; no local mod JARs are needed.

Outputs:

- `build/libs/polished-minecolonies-0.1.0-mc1.20.1-forge.jar`
- `build/distributions/polished-minecolonies-0.1.0-mc1.20.1-forge-source.zip`

The source archive contains code, resources, tests, build scripts and required licenses. See [build instructions](docs/development/BUILD.md) and [contributing](CONTRIBUTING.md).

## License

**GPL-3.0-only**. See [LICENSE](LICENSE) and [NOTICE](NOTICE). Third-party material retains its existing licenses and attribution. Buildings Info includes adapted MineColonies Wiki text with its source and license; native artwork comes from installed game/mod resources.

This project is not affiliated with or endorsed by the MineColonies team.
