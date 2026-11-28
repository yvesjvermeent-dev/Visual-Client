# Visual HUD (Fabric, Minecraft 1.21.11)

Client-side HUD mod. Visuals only: keystrokes + CPS, FPS, coordinates, module list,
and a dark config screen (Right Shift) with toggles, opacity and accent-colour sliders.

## Build
1. Easiest: generate a fresh 1.21.11 project at https://fabricmc.net/develop (Yarn, Java 21),
   then copy `src/` from here over its `src/` (keep its gradle wrapper + build files).
2. Or use the included build files and run `gradle wrapper` once, then `./gradlew build`.
   Check versions in gradle.properties against fabricmc.net/develop first.
3. Jar ends up in `build/libs/visualhud-1.0.0.jar` -> put it in `.minecraft/mods` with Fabric API.

Config is saved to `config/visualhud.json`.
