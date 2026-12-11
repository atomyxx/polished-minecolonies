# Migration

Back up the world and configuration before updating. Stop Minecraft and the server, replace the old addon JAR, and install matching versions on both sides. Do not keep two addon versions installed.

## From release candidates

Version 0.1.0 has the same gameplay code and dependencies as rc.5. Earlier candidates using MineColonies 1.1.1301 need the updated dependency set listed in the installation guide. Forge 47.4.10 and Structurize 1.0.826 have also been tested with MineColonies 1.1.1318.

## From development versions

Public numbering starts at 0.1.0 after development 0.30.x. Select the version explicitly if a launcher sorts it below the development builds.

The Mod ID changed from `minecoloniesbeauty` to `polishedminecolonies` in development 0.30.25. Legacy client/server configuration is copied only when the new file is absent; existing new settings win. Legacy stock/history data keys are retained, and old map registrations are remapped. Do not delete old world data manually.

The recipeReorder client setting is separate from recipeTeaching. On upgrade, an absent recipeReorder key inherits recipeTeaching; explicitly saved values remain unchanged.

Students already enrolled before previous-workplace recording was added may have no Return to work button. No previous workplace is guessed.

## Colony Map 2

The world/server setting controls availability for everyone. The old client preference is ignored. New configurations default to disabled; existing saved values are retained.

Disabling converts upgraded maps in loaded accessible inventories to ordinary Colony Maps while preserving count and binding. Re-enabling does not turn them back into upgraded maps. Offline players and unloaded chunks are handled when loaded. Nested bags and read-only custom inventories are not rewritten directly.

## Rollback

Feature switches do not undo completed crafting, recruitment, research, teleportation or job/home changes. Disabling stock features preserves saved settings and allows protected deliveries to finish normally.

To roll back an update, restore the complete matching world/config backup and its previous mod set. Do not assume a world saved by newer mods can be safely opened with older versions. Uninstalling the addon is different from disabling a feature and can leave addon content unresolved.
