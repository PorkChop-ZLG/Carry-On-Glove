# 搬运手套 · 第一人称立体模型与 Curios 手饰

2026-12-12 · 设计已讨论确认，待实现

适用于 Minecraft 1.21.1、NeoForge 21.1.236 和项目当前的 Carry On 兼容范围。Curios 保持可选，接口按开发依赖 9.5.1 核对。本文更新[上一版设计](2026-12-12-carryon-glove-visuals-and-cat-gift-design.md)中的第一人称显示、饰品外观和提示。合成、猫咪礼物、搬运权限与配置行为不变。

## 玩家体验

选中搬运手套时，第一人称看到手里拿着一副厚实的栗棕色皮手套，第三人称看到双手戴着手套。将一副手套放进 Curios 手饰功能槽后，可以腾出主手，第三人称依然戴着手套。关闭手饰槽的眼睛图标只隐藏外观，双手空置时仍可潜行右键搬运。

| 情况 | 第一人称 | 第三人称 |
| --- | --- | --- |
| 主手选中手套 | 手持一副立体手套 | 双手戴手套，隐藏重复的手持图标 |
| 只佩戴手饰，显示开启 | 保持当前物品或原版空手 | 双手戴手套 |
| 只佩戴手饰，显示关闭 | 保持当前物品或原版空手 | 隐藏手套，保留搬运能力 |
| 主手和手饰都有手套 | 主手立体模型 | 主手优先，只画一副。手饰开关只管饰品来源 |
| 正在搬运方块或实体 | 交给 Carry On 显示搬运物 | 两种来源的手套都隐藏，保留搬运动作 |
| 放下搬运物 | 恢复当前主手显示 | 重新读取当前主手和手饰显隐状态 |
| 只有副手拿着手套 | 副手沿用普通图标 | 不触发主手佩戴效果，副手物品照常显示 |

第三人称规则对本地和远端玩家一致。隐身与旁观玩家不显示新增的佩戴层。背包、快捷栏、展示框、掉落物和盔甲架沿用原来的物品图标。

## 第一人称模型

参考灾变[守卫者护手的左右手显示参数](../../../开源模组参考文件/Cataclysm/src/main/resources/assets/cataclysm/models/item/gauntlet_of_guard.json#L106)，让玩家从斜上方看到手套的厚度和腕口。灾变为护手使用了[专用物品渲染器](../../../开源模组参考文件/Cataclysm/src/main/java/com/github/L_Ender/cataclysm/client/render/CMItemstackRenderer.java#L248)。搬运手套只要静态外形，使用原生 JSON 方块模型和现有的分视角加载器即可。

- 两只手套前后错叠，后手露出指端和一侧翻边，前手露出掌垫与拇指，两个腕口都能辨认。用分层长方体表现掌身、拇指和稍厚的腕口，用像素纹理表现指缝、浅色走线和皮革压痕。配色沿用现有 16×16 图标，另配独立的低分辨率模型贴图。
- 模型靠近惯用手一侧的屏幕下角，指端稍朝上，腕口朝玩家。左右惯用手分别校准，避免遮住准星。保留原版切换与挥动物品的动作，不额外绘制皮肤手臂。
- 复用[主手判定](../../src/main/java/com/zonlong/carryonglove/client/CarryOnGloveClient.java)和[手持模型](../../src/main/resources/assets/carryon_glove/models/item/carryon_glove_held.json)。为 `firstperson_righthand`、`firstperson_lefthand` 引用同一份立体模型，保留两个第三人称空模型及普通图标回退。
- 搬运期间继续使用 [Carry On 的第一人称处理](../../../开源模组参考文件/CarryOn/NeoForge/src/main/java/tschipp/carryon/events/ClientEvents.java#L48)。本模组不拦截手部渲染，不强制覆盖其他模组自定义的第一人称视角。

## Curios 手饰

### 默认提供一个功能槽

保留[玩家手饰分配](../../src/main/resources/data/carryon_glove/curios/entities/carryon_glove.json)和[手套物品标签](../../src/main/resources/data/curios/tags/item/hands.json)。在 `data/carryon_glove/curios/slots/hands.json` 显式声明 `size = 1`、`render_toggle = true`，使用默认的 `SET` 合并方式，不设置 `replace`，不请求额外装饰槽。

[奇异饰品的槽位声明](../../../开源模组参考文件/artifacts-1.21.1/common/src/main/resources/data/artifacts/curios/slots/hands.json)提供两个功能槽并启用装饰槽。搬运手套一件代表一副，单独安装时一个功能槽就够。按 [Curios 的槽位合并规则](../../../开源模组参考文件/Curios-1.21.1/common/src/main/java/top/theillusivec4/curios/common/slottype/SlotType.java#L257)，普通声明取较大的数量。两者共存时保留两个槽，不会额外叠加第三个。整合包主动覆盖或禁用槽位时尊重其设置。

当前项目已经为玩家分配了 `hands`，Curios 自身也[默认提供一个槽且允许切换显示](../../../开源模组参考文件/Curios-1.21.1/common/src/main/java/top/theillusivec4/curios/common/slottype/SlotType.java#L329)。开发客户端曾配置过 `id=hands;add_cosmetic=true`，不能用该环境证明默认行为。验收要使用独立的全新配置，不修改已有存档或用户配置。

### 第三人称显示与搬运权限分离

复用 [GloveLayer](../../src/main/java/com/zonlong/carryonglove/client/GloveLayer.java)，每次渲染最多画一副，沿用粗细臂和胸甲适配。先排除隐身、旁观和搬运状态。正常主手命中后直接显示。其他情况只在 Curios 已加载时通过兼容类检查被渲染玩家的 `hands` 槽。

参考 [CuriosLayer 的显示顺序](../../../开源模组参考文件/Curios-1.21.1/neoforge/src/main/java/top/theillusivec4/curios/client/render/CuriosLayer.java#L53)，按槽位读取外观。其他模组开启了装饰槽时，同一位置的装饰物优先。装饰槽为空时，功能手套仅在对应的 `getRenders()` 开关开启时显示。多槽中任一位置有可见手套即可。缺少槽位或客户端尚未同步时不画饰品层。

继续由 [CuriosCompat.hasGloveInHandsSlot](../../src/main/java/com/zonlong/carryonglove/compat/CuriosCompat.java) 判断功能槽搬运权限。显示查询单独处理，装饰槽中的手套只能改变外观，关闭功能槽显示不会失去权限。避免同时注册第二套 Curios 渲染器导致重复绘制。

## 物品提示

保留 Curios 自带的槽位标识。无论是否安装 Curios，都显示以下灰色主手说明。

> 主手佩戴手套，且副手为空时，右键搬运实体和方块。

安装 Curios 时，在主手说明下方增加两行，首行金色，次行蓝色。

> 装备在手饰时：<br>
> 空手潜行+右键搬运实体和方块。

主手文案继续由 [CarryingGloveItem](../../src/main/java/com/zonlong/carryonglove/item/CarryingGloveItem.java) 提供，移除原来手工追加的灰色饰品说明。参考[奇异饰品的可选集成](../../../开源模组参考文件/artifacts-1.21.1/neoforge/src/main/java/artifacts/neoforge/integration/curios/CuriosCompat.java#L18)，仅在安装 Curios 时为该物品注册一个 `ICurioItem` 适配器。通过 [Curios 的 getAttributesTooltip 回调](../../../开源模组参考文件/Curios-1.21.1/neoforge/src/main/java/top/theillusivec4/curios/client/ClientEventHandler.java#L98) 追加两行，保留已有属性提示，不添加虚假属性，不开启右键自动装备。

Curios 9.5.1 自带的中文标题是“佩戴手饰时：”。用本模组的翻译键精确显示“装备在手饰时：”，避免覆盖其他饰品的标题。同步维护英文翻译。未安装 Curios 时不加载其接口或显示手饰说明。

## 实现边界与验收

**不新增 Mixin、网络包、逐刻检查、全局提示监听或第一人称渲染监听。** 仅在初始化时注册物品适配器，复用已有的第三人称渲染层。若后续发现必须拦截渲染或添加复杂监听，先说明具体限制和替代方案，等用户取舍。

| 验收环境 | 检查内容 |
| --- | --- |
| 无 Curios | 客户端与专用服务端可启动。只有主手说明，左右惯用手第一人称均能看到一副立体手套。 |
| 仅 Carry On、搬运手套和 Curios，使用全新配置 | 玩家有一个可显隐的手饰功能槽，无额外装饰槽。三行说明的文字、顺序与颜色正确。 |
| 普通主手、仅佩戴、同时持握与佩戴 | 第三人称最多一副手套。切换显隐不影响搬运。搬起后隐藏，放下后按当前状态恢复。 |
| 与奇异饰品共存 | 不压缩或累加其槽位。检查装饰覆盖、不同槽位的显隐和重复佩戴。仅装饰槽的手套不授予搬运能力。 |
| 多人观察与物品场景 | 其他玩家看到的佩戴状态正确，副手物品、背包图标、展示框和掉落物保持原样。 |
