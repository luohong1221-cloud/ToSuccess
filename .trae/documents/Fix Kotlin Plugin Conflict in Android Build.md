## 问题分析
构建失败的原因是：Android Gradle Plugin (AGP) 9.0.0 已经自动应用了 Kotlin 插件，而我们在构建文件中显式地再次应用了 `org.jetbrains.kotlin.android` 插件，导致了命名冲突："Cannot add extension with name 'kotlin', as there is an extension already registered with that name."

## 解决方案
需要从构建文件中移除显式的 Kotlin 插件应用，让 AGP 9.0.0 自动处理 Kotlin 插件。

## 修改步骤
1. **修改根目录 `build.gradle.kts`**：移除 `alias(libs.plugins.kotlin.android) apply false` 行
2. **修改 app 模块 `build.gradle.kts`**：移除 `alias(libs.plugins.kotlin.android)` 行
3. **验证构建**：运行构建命令确认问题解决

## 预期结果
- 构建成功，不再出现 Kotlin 插件冲突错误
- 所有 Kotlin 相关功能正常工作
- 项目可以正常编译和运行