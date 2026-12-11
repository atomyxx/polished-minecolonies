# Compatibility

Use Minecraft **1.20.1** and Forge. Minecraft 1.20 and 1.21.1 are not supported by this file.

| Configuration | Checks |
|---|---|
| Forge 47.4.0, MineColonies 1.1.1318, Structurize 1.0.825-snapshot | Automated tests and dedicated-server fixtures |
| Forge 47.4.0, MineColonies 1.1.1330-snapshot, Structurize 1.0.825-snapshot | Same tests and fixtures, same addon binary |
| Forge 47.4.10, MineColonies 1.1.1318, Structurize 1.0.826 | Single-player gameplay review |

The accepted MineColonies range runs from 1.20.1-1.1.1318 through 1.20.1-1.1.1330-snapshot. Intermediate snapshots have not all been individually tested. Versions outside this range need another compatibility check.

## Installation sides

Install matching addon versions on server and clients for the full feature set. Client-only use on a server without the addon provides limited interface features. A server with the addon requires clients to have its registered content.

Server-backed actions follow server permissions and configuration. A client cannot enable a feature disabled by the server.

## Optional integrations

JEI supports recipe autofill; it is not needed for recipe ordering. Simple Storage Network provides Warehouse inventory access and needs its own dependencies. MineColonies Compatibility and Tweaks are not required.

Full dedicated SSN gameplay, two-player interaction and long-running populated-colony behavior have not all been tested. See [Known Issues](Known-Issues).
