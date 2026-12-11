# Installation

Use a backed-up world or test copy when installing a development build. Stop Minecraft and the server before replacing JARs.

## Baseline

| Component | Pinned version |
|---|---|
| Minecraft | 1.20.1 |
| Forge | 47.4.0 |
| MineColonies | 1.20.1-1.1.1318 |
| BlockUI | 1.20.1-1.0.190-snapshot |
| Structurize | 1.20.1-1.0.825-snapshot |
| Domum Ornamentum | 1.20.1-1.0.296 |
| Multi-Piston | 1.20-1.2.43-RELEASE |

These versions describe the retained build baseline, not a promise that other versions work. Install MineColonies' required companion mods; do not remove a dependency because it is not an addon feature.

## Install the addon

1. Install the Forge/MineColonies baseline and its dependencies.
2. Put one Polished MineColonies JAR in the instance's `mods` folder.
3. In multiplayer, install the same addon build on the server and its clients for the full feature set. Single-player uses the same JAR for both sides.
4. Open **Mods → Polished MineColonies → Config** to choose interface improvements. Read [Configuration](Configuration) before changing server settings.

Do not install multiple addon versions together. MineColonies Compatibility and Tweaks are not dependencies of this addon.

## Optional integrations

| Integration | Version used by the addon | Purpose |
|---|---|---|
| JEI | 15.56.0.205 | Drag an output item into a teaching screen to fill a recipe. Not required for drag ordering |
| Simple Storage Network | 1.20.1-1.13.2 | Warehouse Storage Inventory integration. Install SSN and its own dependencies on both sides |

SSN's dependency closure, including flib, must be supplied according to SSN's requirements. The full optional-mod dedicated-server profile has not been certified. Do not treat the build's compile-time dependencies as a ready-to-use server modpack.

## Updating older prototypes

The first candidate is numbered `0.1.0-rc.1`, following development `0.30.28`. Select it explicitly if a version sorter treats its lower numeric prefix as older. This changes public version numbering, not the Mod ID or saved-data format. Replace the previous JAR on both sides rather than installing the new filename alongside it.

The Mod ID changed from `minecoloniesbeauty` to `polishedminecolonies` in 0.30.25. Replace the old JAR; do not keep both. Back up the complete world and client/server configuration first.

Legacy config files are imported only when the new filenames are absent. Existing new settings win. Old files and legacy stock/history storage keys are retained. Old Colony Map 2 registry entries have migration handlers. Use matching migrated client/server versions.

Rollback means restoring the complete backup and its old JAR together. Retained old configuration files do not make a newly saved world safe to downgrade. Removing the addon can leave its items unresolved; disabling a feature is a separate, safer operation.

Gameplay was also checked on Minecraft 1.20.1 / Forge 47.4.10 / MineColonies 1.1.1318 / Structurize 1.0.826. This is a tested single-player combination.
