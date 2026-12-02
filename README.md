# Aux HUD

Aux HUD is a client-side NeoForge mod that adds an auxiliary in-game HUD.

## Features

- **Inventory overview** — a 27-slot main-inventory grid above the hotbar. Off by default; normal and mini scale, horizontal or vertical.
- **Effect readout** — replaces the vanilla top-right effect icons and adds duration and amplifier text. Effects are fixed in the vanilla position.
- **Armor panel** — a movable bottom-corner panel with four equipment slots, durability percentages and empty-slot icons.
- **Hands/counters panel** — a movable bottom-corner panel with main-hand and offhand slots, plus counter cells registered through the public API.
- **Public counter API** — other mods can add their own icon + text cells to the panel with a few lines of code; see [API.md](API.md).
- HUD layers hide during the loading overlay and level-loading screens.

## Supported versions

| Minecraft | NeoForge | Java | Artifact |
| --- | --- | --- | --- |
| 1.21.1 | 21.1.267 or newer 21.1.x | 21 | `aux_hud-1.21.1-neoforge-21.1.267-<version>.jar` |
| 26.3 | 26.3.0.100 or newer 26.3.x | 25 | `aux_hud-26.3-neoforge-26.3.0.100-<version>.jar` |

Each target is built from the same shared sources plus a per-version client overlay, so the HUD behaves the same everywhere while using that version's own rendering and item APIs. Pick the jar that matches your game version; they are not interchangeable.

Aux HUD is a client-side information mod, the same way Inventory HUD+ is. There is nothing to install on the dedicated server: it does not need the mod, and the mod has no effect there. The metadata marks it with `displayTest="IGNORE_ALL_VERSION"` and client-side dependencies, so a server without it causes no red X on the multiplayer server list.

Aux HUD is incompatible with **Inventory HUD+** because both take over the same HUD areas; remove one of them before launching.

## Relationship to Inventory HUD+

Aux HUD is an **unofficial, non-affiliated alternative** to [Inventory HUD+](https://modrinth.com/mod/inventoryhudplus), which is not endorsed by, sponsored by, or otherwise associated with that mod or its author.

The original project grew out of studying Inventory HUD+ to understand how its HUD was laid out and how it behaved. Its source has since been largely rewritten; what remains is the idea of the feature set and the way the panels are arranged, not its code. No Inventory HUD+ classes, assets or other files are included in Aux HUD.

Inventory HUD+ **Copyright © DmitryLovin**, All Rights Reserved. Its license permits using the mod, including it in modpacks, and showing it in videos and streams; every other use requires the author's individual permission. Aux HUD claims no rights over that work and is not a continuation, port or fork of it. If you want the original mod, use the official release from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/inventory-hud-forge) or Modrinth.

### How Aux HUD differs

| | Inventory HUD+ | Aux HUD |
| --- | --- | --- |
| Inventory HUD | Yes, configurable grid | Yes, off by default |
| Effect readout | Duration **or** a duration bar, configurable | Duration text with a colored warning under 10 s, fixed in the vanilla slot |
| Armor panel | Durability plus free-slot and arrow counts | Durability percentages in the bar's own colour, no ammunition or free-slot readout |
| Hand slots | Not a separate panel | Main-hand and offhand cells in a dedicated panel |
| Extension API | None | Public counter API other mods can register into |
| Configuration | Config screen with many options | Small settings screen; positions set by dragging |
| Column layout | Separate toggles per HUD | Armor and hands panels share one style switch |

Aux HUD is narrower on purpose: it ships fewer options and exposes an API instead of modelling every case itself. If you need the original feature set, use Inventory HUD+.

## Controls

| Action | Default |
| --- | --- |
| Open HUD settings | `O` |

All keys can be rebound in **Options -> Controls -> Aux HUD**.

The settings screen toggles each panel and opens the drag editor for the inventory, armor and hands/counters panels. Effects are fixed.

Settings are stored in `config/auxhud-hud.json`; delete it to reset everything.

## Durability display

Equipment cells show wear as a percentage to the right of the icon, and the number is tinted with the exact colour the running game version uses for that item's durability bar. The tint therefore follows the item, not a fixed palette: a nearly broken tool is red, a fresh one is green, and items from other mods that define their own bar colour are honoured too.

No durability bar is drawn inside the cell. The percentage already carries that information, and a bar behind the icon only adds clutter at this size. Stack counts follow the same rule in reverse: they appear in the vanilla bottom-right corner of the icon rather than as text, because that is where players already look for them.

## Troubleshooting

- **HUD missing during loading:** intentional; it returns when the world is ready.
- **HUD in the wrong place:** press `O`, reset the positions, or delete `config/auxhud-hud.json`.
- **Missing class or mixin after an update:** run `gradle clean build` and restart the game.
- **Wrong jar for the game version:** check the table under [Supported versions](#supported-versions); a 1.21.1 build will not load on 26.3 and vice versa.

## Building from source

- JDK 21 for the 1.21.1 target, JDK 25 for the 26.3 target
- Gradle 9.9.1 on `PATH`; no wrapper is included
- Network access on the first build

The build target is chosen by `minecraft_version` in `gradle.properties`, and every target has its own `props_<version>_*` block there:

```
gradle build                                   # the version currently in gradle.properties (1.21.1)
gradle build -Pminecraft_version=26.3          # the 26.3 target
gradle printRunLayout                          # show the resolved target, overlay and run directories
```

The jar is written to `build/libs/` under the name listed in [Supported versions](#supported-versions). Use `gradle clean build` when switching targets, since the output directory and the resource cache are shared between them.

Sources are split in two layers:

- `src/main` holds everything that does not touch version-specific APIs: the configuration, the HUD layout and drawing logic (which goes through the `HudCanvas` and `HudEnvironment` abstractions), and the public API.
- `src/versions/<minecraft_version>` holds the client overlay for one target: the event wiring, the settings and drag-editor screens, the mixin, and the implementations of `HudCanvas` and `HudEnvironment` that call that version's own rendering and item methods.

Adding a target means adding a `props_<version>_*` block, a `src/versions/<version>` overlay, and nothing else.

For development, `gradle runClient` uses the versioned directory under `run/`. There is no `runServer`: this mod has no server component, so a dedicated server run would not load anything from it.

## License

Aux HUD is licensed under **AGPL-3.0-only**. See [LICENSE](LICENSE) for the full text.

This license covers the Aux HUD code base only. Inventory HUD+, which is referenced in [Relationship to Inventory HUD+](#relationship-to-inventory-hud) as an unrelated project that inspired the feature set, is **Copyright © DmitryLovin, All Rights Reserved** and is not distributed, relicensed or covered by the AGPL grant above. Any copyright or attribution notice relating to Inventory HUD+ belongs to its author rather than to Aux HUD.
