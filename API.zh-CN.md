# Aux HUD API / 辅助 HUD API

Aux HUD 提供一套客户端 API，允许其他模组把自己关心的数值显示在主手/计数器面板中。一个计数器由一个 16×16 图标和一段短文本组成，排列在主手与副手单元格下方。

Aux HUD 不会自行集成任何其他模组，只负责绘制通过这里注册的计数器。任何模组注册计数器的方式都一样，第 2 节的示例已经覆盖了完整的约定，照着写即可。

这套 API 在所有支持的游戏版本上源码兼容。标识符使用纯字符串、绘制统一走 `HudCanvas`，都是出于这个原因：游戏自身的类型在不同版本间被改过名（`ResourceLocation` 改名为 `Identifier`，`GuiGraphics` 改名为 `GuiGraphicsExtractor`），而按本 API 编写的计数器在所有版本上都能原样编译。

## 1. 声明可选依赖

在 `neoforge.mods.toml` 中：

```toml
[[dependencies.yourmodid]]
modId="auxhud"
type="optional"
versionRange="[0,)"
ordering="NONE"
side="CLIENT"
```

`type="optional"` 表示未安装 Aux HUD 时你的模组仍可正常加载。

## 2. 注册计数器

请把 API 调用放在“只有 Aux HUD 存在时才会被加载”的类里。推荐做法是在一个类中用 `ModList.get().isLoaded("auxhud")` 判断，再调用另一个类中的注册方法——这样第二个类只会在判断通过后才加载。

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

这样单元格就会出现在右下角面板中，并跟随面板移动。

## 3. `HudCounter` 约定

`com.wlsnb.auxhud.api.HudCounter` 的成员：

| 方法 | 作用 |
| --- | --- |
| `String id()` | 唯一标识，形如 `namespace:path`，例如 `"examplemod:xp_level"`。用相同 id 再次注册会替换旧计数器。 |
| `int order()` | 绘制顺序，数值越小越靠前。默认 `1000`；更小的值预留给 Aux HUD 自带的单元格。可选。 |
| `boolean isVisible(Player)` | 按玩家状态决定是否显示；隐藏的计数器不会占用单元格。默认始终显示。可选。 |
| `String text(Player)` | 图标右侧文本；返回空字符串表示不绘制文本。 |
| `void renderIcon(HudCanvas, Player, int x, int y)` | 在 `x, y` 处绘制 16×16 图标；不要自行平移或缩放坐标系。 |

`id()` 返回字符串而不是游戏自身的标识类型，这是有意为之。该类型在 1.21.1 上叫 `ResourceLocation`，在新版本上叫 `Identifier`，用字符串才能让同一份源码在两者上都编译通过。需要强类型标识时，请在你自己的代码里解析。

所有方法都在客户端渲染线程上每帧调用一次。注册是线程安全的，可在客户端初始化阶段或之后任意时刻调用（`AuxHudApi.registerCounter` 会在下一帧生效）。用 `AuxHudApi.unregisterCounter(id)` 可移除计数器。

计数器内部抛出异常时，只会在该帧跳过这个单元格，不会影响整个 HUD。

## 4. 自定义图标

图标是物品时用 `SimpleHudCounter` 即可。如果需要纹理或自定义绘制，直接实现 `HudCounter`：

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

`HudCanvas` 是 HUD 内部使用的绘制抽象层。计数器常用的方法：

| 方法 | 作用 |
| --- | --- |
| `item(ItemStack, int x, int y)` | 绘制物品，含堆叠数量与耐久装饰。 |
| `itemWithoutCount(ItemStack, int x, int y)` | 绘制物品，但不画右下角数量。 |
| `icon(String texture, int x, int y)` | 绘制 16×16 纹理，参数为 `namespace:path` 字符串。 |
| `text(String, int x, int y, int argb)` | 绘制带阴影的文本。 |
| `fill(int x1, int y1, int x2, int y2, int argb)` | 填充矩形。 |
| `durabilityColor(ItemStack)` | 当前游戏版本对应该物品耐久条的颜色。 |

纹理以字符串传入，是为了在标识类型改名后同一份源码依然可用。

## 5. 布局与配置

- 计数器排在主手、副手单元格之后。
- 普通装备模式为单列，迷你模式为两列。
- 面板高度会随已注册且可见的计数器数量变化。
- Aux HUD 自己的 HUD 设置（显示开关、位置、迷你模式）作用于整个面板，因此你的计数器不需要单独的开关；需要随游戏状态变化时使用 `isVisible`。

## 6. API 版本

`AuxHudApi.API_VERSION` 当前为 `2`，二进制约定变化时递增。如果同时支持多个 Aux HUD 版本，可用 `AuxHudApi.apiVersion()` 判断。

与版本 1 相比，版本 2 有三处变化：`HudCounter.id()` 与 `AuxHudApi.unregisterCounter` 改为接收 `String` 而非 `ResourceLocation`；`renderIcon` 接收 `HudCanvas` 而非 `GuiGraphics`。两处变化都是为了让同一份源码在所有支持的游戏版本上编译通过。需要重新编译，版本 1 的计数器不存在二进制兼容。

## 7. 编译依赖

API 位于 Aux HUD jar 的 `com.wlsnb.auxhud.api` 包。在 Aux HUD 尚未发布到 Maven 仓库之前，可把构建产物作为本地 compileOnly 依赖。产物文件名带有 Minecraft 与加载器版本，请选择与你开发目标一致的那份：

```groovy
dependencies {
    // Minecraft 1.21.1 / NeoForge 21.1.x
    compileOnly files("libs/aux_hud-1.21.1-neoforge-21.1.267-0.1.1-Beta.jar")
    // 或针对 Minecraft 26.3 / NeoForge 26.3.x
    // compileOnly files("libs/aux_hud-26.3-neoforge-26.3.0.100-0.1.1-Beta.jar")
}
```

不要把 Aux HUD 的类打包进自己的 jar，也不要在需要独立运行时声明为必需依赖。
