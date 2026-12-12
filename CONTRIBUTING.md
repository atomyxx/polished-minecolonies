# Contributing

Use Java 21 and follow the [build instructions](docs/development/BUILD.md). Run `./gradlew clean build` before submitting a change. Do not add dependency JARs or silently replace pinned checksums.

- Keep feature switches independent and enforce server permissions in server handlers.
- Preserve world data and user settings when a feature is disabled. Do not cancel native or unrelated requests.
- Keep world mutations on the server thread and validate incoming packets.
- Release screen callbacks and temporary state when menus close.
- Keep optional integrations guarded and registry contents independent of runtime settings.
- Keep in-game text English and retain third-party attribution.
- Include focused tests and a short description of any manual checks. Use copies of worlds for gameplay tests.

Never commit credentials, logs, private worlds or dependency caches. Test fixtures must remain outside the public addon JAR.

Contributions use GPL-3.0-only. Preserve the notices in [NOTICE](NOTICE) and include matching source when distributing a binary.
