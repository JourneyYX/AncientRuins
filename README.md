# AncientRuins 1.12.2

初始源码工程，目标环境：Minecraft 1.12.2 / Forge 14.23.5.2860 / Java 8。

## 当前状态
- Forge MOD 入口
- 世界生成事件注册
- 生成逻辑原型（地下遗迹）
- 巫师学法术书战利品表示例

注意：本仓库是源码工程。构建方式二选一：
- 推送到 GitHub 后由 `.github/workflows/build.yml`（GitHub Actions）自动编译，产物在 Actions 的 Artifacts 里下载；
- 或在本地用 Java 8 + 项目自带的 Gradle Wrapper 执行 `./gradlew build`，产物为 `build/libs/AncientRuins-1.0.jar`。

地下遗迹目前是简单原型；还没有城堡、骷髅祭坛、结构保护和完整战利品容器逻辑。

## 构建说明
- 编译用 Forge 版本为 `1.12.2-14.23.5.2768`（见 `build.gradle` 注释：2860 没有 userdev 包，不能作为编译版本）；
- 实际运行目标环境为 Forge `14.23.5.2860`，两者同为 1.12.2 维护版，API 兼容。
