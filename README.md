# Herbiboar Plus

An add-on for RuneLite's built-in **Herbiboar** plugin that **fills in the tile markers** instead of only outlining them, so the trail is much easier to see.

It doesn't track the trail itself. It reads what the built-in Herbiboar plugin is tracking and fills in exactly the tiles it highlights, using the colors and show/hide options from the Herbiboar plugin's settings.

**Requires the built-in `Herbiboar` plugin to be turned on.** It works alongside [Herbi AFK](https://github.com/Maurits825/herbi-afk).

## Settings
- **Fill opacity:** how solid the fill is, from 0 (clear) to 255 (solid).
- **Fill start objects / trail / trail objects / end tunnels:** choose which markers get filled.

Colors are set in the Herbiboar plugin's own settings. When its "Show clickboxes" option is on, it already fills trail objects and tunnels, so this add-on leaves those alone.

## Building
```
./gradlew jar
```
The jar is written to `build/libs/`. To use it in a developer-mode client, copy it into `~/.runelite/sideloaded-plugins/`.

## Credits
- Trail data (search spots and footprints) comes from the built-in RuneLite Herbiboar plugin (Tyler, dekvall and RuneLite contributors).
- The approach of reading the built-in plugin's state comes from [Herbi AFK](https://github.com/Maurits825/herbi-afk) by Maurits825.

Licensed under the BSD 2-Clause License (see `LICENSE`).
