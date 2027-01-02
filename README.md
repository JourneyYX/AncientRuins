# AncientRuins 1.12.2

初始源码工程，目标环境：Minecraft 1.12.2 / Forge 14.23.5.2860 / Java 8。

## 当前状态（v1.6）
- Forge MOD 入口
- 世界生成事件注册
- 地下巨型遗迹（主厅 + 分支走廊/小石室）：低频生成、整体埋在地下
- 调试命令 `/ancientruins place`：在玩家附近直接生成一座主厅
- 骷髅骑士 Boss（第一阶段，灰模 + 普攻测试）：
  - 黑甲巨剑模型 + 128×128 贴图（`client/model/ModelSkeletonKnight.java`、`client/render/RenderSkeletonKnight.java`）
  - 100 血 / 8 点攻击 / 6 点护甲 / 0.6 击退抗性（`entity/EntitySkeletonKnight.java`）
  - 调试命令 `/ancientruins boss`：在面前约 4 格处生成一只
  - 暂无技能、特效、狂暴阶段与掉落
- 巫师学法术书战利品表示例（未启用）

说明：v1.4 之前的“7×7 小石砖房间”生成已在 v1.5 移除，现在只生成主厅遗迹。

注意：本仓库是源码工程。构建方式二选一：
- 推送到 GitHub 后由 `.github/workflows/build.yml`（GitHub Actions）自动编译，产物在 Actions 的 Artifacts 里下载；
- 或在本地用 Java 8 + 项目自带的 Gradle Wrapper 执行 `./gradlew build`，产物为 `build/libs/AncientRuins-1.6.jar`。

还没有城堡、骷髅祭坛、结构保护和完整战利品容器逻辑。

## 构建说明
- 编译用 Forge 版本为 `1.12.2-14.23.5.2768`（见 `build.gradle` 注释：2860 没有 userdev 包，不能作为编译版本）；
- 实际运行目标环境为 Forge `14.23.5.2860`，两者同为 1.12.2 维护版，API 兼容。
