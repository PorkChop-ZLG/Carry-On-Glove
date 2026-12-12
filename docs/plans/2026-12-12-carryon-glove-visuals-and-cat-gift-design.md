# 搬运手套设计补充 · 皮革手套与猫咪的早晨礼物

2026-12-12 · Minecraft 1.21.1 · NeoForge 21.1.236 · Carry On 2.2.2.11 至 2.2.6.13

本文记录讨论确定的玩家体验和建议实现。它补充[初版设计](2026-12-10-carryon-glove-design.md)，取代其中暂不处理第三人称渲染的决定。本文阶段只交付设计，以下验收项留待实现后验证。

## 玩家会看到什么

背包中一件「搬运手套」代表一副栗棕色皮手套。选中它后，切到第三人称，能看到两只手都戴着手套。抱起箱子或生物时，手套和手里的平面图标一起隐藏，保留 Carry On 原有的搬运动作。放下后，如果主手还是手套，双手重新戴上。

第一人称沿用普通物品显示，使用新图标，不绘制额外的手臂或佩戴模型。猫咪照常送出早晨的礼物时，有 **50%** 的机会再带来一副手套。

## 一张能看出「一副」的 16×16 图标

原图只有一只手的轮廓。新图先解决两只手套在快捷栏里能否分辨，再表现皮革质感。

| 参考 | 观察与取舍 |
| --- | --- |
| [天境 · 皮手套](../../../开源模组参考文件/The-Aether/src/main/resources/assets/aether/textures/item/accessories/leather_gloves.png) | 两只手套沿斜线错开，前后交界清晰。借鉴构图，让后手的指端与腕口都有露出的空间。 |
| [Artifacts · 力量手套](../../../开源模组参考文件/artifacts-1.21.1/common/src/main/resources/assets/artifacts/textures/item/power_glove.png) | 拇指侧突、腕部收束，几处明暗变化就能读出手的形状。保留轮廓，去掉金属感。 |
| [灾变 · 粘性手套](../../../开源模组参考文件/Cataclysm/src/main/resources/assets/cataclysm/textures/item/sticky_gloves.png) | 指端与掌部轮廓有明显差别。缩到一副手套的尺寸后，只保留短阶梯形指端和外伸拇指。 |

**构图**　后手偏左上，露出手背与左侧拇指。前手偏右下，掌心朝外，露出右侧拇指和深色掌垫。两只手套朝向大体一致，腕口朝下。重叠处保留一道深棕分界，两侧各有一段独立的腕口轮廓。指端用大块色面和少量阶梯表示，避免用十条细线挤满画面。

**材质**　栗棕皮面、厚实翻边、浅麻线短缝口、深咖掌垫。左上受光，指节和翻边上沿略亮，腕口内侧与前后交叠处最深。建议从以下色板起稿，按原尺寸预览微调。

| 轮廓 | 掌垫与暗面 | 皮面 | 向光面 | 翻边 | 麻线 |
| --- | --- | --- | --- | --- | --- |
| `#321D18` | `#553025` | `#88452B` | `#AE6339` | `#CE8950` | `#EAC48B` |

**代码绘制**　建议用独立的 Java 21 小工具，以 16 行像素索引和固定色板直接写出透明 RGBA PNG。工具和像素源保留在项目的 `tools/` 下，生成结果提交到 [carryon_glove.png](../../src/main/resources/assets/carryon_glove/textures/item/carryon_glove.png)。运行游戏和常规构建都不调用绘图工具。素材原创，不取样复制参考贴图。以 1× 检查可辨识度，另导出最近邻放大预览检查断线、透明边和色块。

## 第三人称手套

### 灾变的做法与本项目的取舍

对照本机灾变 1.21.1 源码，粘性手套有三条独立的显示路径。

| 路径 | 灾变的实现 | 搬运手套的选择 |
| --- | --- | --- |
| 普通物品 | [sticky_gloves.json](../../../开源模组参考文件/Cataclysm/src/main/resources/assets/cataclysm/models/item/sticky_gloves.json) 采用 `item/generated`。 | 背包、第一人称、物品展示框、掉落物都使用成对图标。 |
| 第三人称佩戴 | [ClientSetup.java 第 269 行](../../../开源模组参考文件/Cataclysm/src/main/java/com/github/L_Ender/cataclysm/client/event/ClientSetup.java#L269) 注册 Curios 渲染器。[Sticky_Gloves_Renderer.java 第 80–96 行](../../../开源模组参考文件/Cataclysm/src/main/java/com/github/L_Ender/cataclysm/client/render/item/CuriosRenderer/Sticky_Gloves_Renderer.java#L80) 按槽位奇偶和惯用手选一侧，再跟随身体动作。 | 主手选中一件即显示左右两只。使用 NeoForge 玩家渲染层，Curios 保持可选。 |
| 第一人称佩戴 | [ClientEvent.java 第 453 行](../../../开源模组参考文件/Cataclysm/src/main/java/com/github/L_Ender/cataclysm/client/event/ClientEvent.java#L453) 单独处理 `RenderArmEvent`。 | 省去这条路径，避免干预 Carry On 和其他模组的第一人称显示。 |

灾变另外有[守卫者护手的独立物品渲染器](../../../开源模组参考文件/Cataclysm/src/main/java/com/github/L_Ender/cataclysm/client/render/CMItemstackRenderer.java#L248)。这种方式适合单个立体手持物。搬运手套需要一件物品同时跟随两条手臂，采用上面的佩戴思路更直接。

### 显示规则

| 场景 | 第三人称手套层 | 普通物品显示 |
| --- | --- | --- |
| 主手选中手套，未搬运 | 双手各显示一只 | 隐藏第三人称主手的手套图标，第一人称照常 |
| 主手手套，副手有其他物品 | 仍显示双手手套 | 保留副手物品，副手非空仍不能搬起 |
| 正在搬运方块或实体 | 隐藏 | 主手手套图标继续隐藏，搬运物和姿势交给 Carry On |
| 放下后主手仍是手套 | 自动恢复 | 与正常主手选中时一致 |
| 仅在 Curios 佩戴，或手套仅在背包 | 隐藏 | 不改变已有显示和搬运权限 |
| 仅副手拿手套 | 隐藏 | 副手仍显示普通物品，不授予主手搬运能力 |
| 切走主手手套、玩家隐身或进入旁观模式 | 隐藏 | 其余物品遵从游戏原有显示规则 |

### 最小实现建议

1. 在现有[客户端入口](../../src/main/java/com/zonlong/carryonglove/client/CarryOnGloveClient.java)接入 `EntityRenderersEvent.AddLayers`，为标准臂和纤细臂玩家各挂一层。只读取**当前被渲染的玩家**的主手物品和 `CarryOnDataManager.getCarryData(player).isCarrying()`。远端玩家和本地玩家使用同一规则，不缓存全局佩戴标志，不新增网络包。
2. 借鉴灾变的[左右手模型](../../../开源模组参考文件/Cataclysm/src/main/java/com/github/L_Ender/cataclysm/client/model/item/CuriosModel/Sticky_Gloves_Model.java#L18)及[粗细臂注册](../../../开源模组参考文件/Cataclysm/src/main/java/com/github/L_Ender/cataclysm/client/model/CMModelLayers.java#L89)。仅绘制手掌和短腕口，直接沿用父模型两条手臂的位置和旋转。按 4 像素和 3 像素臂宽适配，外层稍宽于皮肤袖子，腕口略厚。两只手镜像，掌垫朝内，缝线绕腕。使用独立的低分辨率模型展开贴图，与物品图标共用色板。模型在注册或资源重载时创建，逐帧复用。
3. 为避免手上还悬着一张图标，建议注册一个仅用于本物品的客户端模型条件。仅当渲染上下文是玩家且当前物品栈就是该玩家主手栈时，选择专用模型。通过 [NeoForge 的分视角模型](https://docs.neoforged.net/docs/1.21.1/resources/client/models/modelloaders/)让 `thirdperson_lefthand` 和 `thirdperson_righthand` 使用空几何，其他视角复用普通图标。主手图标的隐藏不依赖搬运状态，以免抱起物体时图标重新出现。避免把所有第三人称手套统一隐藏，否则盔甲架和副手也会受影响。
4. **不新增 Mixin**。保留现有服务端搬运判定，不改物品栈、不替换玩家模型、不接管手臂动作。没有 Curios 时无须加载其客户端类。若其他模组替换玩家模型导致无法挂层，优先保留正常游戏交互，记录该组合的显示限制。

## 猫咪的早晨礼物

使用原版 `minecraft:gameplay/cat_morning_gift`。猫咪是否陪睡、何时送礼、礼物出现位置都沿用原版。该表每次生成原有礼物后，独立判定一次，**50% 额外生成 1 件** `carryon_glove:carryon_glove`，即一副。其余 50% 只保留原结果。

1.21.1 的 [Cat.java 第 548–580 行](../../build/neoForm/neoFormJoined1.21.1-20240808.144430/steps/transformSource/transformed/net/minecraft/world/entity/animal/Cat.java#L548) 在满足睡眠和清晨条件后先进行 70% 送礼判定。对一次符合这些前提的判定，获得手套的概率为 **70% × 50% = 35%**。50% 只针对已触发的礼物表，不能按每次睡觉保证计算。该源码链接指向本地生成文件，清理构建目录后需重新生成。

使用 NeoForge 内置的[全局战利品修改器](https://docs.neoforged.net/docs/1.21.1/resources/server/loottables/glm/)，只增加三份数据资源。

| 相对于 `src/main/resources/` 的路径 | 职责 |
| --- | --- |
| `data/neoforge/loot_modifiers/global_loot_modifiers.json` | 设置 `replace=false`，追加本模组修改器标识。 |
| `data/carryon_glove/loot_modifiers/cat_morning_gift.json` | 使用 `neoforge:add_table`，用 `neoforge:loot_table_id` 精确限定原表，配合 `minecraft:random_chance` 判定一次 0.5。 |
| `data/carryon_glove/loot_table/gameplay/cat_glove_bonus.json` | 独立子表，类型为 `minecraft:gift`，固定生成一副手套。子表不再判概率，也不引用原表。 |

不覆盖原版表，不改其他礼物权重，不监听玩家起床，不增加配置项。整合包可通过数据包调整概率。原有黏土球、皮革、线的合成配方和单件堆叠上限保持不变。

## 实现后的验收

- **图标**　在浅色背包和深色快捷栏以原尺寸查看，能区分两只手、两个腕口和前后关系。重复运行绘制工具得到相同像素，背景透明，尺寸严格为 16×16。
- **动作**　检查标准臂、纤细臂、左右惯用手、开启皮肤外套层、穿戴胸甲、挥手、潜行和行走。手套跟手，无明显闪烁、悬空和重复图标。第一人称不添加自定义手臂。
- **状态**　本机和另一名玩家分别观察选中、搬起箱子、放下、搬起生物、放下、切换物品的全过程。核对副手物品、盔甲架、展示框和掉落物。Curios 单独佩戴能按原规则搬运，外观不变。
- **礼物**　用临时测试数据包分别将条件调到 0 和 1，验证原表结果保留、额外手套为零或一副、其他表不受影响。恢复 0.5 后重复抽取原表检查比例，并在游戏里验证驯服猫咪陪睡送礼。直接抽表只能验证 50% 这一层。
- **回归**　覆盖四个本地 Carry On 版本 2.2.2.11、2.2.4.4、2.2.5.8、2.2.6.13，验证有无 Curios 时的客户端显示和独立服务端启动。沿用现有搬运规则测试，检查 `disableVanillaCarry`、配方和配置界面。专用服务端不加载模型、贴图或渲染事件类。
