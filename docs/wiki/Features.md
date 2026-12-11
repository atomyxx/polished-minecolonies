# Features

Settings are under **Mods → Polished MineColonies → Config**. Hover over a checkbox for its description and requirements. Client switches control the interface; server settings govern server-backed actions. See [Configuration](Configuration).

## Citizens and training

| Feature | Where to use it |
|---|---|
| Skills and professions | Citizen first page: hover over a skill to see matching jobs. Select one or two skills to narrow the list; primary skills are green and secondary skills yellow |
| History | Citizen History tab: recorded changes to jobs, homes and health, grouped by day. A partial-history notice means earlier events are unknown |
| Tavern guests | Tavern Guests tab: inspect and recruit visitors without finding each NPC in person |
| Students | Library, Archery and Combat Academy: assigned students and hiring candidates in one list, with progress toward trained skill levels |
| Job/home optimization | Town Hall Citizens page: manually run job, housing or combined optimization. These actions do not run automatically and cannot be automatically undone |
| Death locations | Citizen death messages and the Graveyard show coordinates |

The original MineColonies Job page remains unchanged. History does not reconstruct events that were never recorded. Newly created citizens no longer inherit a previous citizen's journal when a numeric ID is reused; old ambiguous entries are not automatically rewritten.

## Resources, recipes and storage

| Feature | What changes |
|---|---|
| Resource Scroll | Search the resource list or pin a side panel alongside other menus. Courier indicators and counts are shown |
| Recipe teaching | Drag a finished JEI item to fill the teaching recipe, then confirm with Done. The alchemist supports potion bases and missing intermediate brewing steps |
| Recipe order | Drag a recipe handle to move it; the list scrolls near its edges. Escape cancels a drag |
| Minimum stock | Edit existing stack quantities, see item totals and drag entries into a personal display order |
| Composter | Set an individual warehouse reserve per item; a blank value inherits the general reserve |
| Crusher | Select allowed materials for automatic processing and use warehouse reserves. Colony orders retain their original rules |
| Kitchen and Bakery | Add or remove a recipe's dish from a chosen Dining Hall menu. Dining Hall tooltips also show recipe previews |
| Warehouse SSN | Access connected racks through the SSN Storage Inventory interface in a Warehouse tab |

Minimum-stock display order does not change supply priorities. Composter/Crusher warehouse reserves are separate from the stack-based Minimum Stock page. Disabling a control on the client does not turn off its server-side rules.

## Planning and optional gameplay

- **Research:** browse branches as tabs on one fullscreen University screen, with search, zoom, panning and researcher status.
- **Buildings Info:** open the information button in the Build Tool for building descriptions, recipes, research requirements and blueprint materials.
- **Hot Boots for mine guards:** extend completed Hot Boots research to guards patrolling a mine in their own colony.
- **Herder gate passage:** animal herders pass through closed fence gates inside their workplace without opening them.
- **Colony Map 2:** select a building or citizen and use Teleport. World/server restrictions and colony permissions still apply. Dragging the map pans it rather than choosing a destination.

JEI and Simple Storage Network are optional, with different requirements. See [Installation](Installation) and [Compatibility](Compatibility).
