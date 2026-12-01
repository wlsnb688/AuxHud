# Aux HUD / 辅助 HUD

Aux HUD 是一个 **Minecraft 1.21.1 / NeoForge** 客户端模组，提供辅助游戏 HUD。

## 功能

- **背包总览**：在快捷栏上方显示 27 格主背包，默认关闭，支持普通/迷你尺寸和横向/纵向。
- **效果读数**：取代原版右上角效果图标，并显示剩余时间和等级；效果固定在原版位置。
- **防具面板**：位于屏幕底角的可移动面板，显示四个装备槽、耐久百分比和空槽图标。
- **主手/计数器面板**：位于屏幕底角的可移动面板，显示主手、副手槽以及通过公开 API 注册的计数器。
- **公开计数器 API**：其他模组用几行代码就能把自己的图标 + 文本计数注册到面板，见 [API.zh-CN.md](API.zh-CN.md)。
- 加载遮罩或世界加载界面出现时，HUD 会隐藏。

## 与 Inventory HUD+ 的关系

Aux HUD 是 [Inventory HUD+](https://modrinth.com/mod/inventoryhudplus) 的**非官方替代方案**，与该项目及其作者没有任何隶属关系，未获其背书或赞助。

本项目最初通过研究 Inventory HUD+ 来了解其 HUD 的布局方式与行为特征；此后源码已基本重写，保留下来的只是功能集合的构想与面板排布方式，而非其代码。Aux HUD 不包含 Inventory HUD+ 的任何类、资源或其他文件。

Inventory HUD+ **版权归 DmitryLovin 所有（Copyright © DmitryLovin），保留所有权利**。其许可允许使用该模组、将其放入整合包，以及在视频或直播中展示；除此之外的一切用途都需作者单独授权。Aux HUD 不对该作品主张任何权利，它也不是该作品的延续、移植或分支。若你需要原版模组，请从 [CurseForge](https://www.curseforge.com/minecraft/mc-mods/inventory-hud-forge) 或 Modrinth 获取官方发行版。

### Aux HUD 的不同之处

| | Inventory HUD+ | Aux HUD |
| --- | --- | --- |
| 背包 HUD | 有，网格可配置 | 有，默认关闭 |
| 效果读数 | 时长文本**或**时长条，可配置 | 时长文本，剩余 10 秒内变为警示色，固定在原版位置 |
| 防具面板 | 耐久 + 空槽数 + 箭矢数量 | 仅耐久百分比，不含弹药与空槽统计 |
| 手部槽位 | 无独立面板 | 独立面板显示主手与副手槽位 |
| 扩展能力 | 无 | 公开计数器 API，其他模组可注册 |
| 配置方式 | 选项繁多的配置界面 | 精简设置界面，位置靠拖拽调整 |
| 列布局 | 各 HUD 独立开关 | 防具与手部面板共用一个样式开关 |

Aux HUD 有意做得更窄：选项更少，改为提供 API 而不是自己覆盖每一种情况。若你需要完整功能集，请使用 Inventory HUD+。

## 环境要求

| 项目 | 版本 |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.267 或更新的 21.1.x |
| Java | 21 |

Aux HUD 和 Inventory HUD+ 一样，是运行在客户端的辅助信息模组。专用服务端不需要安装它，装了也没有作用。模组元数据声明了 `displayTest="IGNORE_ALL_VERSION"`，且依赖都限定在客户端侧，因此服务端没装它时，多人服务器列表里不会出现红叉。

Aux HUD 与 **Inventory HUD+** 互斥，因为两者的 HUD 区域冲突，请移除其中一方后再启动。

## 操作

| 操作 | 默认按键 |
| --- | --- |
| 打开 HUD 设置 | `O` |

所有按键都可以在 **选项 -> 控制 -> Aux HUD** 中重新绑定。

设置界面可分别开关各面板，并进入背包、防具和主手/计数器面板的拖拽编辑界面；效果固定不可移动。

设置保存在 `config/auxhud-hud.json`，删除该文件即可重置。

## 供模组开发者使用的 API

Aux HUD 提供一套客户端 API，其他模组可以把自定义数值显示到主手/计数器面板。一个计数器由一个 16×16 图标和一段文本组成：

```java
AuxHudApi.registerCounter(SimpleHudCounter
        .builder(ResourceLocation.fromNamespaceAndPath("examplemod", "xp_level"))
        .order(200)
        .icon(player -> new ItemStack(Items.EXPERIENCE_BOTTLE))
        .value(player -> player.experienceLevel)
        .build());
```

- 单元格按 `order()` 排序。
- `visibleWhen(player -> ...)` 可以隐藏单元格，面板会随之收缩。
- 请在客户端初始化阶段注册。计数器抛异常时只会跳过该单元格，不会影响整个 HUD。

完整指南、可选依赖写法和自定义图标示例见 [API.zh-CN.md](API.zh-CN.md)。

## 常见问题

- **加载界面看不到 HUD：** 这是正常的，进入世界后会恢复。
- **HUD 位置不对：** 按 `O` 重置位置，或删除 `config/auxhud-hud.json`。
- **更新后提示缺少类或 Mixin：** 执行 `gradle clean build` 并完全重启游戏。

## 从源码编译

- JDK 21
- Gradle 9.9.1 在 `PATH` 中；仓库不包含 wrapper
- 首次构建需要联网

```
gradle build
```

产物位于 `build/libs/aux_hud-1.21.1-neoforge-21.1.267-0.1.0-Alpha.jar`。怀疑旧输出时使用 `gradle clean build`。开发时使用 `gradle runClient`，运行目录位于 `run/` 下。不提供 `runServer`：本模组没有服务端组件，专用服务端运行不会从它加载任何内容。

## 许可证

Aux HUD 使用 **AGPL-3.0-only** 授权，完整许可证见 [LICENSE](LICENSE)。

该许可仅覆盖 Aux HUD 自身的代码库。上文「与 Inventory HUD+ 的关系」中提及的 Inventory HUD+ 是启发了本模组功能构思的独立项目，**版权归 DmitryLovin 所有并保留所有权利**，不随本模组分发、不适用上述 AGPL 授权，也不由本模组对其进行再许可。任何与 Inventory HUD+ 相关的版权或署名声明均归属于其作者，而非 Aux HUD。
