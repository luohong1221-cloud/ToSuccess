# QuadraTodo

> A focused Android to-do app built around four independent planning systems: Day, Week, Month, Year.

`QuadraTodo` 是这份开源展示版 README 采用的项目名，用来突出本项目最核心的差异化能力：不是把所有任务混在一个列表里，而是按 `日 / 周 / 月 / 年` 四个系统独立管理。

当前仓库里的应用名仍然是 `ToSuccess`，包名为 `com.example.todo`。

## Why QuadraTodo

大多数待办应用把短期执行、周目标、月计划和年度目标混在一起，结果通常是：

- 今天的小事淹没长期目标
- 年度目标缺少稳定的承载空间
- 搜索、统计、回顾容易被杂讯干扰

QuadraTodo 的设计选择很直接：

- `Day` 只管日常执行
- `Week` 只管周目标
- `Month` 只管月度推进
- `Year` 只管长期里程碑

四个系统彼此独立，切换系统时，任务列表、搜索、统计、回收站都会一起切换上下文。

## Highlights

- Four isolated task systems: `Day / Week / Month / Year`
- Local-first architecture with `Room`
- Native Android UI with `Fragment + Navigation + ViewBinding`
- Material 3 visual foundation
- Task create / edit / complete / delete / restore flow
- In-system search
- Per-system stats and trash
- Theme mode and list density settings

## Demo Features

当前版本已经具备可用的核心闭环：

- 底部导航切换四个系统
- FAB 快速新增任务
- 任务详情编辑
- 勾选完成与撤销
- 左滑删除到回收站
- 回收站恢复、永久删除、清空
- 当前系统内搜索标题和备注
- 当前系统任务数量与完成率统计

## Product Model

项目最重要的业务规则只有一条：

> A task belongs to one system only.

这条规则带来一组很清晰的行为约束：

- 搜索仅查当前系统
- 统计仅看当前系统
- 回收站仅处理当前系统
- 标签按系统隔离
- 不存在“总任务池”或“全局今日聚合”

## Screens in This Version

- `Day` task list
- `Week` task list
- `Month` task list
- `Year` task list
- Add task dialog
- Task detail
- Search
- Stats
- Trash
- Settings

## Tech Stack

- Kotlin
- Android SDK 34
- minSdk 26
- Java 17
- Android Gradle Plugin 8.13.1
- Navigation Component + Safe Args
- Room
- ViewModel + StateFlow
- Material Components
- ViewBinding

UI 目前全部使用 XML，不依赖 Jetpack Compose。

## Architecture

```text
UI
├─ MainActivity
├─ Day / Week / Month / Year Fragments
├─ Search / Stats / Trash / Settings
└─ Common UI components

State
└─ TaskViewModel

Data
├─ Repository
├─ Room DAO
├─ Entities
└─ SharedPreferences
```

核心数据实体：

- `Task`
- `Tag`
- `Stats`

核心枚举：

- `SystemType`
- `TaskStatus`
- `Priority`

## Project Structure

```text
app/src/main/java/com/example/todo
├─ data
│  ├─ dao
│  ├─ database
│  ├─ entity
│  ├─ preferences
│  └─ repository
├─ ui
│  ├─ common
│  ├─ day
│  ├─ week
│  ├─ month
│  ├─ year
│  ├─ search
│  ├─ stats
│  ├─ trash
│  └─ settings
├─ MainActivity.kt
└─ TodoApplication.kt
```

## Quick Start

### Android Studio

1. Open the project root
2. Let Gradle sync finish
3. Select a device or emulator
4. Run the `app` module

### Command Line

```bash
gradlew.bat assembleDebug
gradlew.bat installDebug
gradlew.bat test
```

## Current Status

这个仓库已经能作为一个本地优先的 Android 待办应用原型运行，但仍处在 `MVP+` 阶段。

已实现：

- 任务主流程
- 本地数据库
- 基础统计
- 基础设置

仍待补强：

- 标签管理 UI
- 提醒调度
- 置顶/排序编辑入口
- 历史统计图表
- 更完整的自动化测试
- 更完善的国际化资源

## Roadmap

- [ ] Add tag management
- [ ] Add reminder scheduling
- [ ] Add pin / sort controls
- [ ] Add richer stats history views
- [ ] Add batch actions and filters
- [ ] Add backup / export / sync options
- [ ] Add widget support

## Testing

仓库当前包含基础示例测试，且本地 `gradlew.bat test` 已通过。

后续更适合补齐的测试范围：

- DAO queries
- ViewModel state transitions
- Search behavior
- Trash flow
- Stats recording

## Open Source Notes

如果你准备把它作为正式开源项目继续推进，建议优先补以下内容：

- `LICENSE`
- `CONTRIBUTING.md`
- issue / PR templates
- 截图或录屏
- release notes

目前仓库中尚未发现正式 License 文件，因此默认不应假设它已经具备明确开源许可。

## Read More

- 详细版本说明见 [README.md](D:/AndroProject/todo/README.md)

---

QuadraTodo is a small but opinionated Android task manager: less about collecting everything, more about giving each planning horizon its own space.
