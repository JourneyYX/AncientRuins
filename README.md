# AncientRuins 1.12.2

初始源码工程，目标环境：Minecraft 1.12.2 / Forge 14.23.5.2860 / Java 8。

## 当前状态（v1.7）
- Forge MOD 入口
- 世界生成事件注册
- 地下巨型遗迹（主厅 + 分支走廊/小石室）：低频生成、整体埋在地下
- 调试命令 `/ancientruins place`：在玩家附近直接生成一座主厅
- 骷髅骑士 Boss（第二阶段：冲锋 + 重劈 + 命中反馈）：
  - 黑甲巨剑模型 + 128×128 贴图（`client/model/ModelSkeletonKnight.java`、`client/render/RenderSkeletonKnight.java`）
  - 100 血 / 6 点护甲 / 0.6 击退抗性，含 8 点普攻、12 点冲锋、16 点重劈
  - 技能状态机（`entity/EntitySkeletonKnight.java`）：预警 → 动作 → 后摇，状态与动作计时同步给客户端驱动模型动作
  - 冲锋：1 秒蓄力（地面滚动预警虚线），沿直线高速突进并击飞，撞墙或命中后停下，冷却约 5.5 秒
  - 重劈：0.8 秒举剑过顶（正面扇形预警），前方约 65° / 4.2 格范围重击并击退，冷却约 3.5 秒
  - 战斗 AI（`entity/ai/EntityAISkeletonKnightCombat.java`）：按距离在普攻 / 重劈 / 冲锋间选择
  - 命中反馈：击退、暴击粒子、重击音效；玩家命中带击飞
  - 屏幕上方 Boss 血条 + 技能预警提示（`client/gui/BossHealthOverlay.java`）
  - 调试命令 `/ancientruins boss`：在面前约 4 格处生成一只
  - 尚无低血狂暴阶段、死亡特效与固定掉落
- 巫师学法术书战利品表示例（未启用）

说明：v1.4 之前的“7×7 小石砖房间”生成已在 v1.5 移除，现在只生成主厅遗迹。

注意：本仓库是源码工程。构建方式二选一：
- 推送到 GitHub 后由 `.github/workflows/build.yml`（GitHub Actions）自动编译，产物在 Actions 的 Artifacts 里下载；
- 或在本地用 Java 8 + 项目自带的 Gradle Wrapper 执行 `./gradlew build`，产物为 `build/libs/AncientRuins-1.7.jar`。

还没有城堡、骷髅祭坛、结构保护和完整战利品容器逻辑。

## 构建说明
- 编译用 Forge 版本为 `1.12.2-14.23.5.2768`（见 `build.gradle` 注释：2860 没有 userdev 包，不能作为编译版本）；
- 实际运行目标环境为 Forge `14.23.5.2860`，两者同为 1.12.2 维护版，API 兼容。
