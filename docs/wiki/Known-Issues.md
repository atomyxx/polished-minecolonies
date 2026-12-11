# Known issues

- Manual TOML changes during play may be missed. Use stockconfig for the two stock flags; otherwise stop, edit and restart.
- Install the addon on both server and clients for its full functionality.
- History cannot recover events that were never recorded or reliably separate older ambiguous entries.
- Brewing chains may be partly accepted if capacity runs out or recipes change concurrently. Inspect the learned recipes before retrying.
- Full dedicated SSN gameplay, two-player interaction and long-running populated-colony behavior have not all been tested.

The SSN integration may log an absent-class warning when SSN is not installed; startup without it has been tested.

## Reporting a problem

Include Minecraft, Forge, MineColonies, addon and optional-mod versions; relevant settings; reproduction steps; expected and actual behavior. For UI problems, add a screenshot and GUI scale. For delivery problems, include item counts and whether a courier was already delivering.

Attach relevant logs or crash reports after removing passwords, tokens, private addresses and personal filesystem details. Do not upload an entire world unless needed.

See [Compatibility](Compatibility) and [Configuration](Configuration).
