# Known limitations

- Install matching addon versions on server and clients for the full feature set. A server with the addon cannot accept a client missing its registered content.
- Client-only use on a server without the addon provides only supported interface features; server-backed actions are unavailable.
- External TOML edits while running may not apply reliably. Use the stockconfig commands for stock settings; otherwise stop, edit and restart.
- History cannot reconstruct events that were never recorded or safely separate older ambiguous entries.
- Brewing chains may be partly accepted if recipe capacity runs out or another player edits recipes concurrently. Reopen the learned recipes before retrying.
- Full dedicated-server SSN gameplay, two-player interactions and long-running populated-colony scenarios have not all been tested.
- Minecraft 1.20 and 1.21.1 are not supported by this file.

Single-player functionality was checked on Minecraft 1.20.1, Forge 47.4.10, MineColonies 1.1.1318 and Structurize 1.0.826. Automated tests and dedicated-server fixtures also cover the pinned baseline and MineColonies 1.1.1330-snapshot. These checks do not guarantee compatibility with every modpack.

The optional SSN integration may log an absent-class warning when SSN is not installed; startup without SSN has been tested.

When reporting a problem, include mod versions, relevant settings, reproduction steps and logs. Remove passwords, tokens, server addresses and personal filesystem details. For UI issues, include a screenshot and GUI scale.
