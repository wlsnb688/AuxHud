# Aux HUD

Aux HUD is a client-side NeoForge mod for **Minecraft 1.21.1** that adds an auxiliary
in-game HUD.

## Features

- **Inventory overview** — a 27-slot main-inventory grid above the hotbar. Off by default;
  normal and mini scale, horizontal or vertical.
- **Effect readout** — replaces the vanilla top-right effect icons and adds duration and
  amplifier text. Effects are fixed in the vanilla position.
- **Armor panel** — a movable bottom-corner panel with four equipment slots, durability
  percentages and empty-slot icons.
- **Hands/counters panel** — a movable bottom-corner panel with main-hand and offhand slots,
  plus counter cells registered through the public API.
- **Public counter API** — other mods can add their own icon + text cells to the panel with a
  few lines of code; see [API.md](API.md).
- HUD layers hide during the loading overlay and level-loading screens.

## Requirements

| Item | Version |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.267 or newer 21.1.x |
| Java | 21 |

Aux HUD is a client-side information mod, the same way Inventory HUD+ is. There is nothing to
install on the dedicated server: it does not need the mod, and the mod has no effect there.
The metadata marks it with `displayTest="IGNORE_ALL_VERSION"` and client-side dependencies, so
a server without it causes no red X on the multiplayer server list.

Aux HUD is incompatible with **Inventory HUD+**; remove that mod before launching.

## Controls

| Action | Default |
| --- | --- |
| Open HUD settings | `O` |

All keys can be rebound in **Options -> Controls -> Aux HUD**.

The settings screen toggles each panel and opens the drag editor for the inventory, armor
and hands/counters panels. Effects are fixed.

Settings are stored in `config/auxhud-hud.json`; delete it to reset everything.

## API for mod developers

Aux HUD exposes a small client-side API so other mods can display their own values in the
hands/counters panel. A counter is one 16x16 icon plus a text value:

```java
AuxHudApi.registerCounter(SimpleHudCounter
        .builder(ResourceLocation.fromNamespaceAndPath("examplemod", "xp_level"))
        .order(200)
        .icon(player -> new ItemStack(Items.EXPERIENCE_BOTTLE))
        .value(player -> player.experienceLevel)
        .build());
```

- Cells are ordered by `order()`.
- `visibleWhen(player -> ...)` hides a cell and shrinks the panel.
- Register from client setup. Throwing counters are skipped instead of breaking the HUD.

Full guide, optional-dependency pattern and a custom-icon example: [API.md](API.md).

## Troubleshooting

- **HUD missing during loading:** intentional; it returns when the world is ready.
- **HUD in the wrong place:** press `O`, reset the positions, or delete `config/auxhud-hud.json`.
- **Missing class or mixin after an update:** run `gradle clean build` and restart the game.

## Building from source

- JDK 21
- Gradle 9.9.1 on `PATH`; no wrapper is included
- Network access on the first build

```
gradle build
```

The jar is written to
`build/libs/aux_hud-1.21.1-neoforge-21.1.267-0.1.0-Alpha.jar`. Use `gradle clean build` for
stale output. For development, `gradle runClient` uses the versioned directory under `run/`.
There is no `runServer`: this mod has no server component, so a dedicated server run would
not load anything from it.

## License

Aux HUD is licensed under **AGPL-3.0-only**. See [LICENSE](LICENSE) for the full text.
