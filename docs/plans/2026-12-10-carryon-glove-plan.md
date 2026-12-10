# 《搬运手套》（CarryOn Glove）实施计划

**Goal:** 基于 NeoForge 官方 NeoGradle MDK 构建 CarryOn 附属模组 `carryon_glove`：手持手套直接右键搬运、Curios 手套栏佩戴后空手潜行右键搬运、默认禁用原版无手套搬运（可配置回退）。
**Architecture:** NeoGradle MDK（默认分离的 `runs/client` / `runs/server`）；纯 Java 判定规则 `GloveCarryRules` + MixinExtras `@ModifyExpressionValue` 改写 `PickupHandler#canCarryGeneral` 的两个判定点；`ModConfigSpec` 配置；Curios 经 `ModList` 隔离为可选依赖。
**Approach:** 方案 A（见 `2026-12-10-carryon-glove-design.md`）。

**分工：** 我负责编码、构建和单元测试；进游戏的实机测试由你执行（我无法操作游戏客户端）。

---

### Task 1: 拉取 NeoGradle MDK 并配置工程

**Files:**
- Init: `D:\Minecraft\CarryOn-Glove\`（来自 `https://github.com/NeoForgeMDKs/MDK-1.21.1-NeoGradle`）
- Modify: `D:\Minecraft\CarryOn-Glove\gradle.properties`
- Modify: `D:\Minecraft\CarryOn-Glove\build.gradle`
- Modify: MDK 中的 `META-INF\neoforge.mods.toml`（路径以拉取后的模板实际结构为准，本任务内核实并固定）

**Steps:**
1. 先克隆 MDK 到临时目录 `C:\Users\D_Ink\.gemini\antigravity\brain\41e007d2-ee09-49d0-8e78-b09dc845c6fa\scratch\mdk`，再拷贝进 `CarryOn-Glove`（目标目录已有 `docs/`，不能直接克隆）；去掉模板的 `.git` 历史。访问 GitHub 需联网权限。
2. `gradle.properties`：`mod_id=carryon_glove`、`mod_name=CarryOn Glove`、`mod_group_id=com.zonlong.carryonglove`、`mod_version=1.0.0`、`mod_license=MIT`；`neo_version` 与 parchment 对齐 1.21.1。
3. `build.gradle`：
   - 添加 CurseMaven 仓库；CarryOn 2.2.6 NeoForge 1.21.1 用 `implementation`（具体 CurseMaven file id 在本任务查定并写死）。
   - Curios：`compileOnly "curse.maven:curios-309927:6529130"`；运行时依赖受开关控制：未传 `-PnoCurios` 时 `runtimeOnly` 同一坐标。
   - 添加 JUnit 5（`testImplementation platform("org.junit:junit-bom:5.10.2")` 等）与 `test { useJUnitPlatform() }`。
   - 删除 MDK 的 ExampleMod 示例代码与资源。
   - 保持 NeoGradle 默认运行目录，不覆盖 `workingDirectory`。
4. `neoforge.mods.toml`：`carryon` 为 `required`，版本范围 `[2.2.6,)`；`curios` 为 `optional`；声明 `[[mixins]] config = "carryon_glove.mixins.json"`。

**Verification:** `.\gradlew.bat compileJava` 成功；`.\gradlew.bat tasks --group "neogradle runs"`（或 `tasks --all` 搜索 `runClient`/`runServer`）能看到两个运行任务。

---

### Task 2: 判定规则 `GloveCarryRules`（TDD）

**Files:**
- Test: `D:\Minecraft\CarryOn-Glove\src\test\java\com\zonlong\carryonglove\logic\GloveCarryRulesTest.java`
- Create: `D:\Minecraft\CarryOn-Glove\src\main\java\com\zonlong\carryonglove\logic\GloveCarryRules.java`

**Steps:**
1. 先写失败测试，覆盖真值表：
   - `mainHandEmptyCheck(originalEmpty, mainIsGlove)` = `originalEmpty || mainIsGlove`
   - `keyGate(originalKeyPressed, mainIsGlove, mainEmpty, sneaking, curiosGlove(BooleanSupplier), disableVanilla)`：
     - 主手是手套 → `true`
     - 主手空 + 潜行 + Curios 佩戴 → `true`
     - 主手空 + 不潜行 + Curios 佩戴 + 默认配置 → `false`
     - 无手套 + 按键按下 + `disableVanilla=true` → `false`
     - 无手套 + 按键按下 + `disableVanilla=false` → `true`
     - 主手非手套或不潜行时，不调用 Curios 查询（用计数 supplier 断言）
2. 运行测试，确认失败。
3. 写最小实现，类中不引用任何 Minecraft 类。
4. 运行测试，确认通过。

**Verification:** `.\gradlew.bat test --tests "com.zonlong.carryonglove.logic.GloveCarryRulesTest"` 全部通过。

---

### Task 3: 配置 `CarryOnGloveConfig`

**Files:**
- Create: `D:\Minecraft\CarryOn-Glove\src\main\java\com\zonlong\carryonglove\config\CarryOnGloveConfig.java`

**Steps:**
1. `ModConfigSpec.Builder` 定义 `disableVanillaCarry`（默认 `true`），注释写明：`true` 时只有手持或佩戴搬运手套才能搬运；`false` 时同时保留 CarryOn 原版无手套搬运。
2. 提供 `isVanillaCarryDisabled()`：`SPEC.isLoaded()` 为假时返回 `true`。

**Verification:** `.\gradlew.bat compileJava` 成功。

---

### Task 4: 主类、物品与创造栏

**Files:**
- Create: `D:\Minecraft\CarryOn-Glove\src\main\java\com\zonlong\carryonglove\CarryOnGlove.java`
- Create: `D:\Minecraft\CarryOn-Glove\src\main\java\com\zonlong\carryonglove\registry\ModItems.java`
- Create: `D:\Minecraft\CarryOn-Glove\src\main\java\com\zonlong\carryonglove\item\CarryingGloveItem.java`

**Steps:**
1. `ModItems`：`DeferredRegister.Items` 注册 `carryon_glove`，`stacksTo(1)`。
2. `CarryingGloveItem#appendHoverText`：手持提示 + （Curios 已加载时）佩戴提示，使用翻译键。
3. `CarryOnGlove`：`@Mod("carryon_glove")`，注册物品、`modContainer.registerConfig(ModConfig.Type.COMMON, CarryOnGloveConfig.SPEC)`，监听 `BuildCreativeModeTabContentsEvent` 加入 `TOOLS_AND_UTILITIES`。

**Verification:** `.\gradlew.bat compileJava` 成功。

---

### Task 5: Curios 兼容与数据包

**Files:**
- Create: `D:\Minecraft\CarryOn-Glove\src\main\java\com\zonlong\carryonglove\compat\CuriosCompat.java`
- Create: `D:\Minecraft\CarryOn-Glove\src\main\resources\data\curios\tags\item\hands.json`
- Create: `D:\Minecraft\CarryOn-Glove\src\main\resources\data\carryon_glove\curios\entities\carryon_glove.json`

**Steps:**
1. `CuriosCompat.hasGloveInHandsSlot(Player)`：`CuriosApi.getCuriosInventory(player)` → `hands` 槽位 → 只查功能槽（`getStacks()`，不查 `getCosmeticStacks()`）→ 是否有手套；全程 `Optional`，缺槽位返回 `false`。
2. 对照 `D:\Minecraft\开源模组参考文件\Curios-1.21.1` 源码核实 `findCurios("hands")` 是否包含装饰槽，决定用它还是直接遍历。
3. 标签：`{"values": ["carryon_glove:carryon_glove"]}`；实体：`{"entities": ["player"], "slots": ["hands"]}`（格式对照 `artifacts-1.21.1\common\src\main\resources\data\artifacts\curios\entities\slots.json`）。

**Verification:** `.\gradlew.bat compileJava` 成功；用 PowerShell `ConvertFrom-Json` 校验两个 JSON。

---

### Task 6: CarryOn 接管 Mixin

**Files:**
- Create: `D:\Minecraft\CarryOn-Glove\src\main\java\com\zonlong\carryonglove\mixin\PickupHandlerMixin.java`
- Create: `D:\Minecraft\CarryOn-Glove\src\main\resources\carryon_glove.mixins.json`

**Steps:**
1. `carryon_glove.mixins.json`：`"required": true`、`"package": "com.zonlong.carryonglove.mixin"`、`"compatibilityLevel": "JAVA_21"`、`"mixins": ["PickupHandlerMixin"]`、`"injectors": {"defaultRequire": 1}`。
2. `PickupHandlerMixin`（`@Mixin(value = PickupHandler.class, remap = false)`），两个 `private static` 处理方法：
   - `@ModifyExpressionValue(method = "canCarryGeneral", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 0))` → `GloveCarryRules.mainHandEmptyCheck(original, 主手是手套)`。
   - `@ModifyExpressionValue(method = "canCarryGeneral", at = @At(value = "INVOKE", target = "Ltschipp/carryon/common/carry/CarryOnData;isKeyPressed()Z"))` → `GloveCarryRules.keyGate(...)`；Curios 查询以 `() -> CURIOS_LOADED && CuriosCompat.hasGloveInHandsSlot(player)` 传入。
3. 处理方法要拿到 `ServerPlayer` 参数：用 MixinExtras `@Local(argsOnly = true)` 获取。

**Verification:** `.\gradlew.bat build` 成功；`runServer` 启动日志中无 Mixin 注入失败（实机前我会先跑一次服务端启动检查）。

---

### Task 7: 资源、本地化与合成配方

**Files:**
- Create: `D:\Minecraft\CarryOn-Glove\src\main\resources\assets\carryon_glove\lang\en_us.json`
- Create: `D:\Minecraft\CarryOn-Glove\src\main\resources\assets\carryon_glove\lang\zh_cn.json`
- Create: `D:\Minecraft\CarryOn-Glove\src\main\resources\assets\carryon_glove\models\item\carryon_glove.json`
- Create: `D:\Minecraft\CarryOn-Glove\src\main\resources\assets\carryon_glove\textures\item\carryon_glove.png`
- Create: `D:\Minecraft\CarryOn-Glove\src\main\resources\data\carryon_glove\recipe\carryon_glove.json`

**Steps:**
1. 中英文名称（搬运手套 / CarryOn Glove）与 Tooltip 文本。
2. `item/generated` 模型 + 16x16 贴图。
3. **到这一步先询问你合成配方**，再写 `recipe/carryon_glove.json`（1.21.1 单数目录）。

**Verification:** `.\gradlew.bat build` 成功；检查 jar 内含 `assets/`、`data/`、`META-INF/neoforge.mods.toml`、`carryon_glove.mixins.json`。

---

### Task 8: 开发环境准备、实机测试与收尾

**Files:**
- Verify: `D:\Minecraft\CarryOn-Glove\build\libs\` 下的产物 jar
- Modify: `D:\Minecraft\CarryOn-Glove\runs\server\server.properties`（首次运行后生成）
- Modify: `D:\Minecraft\AGENTS.md`

**Steps:**
1. 首次 `runServer` 后，由**你**在 `runs/server/eula.txt` 同意 Mojang EULA；我把 `server.properties` 设为 `online-mode=false`（开发客户端是离线账号）。
2. 确认 `runs/client` 与 `runs/server` 两个目录各自独立生成。
3. 你按矩阵实机测试：
   - 无 Curios（`.\gradlew.bat runClient -PnoCurios`）：手持手套（副手空）右键搬运/放置方块与实体；不可搬运目标正常交互；空手潜行无法搬运；副手拿东西时手持手套无法搬运。
   - 有 Curios：手套可放进手套栏；佩戴后空手潜行右键搬运；不潜行正常开箱；主手拿其他物品时潜行右键不触发；手套放装饰槽不生效。
   - 配置回退：`disableVanillaCarry = false` 后无手套可按原版方式搬运。
   - 联机：`runServer` + `runClient` 连接 `localhost`，重复手持模式测试。
4. 在 `AGENTS.md` 自有项目列表加入 `CarryOn-Glove`，并注明它使用 NeoGradle（与其他项目的 ModDevGradle 不同）。

**Verification:** `.\gradlew.bat build` 与 `.\gradlew.bat test` 通过；你确认实机矩阵全部通过。
