# RavenNest

RavenNest is an "helper" mod for the **Ravenguard** gamemode on Hypixel. 
It adds information and visual overlays directly into the game's interface to make farming and sorting items easier.

The mod requires the [Hypixel Mod API](https://modrinth.com/mod/hypixel-mod-api) mod. It is compatible with [ModMenu](https://modrinth.com/mod/modmenu), but it's not required.
## Features

- **Item rarity background**: displays a background color behind items based on their rarity, in the hotbar and/or the inventory (toggleable separately).
- **Sell price overlay**: displays an item's sell price directly on its slot.
- **Trinket Outline**: outlines the trinkets on the ground (glowing effect, customisable color), never through walls.
- **Mimic Outline**: outlines the bottle mimics (red by default, customisable color), never through walls. Chest mimics are not outlined by this feature.
- **Spike Outline**: outlines the bone spikes of the skeleton warrior (red by default, customisable color), never through walls.
- **Chest Outline**: outlines normal and silver chests (yellow by default, customisable color), never through walls. Chest mimics looking like them are outlined the same way. Opened chests are skipped unless enabled.
- **Lootbag Outline**: outlines the lootbags (white by default, customisable color), never through walls. Opened lootbags are skipped unless enabled.
- **Trinket Sell Highlight**: highlights the trinkets of your inventory in the sell screens (pink by default, customisable color).
- **Mute Weapon Sounds In Hub**: mutes the weapon swing sounds in the hub, except in the Training Grounds. Disabled by default.

Each feature can be enabled or disabled independently. They only act while you are in Ravengard.

## HUD

Some information is displayed on screen, outside of the inventory and containers.

- **Total Defense**: the defense of your armor and of your 4 accessory slots (top left of the inventory), percentage bonuses included (green by default, customisable color).
- **Bow Charge Bar**: shown while holding a bow, in place of the vanilla attack indicator. It fills up as you draw it and turns red once fully drawn.
- `/rn hud`: opens the editor. Drag an element to move it, scroll over it to resize it.

## Configuration

Configuration is done through an in-game command:

```
/rn
```

or

```
/ravennest
```

This command opens a configuration screen where you can enable/disable features and adjust their options (colors, display areas, etc.). If you have ModMenu, you can also access the configuration from the mods menu.

## Project status

RavenNest is a young mod, developed quickly and still being refined. The code quality isn't optimal everywhere yet, and the goal is to improve it over time. New features will be added progressively.

If you run into a bug or weird behavior, feel free to open an issue on the GitHub repo.

## Building

The mod is built for Minecraft 26.2, 26.3 and 26.4 from a single codebase.

```
./gradlew build              # one jar per version, in build/libs/
./gradlew :26.4:runClient    # start the game with a given version
```

- `src/`: code shared by all versions.
- `versions/<version>/`: dependencies of a version, and the classes that only work on it.
- `versions/before-26.4/`: classes shared by 26.2 and 26.3.

Do not run `./gradlew runClient` without a version, it starts every version.

## Contributing

Contributions are welcome, whether it's fixing bugs, improving existing code, or adding features.

To contribute:

1. Fork the repo.
2. Create a branch for your change.
3. Make your changes and test them in-game.
4. Open a pull request explaining what you changed and why.

If you have a feature idea or want to discuss a change before coding, open an issue to talk about it.

## Disclaimer

This mod is not affiliated with Mojang or Hypixel. It's an independent project.

The mod is **entirely client-side**: it doesn't modify server behavior and doesn't provide any unfair competitive advantage, it only displays information already available to the player in a more readable way.

The mod follows [Hypixel's Allowed Modifications guidelines](https://support.hypixel.net/hc/en-us/articles/6472550754962-Hypixel-Allowed-Modifications).
