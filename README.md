# Herbiboar Plus

A RuneLite plugin that combines the built-in **Herbiboar** plugin with **[Herbi AFK](https://github.com/Maurits825/herbi-afk)** and adds a few extras, so you only need one plugin for Herbiboar hunting.

**Turn off the built-in Herbiboar plugin and Herbi AFK when using this**, or both will draw.

## Features
- Everything from the built-in Herbiboar plugin: start rocks, trail footprints, trail objects and end tunnels.
- **Filled tile markers** instead of outlines, with adjustable opacity.
- **Minimap arrow** to the next search spot, the end tunnel, the herbiboar, or the nearest trail start.
- **Herbiboar highlight** (outline, hull or tile).
- **Path lines** on the world and the minimap, optionally drawn from your position.
- **AFK helpers:** only the correct trail object is left-clickable, Fossil Island NPC and tree menus are hidden, and an optional no-loot mode.

## Building
```
./gradlew jar
```
The plugin jar is written to `build/libs/`. To use it in a developer-mode client, copy it into `~/.runelite/sideloaded-plugins/`.

## Credits
- The built-in RuneLite Herbiboar plugin (Tyler, dekvall and RuneLite contributors).
- [Herbi AFK](https://github.com/Maurits825/herbi-afk) by Maurits825.
- Minimap arrow and path-line drawing from [Quest Helper](https://github.com/Zoinkwiz/quest-helper) by Zoinkwiz.

Licensed under the BSD 2-Clause License (see `LICENSE`).
