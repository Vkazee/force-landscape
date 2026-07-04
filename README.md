# Force Landscape Toggle

A small mod for Mindustry (Android/iOS) that adds a **manual** option to the Settings menu to force landscape mode, without needing to change your phone's screen rotation settings.

## Why this mod exists
The official version of Mindustry already includes internal hooks for forcing landscape mode (`Platform.beginForceLandscape()` / `endForceLandscape()`). However, these hooks are only used internally (such as in the Map Editor) and are not exposed to players through the Settings menu. This mod adds a toggle to make that functionality available.

## How to use
1. Install this mod through **Mods > Import Mod** in Mindustry.
2. Open **Settings** and look for the **Force Landscape** category.
3. Enable the **Force Landscape Mode** toggle.
4. The game will automatically stay in landscape mode, even if your device is locked to portrait orientation in the system settings.

## Compatibility
- Android & iOS (uses the game's built-in `mobile` flag).
- `minGameVersion: 158`.