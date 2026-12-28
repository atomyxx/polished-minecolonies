# Polished MineColonies

**THIS PROJECT IS NOT AFFILIATED WITH OR ENDORSED BY THE MINECOLONIES TEAM.**

Polished MineColonies is an unofficial addon that expands existing MineColonies menus with more detailed information, additional controls and new ways to manage citizens, buildings and resources.

## Features

Each feature works independently. You can turn individual features on or off in [Configuration](#configuration).

- Select a citizen's skills to find suitable jobs. Open History to see where they have lived and worked.
- Pin the Resource Scroll to the edge of the screen to view and search your building materials while browsing a chest or rack.
- Drag an item or potion from JEI to fill a recipe.
- Choose which missing crafting or brewing steps to teach. Hover over a step to preview it and check how many recipe slots your selection needs.
- Drag recipes to change their order. Edit Minimum Stock in stacks and see the total number of items.
- Search all research branches from one screen.
- Use the Build Tool to check building recipes and construction materials.
- Recruit guests from the Tavern's guest list.
- Track each student's progress at training buildings.
- Browse Warehouse racks with Simple Storage Network.
- Set a separate Warehouse reserve for each item the Composter uses.
- Let the Crusher process several materials without having to switch recipes by hand.
- Animal herders can walk through closed fence gates at their workplace without opening them.
- Use the Town Hall to match citizens to jobs or move them closer to work.
- Enable Colony Map 2 to teleport to buildings and citizens where server rules allow it.

See the [feature guide](https://github.com/atomyxx/polished-minecolonies/wiki/Features) for details.

## Installation

**Minecraft 1.20.1** — Use Forge **47.4.0 or newer**. We recommend MineColonies **1.20.1-1.1.1332**, Structurize **1.0.826** and the other mods required by MineColonies. The addon accepts MineColonies versions from **1.20.1-1.1.1318** through **1.20.1-1.1.1339-snapshot**.

**Minecraft 1.21.1** — Use NeoForge **21.1.268 or newer**. We recommend MineColonies **1.1.1448-1.21.1**, Structurize **1.0.840** and the other mods required by MineColonies. The addon accepts MineColonies versions from **1.1.1420-1.21.1** through **1.1.1457-1.21.1-snapshot**.

Back up your world before updating. Put the addon JAR for your Minecraft version in `mods/` and remove any older copy. For the full feature set, install matching versions on the server and all clients.

### Optional integrations

- **JEI** enables recipe autofill. Use **15.56.0.205** or a later 15.x build for Minecraft 1.20.1, or **19.19.6.235** or a later 19.x build for Minecraft 1.21.1.
- **Simple Storage Network 1.13.2** adds inventory access to the Warehouse. Install its required dependencies as well.

MineColonies Compatibility and Tweaks are not required. See [installation](https://github.com/atomyxx/polished-minecolonies/wiki/Installation), [compatibility](https://github.com/atomyxx/polished-minecolonies/wiki/Compatibility) and [known limitations](https://github.com/atomyxx/polished-minecolonies/wiki/Known-Issues).

## Configuration

Open **Mods → Polished MineColonies → Config** to turn individual features on or off. Hover over a setting to see what it does. In multiplayer, the server controls shared settings.

Colony Map 2 is off by default. Turning it off converts upgraded maps to ordinary Colony Maps. Turning it back on does not restore them.

See the [configuration guide](https://github.com/atomyxx/polished-minecolonies/wiki/Configuration) and [update instructions](https://github.com/atomyxx/polished-minecolonies/wiki/Installation#updating).

## Build

Choose the branch for your Minecraft version and install the matching JDK. Each branch builds one version of the addon.

| Minecraft | Branch | JDK | Output JAR |
| --- | --- | --- | --- |
| 1.20.1 | [1.20.1](https://github.com/atomyxx/polished-minecolonies/tree/1.20.1) | 17 | `polished-minecolonies-0.2.0-mc1.20.1-forge.jar` |
| 1.21.1 | [1.21.1](https://github.com/atomyxx/polished-minecolonies/tree/1.21.1) | 21 | `polished-minecolonies-0.2.0-mc1.21.1-neoforge.jar` |

The `main` branch also builds Minecraft 1.20.1.

From the repository root, run `.\gradlew.bat build` on Windows or `bash ./gradlew build` on Linux or macOS. Gradle downloads the required dependencies on the first build.

You'll find the addon JAR in `build/libs/` and the matching source archive in `build/distributions/`.

The source archive contains code, resources, tests, build scripts and required licenses. See [build instructions](docs/development/BUILD.md) and [contributing](CONTRIBUTING.md).

## License

**GPL-3.0-only**. See [LICENSE](LICENSE) and [NOTICE](NOTICE). Third-party material retains its existing licenses and attribution. Buildings Info includes adapted MineColonies Wiki text with its source and license; native artwork comes from installed game/mod resources.
