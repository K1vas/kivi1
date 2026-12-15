# KIVI CLIENT 2.0 work-in-progress

Changes in this source update:
- Removed the blanket singleplayer-only gate from module activation. This does not bypass server authority; server-side movement validation still applies.
- Added 12 selectable color palettes (Purple, Violet, Pink, Ocean, Crimson, Emerald, Blood, Orange, White, Midnight, Aqua, Rainbow).
- Added a compact theme selector to the Click GUI: left-click cycles forward, right-click backward. Selected palette is saved in `config/kivi-client.json`.
- Added a NameTags HUD roster showing tracked remote players, held item, and armor names. It is independent of line of sight, but it is a screen-side roster rather than floating labels above player models.
- Updated client version to 2.0.0.

Build requires Java 21 and Gradle 9.2.1 / Fabric Loom. This environment did not contain Gradle or the Gradle wrapper JAR, so a compiled JAR could not be verified here. Build locally with `gradle build` after installing Gradle 9.2.1, or restore the wrapper JAR and run `gradlew.bat build` on Windows.
