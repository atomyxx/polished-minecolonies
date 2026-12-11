# Configuration

Use **Mods → Polished MineColonies → Config** for the exposed feature checkboxes. Each tooltip explains the feature, client/server support and any additional mod requirements. The checkbox names describe features rather than internal block numbers.

## Files and authority

| Location | Purpose |
|---|---|
| `config/polishedminecolonies-client.toml` | Personal interface preferences |
| `<world>/serverconfig/polishedminecolonies-server.toml` | Server/world behavior; single-player uses this too |
| `defaultconfigs/` | Defaults for newly created worlds, not a replacement for existing world settings |

Server settings apply to all players in that world and take priority over clients. Hiding a client interface does not disable its server behavior. Some server settings are available only in the file.

Feature keys remain under `[blocks]` for compatibility even though the screen no longer shows block numbers.

Recipe autofill (`recipeTeaching`) and recipe ordering (`recipeReorder`) have separate client switches. On upgrade, the new ordering switch inherits the previous combined setting unless it already has its own saved value.

## Server controls

| Key | Controls |
|---|---|
| `composterStock` | Individual composter warehouse reserves |
| `crusherProcessing` | Allowed automatic processing and reserves |
| `warehouseInventory` | Warehouse access through SSN |
| `townHallOptimizer` | Job/home optimization actions |
| `recipeReorder` | Recipe reordering service |
| `studentProgress` | Student progress and return-to-work controls; not whether training occurs |
| `tavernGuestSync` | Extra synchronization when guests are recruited or the guest list becomes empty |
| `citizenHistory` | Recording citizen history |
| `deathLocations` | Coordinates in death messages and events |
| `colonyMapTeleport` | World-wide Colony Map 2 switch, off by default. Disabling replaces upgraded maps with ordinary Colony Maps; re-enabling does not restore them |
| `mineGuardFireResistance` | Hot Boots extension to mine patrols |
| `herderGatePassage` | Herder passage through workplace fence gates |

The `tavernGuestSync` setting is independent of the client Guests checkbox. A visible guest list does not imply that this server synchronization feature is enabled.

Colony Map 2 has no personal client override. In multiplayer the server decides for everyone. In single-player, change the world's setting through Config while that world is open; before opening a world this checkbox is unavailable. Existing saved server values are retained when updating.

While disabled, Colony Map 2 cannot be crafted and JEI hides both the item and its upgrade recipe. Enabling the setting makes them available again.

## Applying changes

After changing a client checkbox, press Done and reopen the affected menu. For manual TOML changes, stop the game/world/server first. External writes while running may not be detected reliably.

Operators with permission level 4 can safely apply the two stock settings while the server is running:

```text
/polishedminecolonies stockconfig
/polishedminecolonies stockconfig composterStock false
/polishedminecolonies stockconfig crusherProcessing false
```

Use `true` to re-enable a setting. The first command shows current values. Reopen building menus after changes. Other server options retain the conservative stop/edit/restart procedure unless separately verified.

## What disabling means

Saved policies and history are retained. Deliveries already in progress may finish through native handling; completed processing is not undone. Re-enabling restores saved per-item policies. Disabling history records a gap rather than inventing events from the unobserved period.

Turning off the feature does not undo job/home optimization, crafting, recruitment, research or previous teleports. Registrations remain stable while features are disabled. Removing the entire addon is not equivalent to disabling it.

Personal SSN sorting preferences and Minimum Stock display order are client settings, not colony supply priorities. The source distribution includes a full key reference and example TOML files.
