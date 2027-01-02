# AncientRuins 1.12.2

初始源码工程，目标环境：Minecraft 1.12.2 / Forge 14.23.5.2860 / Java 8。

## 当前状态（v1.9）
- Forge MOD 入口
- 世界生成事件注册
- 地下巨型遗迹（主厅 + 分支走廊/小石室）：低频生成、整体埋在地下
- 调试命令 `/ancientruins place`：在玩家附近直接生成一座主厅
- 恐惧魔王 Boss（紫袍骷髅 Dreadlord / Naeus，照参考图手工复刻的方块模型 + 技能）：
  - 外观（对照参考图重做）：紫色连帽长袍、兜帽里的白骨骷髅脸（黑眼窝 + 红发光眼）、胸口外露肋骨、紫袍宽袖 + 金袖口、白骨手掌、腰间金腰带方扣、及小腿的袍摆、黑裤腿 + 骨白竖条、背后一对黑色蝙蝠翼（灰翼骨）、暗青色细剑；高约 2.75 格
  - 多段骨架 27 个部件（`client/model/ModelDreadlord.java`）：
    躯干 → 腰带/袍摆/左右蝙蝠翼各 3 根翼骨条；兜帽 → 顶褶；上臂 → 前臂 → 骨手 → 剑；大腿 → 小腿 → 靴子
  - 贴图：`assets/ancientruins/textures/entity/dreadlord.png`（128×128）+ 发光层 `dreadlord_glow.png`（红眼）
  - 发光层渲染（`client/render/layer/LayerDreadlordGlow.java`）：关光照、满亮度、加法混合，红眼在黑暗中也发亮
  - 模型代码与贴图 UV 由同一份脚本生成（`build_v2.py` / `render_dreadlord.py`，在构建产物目录里），不会错位
  - 动作：行走为髋-膝-踝、肩-肘-腕三节联动；冲锋蓄力压低身体并张开双翼、突刺为弓步前刺且双翼后掠；重劈为举剑过顶→落剑；六根翼骨扇形联动持续扇动
  - 数值：100 血 / 6 点护甲 / 0.6 击退抗性，含 8 点普攻、12 点冲锋、16 点重劈；碰撞箱 0.9×2.9
  - 技能状态机（`entity/EntityDreadlord.java`）：预警 → 动作 → 后摇，状态与动作计时同步给客户端驱动模型动作
  - 冲锋：1 秒蓄力（地面滚动预警虚线），沿直线高速突进并击飞，撞墙或命中后停下，冷却约 5.5 秒
  - 重劈：0.8 秒举剑过顶（正面扇形预警），前方约 65° / 4.2 格范围重击并击退，冷却约 3.5 秒
  - 战斗 AI（`entity/ai/EntityAIDreadlordCombat.java`）：按距离在普攻 / 重劈 / 冲锋间选择
  - 命中反馈：击退、暴击粒子、重击音效；玩家命中带击飞
  - 屏幕上方 Boss 血条（紫色）+ 技能预警提示（`client/gui/BossHealthOverlay.java`）
  - 调试命令 `/ancientruins boss`：在面前约 4 格处生成一只
  - 尚无低血狂暴阶段、死亡特效与固定掉落
- 巫师学法术书战利品表示例（未启用）

说明：v1.4 之前的“7×7 小石砖房间”生成已在 v1.5 移除，现在只生成主厅遗迹。

注意：本仓库是源码工程。构建方式二选一：
- 推送到 GitHub 后由 `.github/workflows/build.yml`（GitHub Actions）自动编译，产物在 Actions 的 Artifacts 里下载；
- 或在本地用 Java 8 + 项目自带的 Gradle Wrapper 执行 `./gradlew build`，产物为 `build/libs/AncientRuins-1.9.jar`。

还没有城堡、骷髅祭坛、结构保护和完整战利品容器逻辑。

## 构建说明
- 编译用 Forge 版本为 `1.12.2-14.23.5.2768`（见 `build.gradle` 注释：2860 没有 userdev 包，不能作为编译版本）；
- 实际运行目标环境为 Forge `14.23.5.2860`，两者同为 1.12.2 维护版，API 兼容。
