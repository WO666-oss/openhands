# SJZ Search

`SJZ Search` 是一个 Minecraft **1.20.1 Forge** 模组，把 **RarityCore 稀有度**、**多格物品占用** 和 **三角洲行动式容器搜刮** 组合在一起。

- Mod ID: `sjzsearch`
- 版本: `1.0.0`
- 环境: 客户端 + 服务端（服务端为准）
- 前置: Minecraft 1.20.1、Forge 47.x、Java 17
- 软前置: RarityCore（可选；安装后读取真实稀有度，未安装时使用原版稀有度回退）

## 功能

### 1. RarityCore 稀有度适配
- 启动后等待 RarityCore 的自动稀有度扫描完成，再按真实稀有度计算物品大小与搜刮时间。
- 通过反射软桥接，不安装 RarityCore 也能正常启动。
- 支持 `/sjzsearch info` 查看 RarityCore 是否加载、扫描是否完成、稀有度条目数量。

### 2. 多格物品占用（Petite Inventory / 生化危机式）
- 物品在**玩家主背包**和**所有容器**（箱子、木桶、潜影盒、模组容器）中按合理尺寸占用多格。
- 武器、护甲、工具、载具、食物等有不同基础尺寸；稀有度越高，非堆叠物品可能更大。
- **快捷栏始终只占 1 格**，不改变原版快捷栏手感。
- 被多格物品覆盖的格子使用不可见占位符（`structure_void` + 自定义 NBT）锁定，无法放入/取出，也不会掉落给玩家。

### 3. 三角洲式容器搜刮
- 打开容器后，从**最左上角**的物品开始逐个扫描。
- 未扫描完成的格子显示放大镜旋转动画和环形进度，稀有度越高扫描越久。
- 扫描完成后才显示物品图标、名称与提示，并且才能拿取。
- 服务端权威校验：即使客户端被修改，未揭示的物品也无法被点击/Shift 点击/数字键交换/丢弃。
- 搜索进度会随容器内容变化自动刷新。

### 4. 互相适配
- 多格占用会先为物品预留格子，搜刮系统只扫描“物品原点”，被覆盖的格子不会重复扫描。
- 容器中多格物品的占位格由服务端同步为占位符，客户端据此隐藏被覆盖格。
- 玩家背包、容器、快捷栏使用同一套网格检测逻辑，支持原版与大多数模组容器。

## 安装

1. 安装 Minecraft 1.20.1 + Forge 47.x。
2. 将 `JAR_DOWN/sjzsearch-1.0.0.jar` 放入客户端和服务端的 `mods/` 文件夹。
3. 可选：同时安装 RarityCore（客户端和服务端都装），以获得真实稀有度。
4. 启动游戏/服务器。

> 本模组包含服务端逻辑与客户端渲染，**客户端和服务端都需要安装**。

## 使用

- 打开箱子、木桶、潜影盒等容器，等待左上角开始的扫描完成。
- 扫描中的物品会显示放大镜与进度环；扫描完成后才能看到并拿取。
- 玩家主背包中的物品会按多格显示；快捷栏保持一格。
- 命令：
  - `/sjzsearch info`：查看稀有度桥接状态、扫描状态、物品数量与扫描时间。
  - `/sjzsearch reload`：重新加载稀有度与网格缓存（需要 OP）。
  - `/sjzsearch export`：导出所有物品的稀有度/尺寸到 `config/sjzsearch/footprints.json`（需要 OP）。

## 配置

首次启动生成 `config/sjzsearch-common.toml`（Forge common config）：

- `footprints.enabled`：启用多格占用。
- `footprints.maxWidth` / `maxHeight`：单物品最大宽/高（默认 4×3）。
- `footprints.rarityScaling`：稀有度越高，非堆叠物品越大。
- `footprints.rebalanceIntervalTicks`：占位符重算间隔（默认 10 tick）。
- `search.enabled`：启用三角洲式搜刮。
- `search.staggerMs`：相邻物品开始扫描的间隔（默认 120ms）。
- `search.baseMs`：基础扫描时间（默认 350ms）。
- `search.perRarityMs`：每级稀有度增加的扫描时间（默认 220ms）。
- `debugLogging`：调试日志。

## 构建

```bash
./gradlew build
```

产物：`build/libs/sjzsearch-1.0.0.jar`。仓库中的 `JAR_DOWN/sjzsearch-1.0.0.jar` 是编译好的成品。

## 说明与限制

- RarityCore 未安装时，使用原版 `Rarity`（COMMON/UNCOMMON/RARE/EPIC）映射为 1–4 级。
- 服务端负责占位符与拿取校验；客户端负责隐藏/放大镜/放大渲染。
- 如果服务器安装了 RarityCore 而客户端没有，客户端会用原版稀有度回退，个别物品的显示尺寸可能与服务端预留尺寸略有差异；建议两端都安装 RarityCore。
- 占位符是不可见的 `structure_void`，正常游玩不会进入玩家背包；破坏容器时掉落的占位符会被模组自动清理。

## License

MIT
