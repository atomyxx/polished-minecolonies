# Polished MineColonies

**THIS PROJECT IS NOT AFFILIATED WITH OR ENDORSED BY THE MINECOLONIES TEAM.**

Polished MineColonies is an unofficial addon for MineColonies. It makes colony menus easier to read and adds new ways to manage citizens, buildings and supplies.

## Features

- Select a citizen's skills to find suitable jobs. Open History to see where they have lived and worked.
- Pin the Resource Scroll to the side of the screen, search for materials and see what couriers are bringing.
- Drag an item from JEI to fill a recipe. The Alchemist can learn missing brewing steps in one go.
- Drag recipes to change their order. Edit Minimum Stock in stacks and see the total number of items.
- Search all research branches from one screen.
- Use the Build Tool to check building recipes and construction materials.
- Recruit guests from the Tavern's guest list.
- Track each student's progress at training buildings.
- Browse Warehouse racks with Simple Storage Network.
- Set a separate Warehouse reserve for each item the Composter uses.
- Let the Crusher process several materials without having to switch recipes by hand.
- Use the Town Hall to match citizens to jobs or move them closer to work.
- Enable Colony Map 2 to teleport to buildings and citizens where server rules allow it.

See the [feature guide](https://github.com/atomyxx/polished-minecolonies/wiki/Features) for details.

## Installation

**Minecraft 1.20.1** — Use Forge **47.4.0 or newer**. We recommend MineColonies **1.20.1-1.1.1318**, Structurize **1.0.826** and the other mods required by MineColonies. Forge accepts MineColonies versions from **1.20.1-1.1.1318** through **1.20.1-1.1.1330-snapshot** for this addon.

**Minecraft 1.21.1** — The [development build](https://github.com/atomyxx/polished-minecolonies/tree/1.21.1) targets NeoForge **21.1.268**, MineColonies **1.1.1420-1.21.1** and Structurize **1.0.840-1.21.1**. Use Java 21 and install the dependencies required by MineColonies.

Put one addon JAR in `mods/`. For the full feature set, install matching versions on the server and clients. Replace the previous JAR rather than keeping two versions installed. Back up your world before updating.

Optional integrations:

- **JEI 15.56.0.205** for recipe autofill.
- **Simple Storage Network 1.13.2**, with its own dependencies, for Warehouse inventory access.

MineColonies Compatibility and Tweaks are not required. See [installation](https://github.com/atomyxx/polished-minecolonies/wiki/Installation), [compatibility](https://github.com/atomyxx/polished-minecolonies/wiki/Compatibility) and [known limitations](https://github.com/atomyxx/polished-minecolonies/wiki/Known-Issues).

## Configuration

Open **Mods → Polished MineColonies → Config** to turn individual features on or off. Hover over a setting to see what it does. In multiplayer, the server controls shared settings.

Colony Map 2 is off by default. Turning it off converts upgraded maps to ordinary Colony Maps. Turning it back on does not restore them.

See the [configuration guide](https://github.com/atomyxx/polished-minecolonies/wiki/Configuration) and [update instructions](https://github.com/atomyxx/polished-minecolonies/wiki/Installation#updating).

## Build

Install Java 17, then run `./gradlew.bat build` on Windows or `bash ./gradlew build` on Linux/macOS. The first build downloads the pinned dependencies; no local mod JARs are needed.

Outputs:

- `build/libs/polished-minecolonies-0.1.0-mc1.20.1-forge.jar`
- `build/distributions/polished-minecolonies-0.1.0-mc1.20.1-forge-source.zip`

The source archive contains code, resources, tests, build scripts and required licenses. See [build instructions](docs/development/BUILD.md) and [contributing](CONTRIBUTING.md).

## License

**GPL-3.0-only**. See [LICENSE](LICENSE) and [NOTICE](NOTICE). Third-party material retains its existing licenses and attribution. Buildings Info includes adapted MineColonies Wiki text with its source and license; native artwork comes from installed game/mod resources.
