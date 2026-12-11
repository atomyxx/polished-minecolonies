# Offline Buildings Info text generation

Run from any working directory with Node.js (no npm packages):

```sh
node tools/wiki/build.cjs --check
```

The command checks byte-for-byte that the committed `introductions.json` is reproducible. A mismatch exits nonzero without writing anything. To deliberately regenerate after reviewing source changes, omit `--check` and review the resource diff. Normal Gradle builds consume the committed JSON and do not require Node.js or access the wiki.

Inputs:

- `src/main/resources/assets/polishedminecolonies/wiki/source/*.mdoc`: 51 committed building pages from the MineColonies Wiki snapshot retrieved 2026-11-18.
- `lookups.json`: worker singular/plural labels extracted from the same snapshot's worker front matter, plus only the translation labels used by item/research macros from the baseline MineColonies English language file. These are source data, not new original prose. Wiki origin: https://github.com/ldtteam/MinecoloniesWiki; MineColonies origin: https://github.com/ldtteam/minecolonies.
- The converter's existing Minecraft 1.20.1 version filtering and markup expansion rules.

The wiki snapshot was originally retrieved from `main`; its exact upstream commit was not recorded. This tool makes the checked-in snapshot reproducible; it does not retroactively establish an upstream commit or update content to today's wiki. See the bundled wiki `NOTICE.txt` and `LICENSE.txt` for attribution and GPL-3.0 text. This is not a choice of license for the entire addon.

No `.tools` files, dependency JARs, downloads or machine-specific paths are required. NOTICE/LICENSE/source files are never overwritten by the converter. Tables and intro selection use the existing conversion rules, preserving current rendering. A future content update must review those rules and attribution separately.
