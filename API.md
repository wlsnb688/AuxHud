# Aux HUD API

Aux HUD exposes a small, client-side API that lets other mods display their own values in the hands/counters panel. A counter is one 16x16 icon plus a short text value, laid out below the main-hand and off-hand cells.

Aux HUD does not integrate with any other mod on its own: it only renders the counters that are registered here. Adding a counter is the same operation for every consumer, so the example in section 2 shows the whole contract.

The API is source-compatible across every supported Minecraft version. That is why identifiers are plain strings and drawing goes through `HudCanvas` rather than the game's own GUI types: those types were renamed between versions (`ResourceLocation` became `Identifier`, `GuiGraphics` became `GuiGraphicsExtractor`), and a counter written against this API compiles unchanged on all of them.

## 1. Add Aux HUD as an optional dependency

In your `neoforge.mods.toml`:

```toml
[[dependencies.yourmodid]]
modId="auxhud"
type="optional"
versionRange="[0,)"
ordering="NONE"
side="CLIENT"
```

`type="optional"` means your mod loads normally when Aux HUD is absent.

## 2. Register a counter

Keep the API calls in a class that is only loaded when Aux HUD is present. Checking `ModList.get().isLoaded("auxhud")` in one class and calling into a second class is the safest pattern, because the second class is only loaded after the check succeeds.

```java
package com.example.examplemod.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = "examplemod", value = Dist.CLIENT)
public final class ExampleClientSetup {
    private ExampleClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded("auxhud")) {
            ExampleAuxHudIntegration.register();
        }
    }
}
```

```java
package com.example.examplemod.client;

import com.wlsnb.auxhud.api.AuxHudApi;
import com.wlsnb.auxhud.api.SimpleHudCounter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class ExampleAuxHudIntegration {
    private static final String XP_COUNTER = "examplemod:xp_level";

    private ExampleAuxHudIntegration() {
    }

    static void register() {
        AuxHudApi.registerCounter(SimpleHudCounter
                .builder(XP_COUNTER)
                .order(200)
                .icon(player -> new ItemStack(Items.EXPERIENCE_BOTTLE))
                .value(player -> player.experienceLevel)
                .build());
    }
}
```

That is enough: the cell appears in the bottom-right panel and moves with it.

## 3. The `HudCounter` contract

`com.wlsnb.auxhud.api.HudCounter` has four methods, two of them with defaults:

| Method | Purpose |
| --- | --- |
| `String id()` | Unique identifier in `namespace:path` form, for example `"examplemod:xp_level"`. Registering the same id again replaces the counter. |
| `int order()` | Draw order, lower first. Defaults to `1000`; lower values are reserved for the cells Aux HUD ships with. Optional. |
| `boolean isVisible(Player)` | Player-dependent visibility. Hidden counters do not reserve a cell. Defaults to always visible. Optional. |
| `String text(Player)` | Text drawn to the right of the icon. Return `""` for no text. |
| `void renderIcon(HudCanvas, Player, int x, int y)` | Draws the 16x16 icon at `x, y`. Do not translate or scale the canvas. |

`id()` returns a string rather than the game's identifier type on purpose. That type is called `ResourceLocation` on 1.21.1 and `Identifier` on newer versions, so a string keeps one source file compiling against both. Parse it inside your own code if you need a typed identifier.

All methods run on the client render thread once per frame. Registration is thread-safe and can happen during client setup or later (`AuxHudApi.registerCounter` takes effect on the next frame). Use `AuxHudApi.unregisterCounter(id)` to remove a counter.

Counters that throw an exception are skipped for that frame instead of breaking the HUD.

## 4. Custom icon

Use `SimpleHudCounter` for item icons. For a texture or a custom drawing, implement `HudCounter` directly:

```java
public final class ManaCounter implements HudCounter {
    private static final String MANA_COUNTER = "examplemod:mana";
    private static final String MANA_ICON = "examplemod:textures/gui/mana.png";

    @Override
    public String id() {
        return MANA_COUNTER;
    }

    @Override
    public int order() {
        return 300;
    }

    @Override
    public String text(Player player) {
        return Integer.toString(ManaData.get(player));
    }

    @Override
    public void renderIcon(HudCanvas canvas, Player player, int x, int y) {
        canvas.icon(MANA_ICON, x, y);
    }
}
```

`HudCanvas` is the drawing abstraction the HUD uses internally. The methods a counter is likely to need:

| Method | Purpose |
| --- | --- |
| `item(ItemStack, int x, int y)` | Draws an item with its stack count and durability decorations. |
| `itemWithoutCount(ItemStack, int x, int y)` | Draws an item without the corner count. |
| `icon(String texture, int x, int y)` | Draws a 16x16 texture, given as a `namespace:path` string. |
| `text(String, int x, int y, int argb)` | Draws text with a drop shadow. |
| `fill(int x1, int y1, int x2, int y2, int argb)` | Fills a rectangle. |
| `durabilityColor(ItemStack)` | The colour the running game version uses for that item's durability bar. |

Passing the texture as a string keeps the same source working where the identifier type changed name.

## 5. Layout and configuration

- Counters are appended after the main-hand and off-hand cells.
- Normal equipment mode is a single column; mini mode uses two columns.
- The panel grows and shrinks with the number of registered, visible counters.
- Aux HUD's own HUD settings (visibility, position, mini mode) apply to the whole panel, so your counter does not need its own toggle. Use `isVisible` for gameplay-driven visibility.

## 6. API version

`AuxHudApi.API_VERSION` is `2`. It is bumped when the binary contract changes. Check `AuxHudApi.apiVersion()` if you support several Aux HUD releases.

Version 2 changed three things compared with version 1: `HudCounter.id()` and `AuxHudApi.unregisterCounter` take a `String` instead of `ResourceLocation`, and `renderIcon` receives a `HudCanvas` instead of a `GuiGraphics`. Both changes exist so one source file compiles on every supported Minecraft version. Recompiling is required; there is no binary compatibility with version 1 counters.

## 7. Building against the API

The API lives in `com.wlsnb.auxhud.api` inside the Aux HUD jar. While Aux HUD is not on a Maven repository, add the built jar as a local compile-only dependency. The artifact name carries the Minecraft and loader version, so pick the one matching the target you develop against:

```groovy
dependencies {
    // Minecraft 1.21.1 / NeoForge 21.1.x
    compileOnly files("libs/aux_hud-1.21.1-neoforge-21.1.267-0.1.1-Beta.jar")
    // or, for Minecraft 26.3 / NeoForge 26.3.x
    // compileOnly files("libs/aux_hud-26.3-neoforge-26.3.0.100-0.1.1-Beta.jar")
}
```

Do not bundle Aux HUD classes into your jar and do not declare it as a required dependency if your mod should work without it.
