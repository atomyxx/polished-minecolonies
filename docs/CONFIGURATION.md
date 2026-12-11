# Configuration

This reference describes 0.1.0. Existing keys remain; client `recipeReorder` now separates recipe ordering from autofill. On first upgrade, an absent new key inherits the old `recipeTeaching` value; an explicit new value wins. See [known limitations](KNOWN-LIMITATIONS.md) for compatibility notes.

## Where settings live

- Client: `config/polishedminecolonies-client.toml`, or Mods → Polished MineColonies → Config for the exposed menu options.
- Server/world: `<world>/serverconfig/polishedminecolonies-server.toml`. Single-player uses its world's server configuration too.
- `defaultconfigs/` supplies defaults for new worlds; it does not replace an existing world's server configuration.

Server settings apply to all players in that world. A client checkbox cannot enable a server-disabled operation. Hiding a client menu does not disable its server behavior. Server-file options are listed below even when they do not have an in-game checkbox; `tavernGuestSync` is one such independent option.

If the full addon is installed on a server, install the matching addon on its clients. Installing it only on a client is a separate, partially verified profile; do not assume that every feature works without a server installation.

## Applying changes safely

For client menu options, use the configuration screen and reopen the affected menu. For manual file edits, stop the game first. Universal live transitions of already open screens are not certified.

For server options, stop the world/server, edit its file, then restart. External TOML edits while running can be missed by the configuration watcher. This conservative procedure is a supported way to apply settings, not a claim that every feature intrinsically requires a restart.

The two stock flags have an explicit live-update command, requiring operator permission level 4:

```text
/polishedminecolonies stockconfig
/polishedminecolonies stockconfig composterStock false
/polishedminecolonies stockconfig composterStock true
/polishedminecolonies stockconfig crusherProcessing false
/polishedminecolonies stockconfig crusherProcessing true
```

The first command reports active values; the others apply and save one flag. Reopen the affected menu afterwards. Live delivery/toggle/rejoin scenarios passed user testing in single-player. Dedicated-server request fixtures and command persistence were tested separately; physical courier gameplay on a dedicated colony remains unverified.

## Client feature switches

All keys below are under `[blocks]`. Active client switches default to `true`. Legacy client `colonyMapTeleport` defaults to `false` and is ignored: the world/server setting now decides for everyone. `citizenJob` is no longer a setting.

The in-game screen uses descriptive names without internal block numbers. Its tooltips separate the feature description, client/server support and any additional mod requirements. The additional-mod paragraph is omitted when no extra mod is needed. The underlying TOML keys and saved values are unchanged.

The screen starts with citizen skills, citizen history, the Resource Scroll, recipe teaching, minimum stock, Tavern guests, research and Warehouse SSN. Composter, Crusher, Town Hall optimization, kitchen/bakery menu controls, students, death locations, Buildings Info, mine guards and herder gates follow. Colony Map 2 is last; its tooltip explicitly notes world/server rules and colony permissions.

| Key | Controls | Additional requirement |
|---|---|---|
| `citizenMenu` | Citizen title and skill/profession tooltips | Native MineColonies data |
| `resourceScroll` | Resource search and pinned side panel | Native resource data |
| `recipeTeaching` | JEI output filling and brewing chain preview | JEI on client |
| `recipeReorder` | Drag ordering of learned recipes | Server addon and server `recipeReorder` |
| `composterMenu` | Per-item reserve fields | Server addon; `composterStock` controls the rules |
| `crusherMenu` | Automatic processing controls | Server addon; `crusherProcessing` controls the rules |
| `researchMenu` | University research workspace | Native research rules and permissions |
| `warehouseInventory` | SSN warehouse tab | SSN, server addon and server `warehouseInventory` |
| `townHallOptimizer` | Citizen optimization page | Server addon and server `townHallOptimizer` |
| `diningMenu` | Dish recipe previews and Dining Hall shortcuts | Native recipes and menu selections |
| `tavernGuests` | Tavern guest list | Server `tavernGuestSync` separately controls extra synchronization |
| `students` | Training progress, hiring and return to previous workplace | Server addon and `studentProgress` |
| `citizenHistory` | History screen | Server addon and recorded history |
| `deathLocations` | Graveyard coordinates | Death-message changes are a separate server option |
| `colonyMapTeleport` | Legacy client preference, ignored | Use the world/server setting instead |
| `buildingScroll` | Buildings Info opened from the Build Tool | Key retains its historical name; no Building Scroll item is required |
| `minimumStock` | Stack editing, item totals and personal row order | Native minimum-stock rules |

These are configuration ownership descriptions, not certification of all client-only installation paths.

## Server feature switches

All keys below are under `[blocks]` and default to `true`, except `colonyMapTeleport`, which defaults to `false`. Existing saved values are retained.

| Key | Controls | What disabling preserves |
|---|---|---|
| `composterStock` | Individual composter reserve thresholds | Saved per-item values; marked existing requests use their saved general fallback; delivered items remain |
| `crusherProcessing` | Allowed automatic recipes and warehouse reserves | Saved policy and inventory; native automatic processing resumes; colony orders retain native rules |
| `warehouseInventory` | SSN rack access and equipment sorting protection | Real equipment/items remain; native sorting may move equipment into racks while disabled |
| `townHallOptimizer` | Authorized home/job optimization actions | Assignments already made are not reversed |
| `recipeReorder` | Addon recipe ordering service | Existing recipe order and native recipe controls |
| `studentProgress` | Student progress snapshots | Training and native hiring/firing continue |
| `tavernGuestSync` | Extra synchronization of removed visitors and empty guest lists | Recruitment remains; synchronization falls back to MineColonies; reopen the guest list |
| `citizenHistory` | Citizen history recording | Existing journal data; recording gaps are marked rather than invented |
| `deathLocations` | Coordinates in death messages/events | Existing event text is not rewritten |
| `colonyMapTeleport` | Colony Map 2 for everyone in the world | When disabled, upgraded maps in loaded inventories become ordinary Colony Maps, retaining count and binding. Re-enabling does not reverse conversion. Registry IDs remain registered |
| `mineGuardFireResistance` | Extend the colony's miner fire-resistance research to its mine patrol guards | Research itself is unchanged; this flag does not grant research to other colonies |
| `herderGatePassage` | Assigned herders pass workplace gates without toggling them | Gate blocks and their existing state |

Disabling stock features does not delete cargo already in transit. Linked deliveries can finish through native MineColonies handling; retirement is restricted to eligible addon-owned work. Re-enabling restores stored policies. This is not an undo function for completed processing.

## Personal display preferences

`minimumStockDisplayOrder` is a top-level list, outside `[blocks]`. It stores local row ordering by world/building/module and does not change supply priority. Leave it to the UI rather than editing its serialized entries manually.

Under `[warehouseInventoryPreferences]`:

| Key | Default | Meaning |
|---|---|---|
| `sort` | `"NAME"` | SSN order: `NAME`, `AMOUNT` or `MOD` |
| `downwards` | `false` | Sorting direction |
| `syncJeiSearch` | `false` | Synchronize the warehouse search with JEI |
| `autoFocusSearch` | `true` | Focus the search when opening the inventory |

Disabling a feature is not equivalent to uninstalling the addon. Registrations stay stable while disabled; removing the JAR can leave existing addon items unresolved. Do not delete world data or remove an installed content mod as a substitute for its feature switches.
