# 《搬运手套》（CarryOn Glove）设计文档

**Date:** 2026-12-10
**Status:** Approved（已按 2026-12-10 审阅意见修订）
**Approach:** 方案 A — Mixin 精准接管 `PickupHandler.canCarryGeneral` 中的两个判定点

## Problem Statement

原版 Carry On 需要额外按键（NeoForge 上默认未绑定，回退为潜行）才能触发搬运，在多模组整合包中容易与其他模组的按键或潜行交互冲突。本模组作为 Carry On（NeoForge 1.21.1）的附属模组，新增「搬运手套」物品，让玩家通过物品自主选择何时搬运；安装 Curios 时还可佩戴在手套栏。

## Design

### Architecture
- **项目目录**：`D:\Minecraft\CarryOn-Glove`
- **Mod ID / 物品 ID**：`carryon_glove` / `carryon_glove:carryon_glove`
- **包名**：`com.zonlong.carryonglove`（沿用 Boss-Respawner 的 `com.zonlong.*` 命名）
- **构建模板**：NeoForge 官方 **NeoGradle** MDK（`NeoForgeMDKs/MDK-1.21.1-NeoGradle`，Java 21）。
  - NeoGradle 的运行目录默认按运行配置区分为 `runs/client` 与 `runs/server`，即客户端、服务端独立环境。
  - 注意：工作区其他自有项目使用 ModDevGradle（客户端和服务端共用 `run/`），本项目有意不同，两者的 `build.gradle` 写法不通用。
- **依赖关系**：
  - 硬依赖：`neoforge` 1.21.1、`carryon`（开发基线 2.2.6，`neoforge.mods.toml` 版本范围 `[2.2.6,)`）
  - 可选软依赖：`curios`（开发环境沿用 Boss-Respawner 已用坐标 `curse.maven:curios-309927:6529130`）
- **配置体系**：NeoForge `ModConfigSpec`，`ModConfig.Type.COMMON`，生成 `config/carryon_glove-common.toml`。
  - 为什么不直接调用 CarryOn 自己的注解式配置 API（`ConfigLoader.registerConfig`）：CarryOn 只在自身构造函数里调用一次 `ConfigLoaderImpl.initialize(container)`，把配置注册到 **CarryOn 自己的 ModContainer**，配置加载事件也只挂在 `carryon` 的 mod 总线上（来源：`开源模组参考文件\CarryOn\NeoForge\src\main\java\tschipp\carryon\CarryOnNeoForge.java#L57-L61`、`...\config\neoforge\ConfigLoaderImpl.java#L39-L53`）。附属模组注册进去，要么不生成文件，要么挂到 CarryOn 名下，取决于加载顺序。
  - `ModConfigSpec` 正是 CarryOn 在 NeoForge 上的底层实现，生成的 toml 格式一致，满足「使用 CarryOn 所用的配置 API」的意图。

### Components
1. **主入口与注册（`CarryOnGlove` / `ModItems`）**
   - 注册 `carryon_glove:carryon_glove`（`CarryingGloveItem`，堆叠上限 1，无耐久，带 Tooltip；检测到 Curios 时追加佩戴提示）。
   - 加入原版 `TOOLS_AND_UTILITIES` 创造模式标签页。
2. **配置（`CarryOnGloveConfig`）**
   - `disableVanillaCarry`（默认 `true`）：禁用 CarryOn 原版无手套搬运；设为 `false` 时完全保留原版无手套搬运。
   - 读取时若配置未加载，兜底返回 `true`。
3. **判定规则（`GloveCarryRules`，纯 Java）**
   - 不依赖任何 Minecraft / CarryOn / Curios 类，只接收布尔值，可直接单元测试。
4. **CarryOn 接管 Mixin（`PickupHandlerMixin`）**
   - 用 MixinExtras（NeoForge 21.1 自带）的 `@ModifyExpressionValue` 只改 `canCarryGeneral` 里的两个判定点，其余检查（是否正在搬运、同 tick 防抖、旁观/冒险模式）完全交给 CarryOn 原样执行，CarryOn 以后新增检查也会自动生效。
   - `canCarryGeneral` 是静态方法，注入方法必须声明为 `static`。
   - Mixin 配置设 `"required": true` 与 `"injectors": {"defaultRequire": 1}`：CarryOn 改动导致注入失败时启动即报错，而不是悄悄失效。
5. **Curios 软依赖兼容（`CuriosCompat`）**
   - 只有 `ModList.get().isLoaded("curios")` 为真时才会调用（结果缓存为静态常量）；主类、物品类、Mixin 中都不出现 Curios 类型。
   - 用 `CuriosApi.getCuriosInventory(player)` + `findCurios("hands")` 检查 `hands` 槽位是否有搬运手套，**只认功能槽，不认装饰槽**（实现时核实 `findCurios` 的返回范围，必要时改为直接遍历 `getStacksHandler("hands")` 的 `getStacks()`）。
   - 数据包：
     - `data/curios/tags/item/hands.json`：把手套加入 `#curios:hands`。
     - `data/carryon_glove/curios/entities/carryon_glove.json`：为玩家启用 `hands` 槽位。
     - 不需要自己定义槽位：Curios 本体已自带 `hands` 槽位定义（`data/curios/curios/slots/hands.json`，校验器 `curios:tag`），手套也不需要实现 `ICurioItem`。
6. **资源**
   - `en_us.json` / `zh_cn.json`、`item/generated` 物品模型、16x16 贴图。
   - 合成配方：**暂未确定**，执行到资源任务时再询问。

### Data Flow
1. 玩家右键方块/实体 → 服务端 `PlayerInteractEvent.RightClickBlock` / `EntityInteract` → CarryOn（`EventPriority.HIGH`）调用 `PickupHandler.tryPickUpBlock` / `tryPickupEntity` → 先查距离，再进入 `canCarryGeneral`。
2. `canCarryGeneral` 原始逻辑与本模组改动点（来源：`...\CarryOn\Common\src\main\java\tschipp\carryon\common\carry\PickupHandler.java#L65-L87`）：
   ```
   if (!主手.isEmpty() || !副手.isEmpty()) return false;   ← 改动点 1：主手 isEmpty() 结果 → 原值 || 主手是手套
                                                            （副手判定不改：副手必须为空）
   if (carry.isCarrying()) return false;                    ← 原样保留
   if (!carry.isKeyPressed()) return false;                 ← 改动点 2：isKeyPressed() 结果 → GloveCarryRules.keyGate(...)
   if (同 tick) return false;                               ← 原样保留
   if (旁观 / 冒险) return false;                            ← 原样保留
   return true;
   ```
3. `GloveCarryRules.keyGate` 判定（运行到这里时，副手必定为空，主手为空或为手套）：
   - 主手是手套 → `true`（直接右键，无需潜行或按键）
   - 主手为空 且 潜行 且 Curios `hands` 槽佩戴手套 → `true`（Curios 状态只在前两个条件成立时才查询）
   - 其他情况 → `!disableVanillaCarry && 原 keyPressed`
4. 可搬运目标：CarryOn 继续执行黑白名单、脚本、`BreakEvent`/`EntityPickupEvent` 权限检查，收起目标、施加减速并取消事件；不可搬运目标：返回 `false`，原版交互照常。
5. 放置：CarryOn `PlacementHandler` 不检查手是否为空，手持或佩戴手套都能正常放下。

### Error Handling
- 未装 Curios：`CuriosCompat` 只在 `isLoaded` 为真的分支中调用，返回值为 `boolean`，不会触发 `NoClassDefFoundError`。
- Curios 槽位缺失（整合包删掉 `hands`）：全链路 `Optional`，返回 `false`。
- 主副手双触发：保留 CarryOn 原生的同 tick 防抖与 `isCarrying()` 检查。
- CarryOn 升级导致注入点变化：`defaultRequire: 1` 让启动时直接报错。

## Decisions Made
- **只改两个判定点而不在方法开头整体接管**：不重复实现 CarryOn 的检查，后续兼容性更好；代价是依赖调用顺序，由 `defaultRequire` 兜底。
- **Mod ID / 物品 ID 为 `carryon_glove`**：标明是 CarryOn 附属。
- **项目目录为 `CarryOn-Glove`**：与 Mod ID 保持一致。
- **Curios 为可选软依赖**。
- **使用 NeoGradle MDK**：默认分离的 `runs/client` / `runs/server`。
- **使用 `ModConfigSpec` 而非 CarryOn 注解配置 API**：原因见上。

## Non-Goals
- 不注册按键绑定、不新增网络包；不移除 CarryOn 自己的按键设置项（NeoForge 上默认未绑定，回退为潜行）。
- **第三人称渲染不处理**：CarryOn 在 NeoForge 上只隐藏第一人称的手（`RenderHandEvent`），搬运时其他玩家会看到手套与搬运物叠在一起，本版接受此表现。
- 不制作 Curios 佩戴的 3D 渲染模型。
- 不修改 CarryOn 的黑白名单、减速、脚本与放置规则。

## Next Steps
按 `2026-12-10-carryon-glove-plan.md` 执行。
