# AncientRuins 1.12.2

Minecraft 1.12.2 的 Forge 模组：在世界生成时加入地下遗迹。目标运行环境为 Forge 14.23.5.2860 + Java 8。

## 目录结构

```
src/main/java/com/ancientruins/
├── AncientRuins.java            # MOD 入口（注册世界生成器）
├── BuildInfo.java               # 构建时自动生成，存放版本号，不要手改
├── world/
│   └── RuinsWorldGenerator.java # 世界生成调度：概率、坐标、维度
└── structure/
    └── UndergroundRuins.java    # 地下遗迹的结构实现（7×5×7 石砖房间）
src/main/resources/
├── mcmod.info                   # 模组元数据（版本号用 ${version} 占位）
└── assets/ancientruins/lang/    # 语言文件：en_us.lang、zh_cn.lang
```

## 怎么改东西

| 想做什么 | 改哪里 |
|---|---|
| 改版本号 | `gradle.properties` 的 `mod_version`（代码与 mcmod.info 自动跟随） |
| 换 MC / Forge 版本 | `gradle.properties` 的 `mc_version`、`forge_version`（注意：`forge_version` 必须是有 userdev 包的版本，1.12.2 只有 2768 可用，别改成 2860） |
| 调生成频率 / 范围 | `world/RuinsWorldGenerator.java` |
| 改遗迹内容 | `structure/UndergroundRuins.java` |
| 加新结构 | 在 `structure/` 新增类，然后在 `RuinsWorldGenerator` 里加一行调用 |

## 构建

- 推送到 `main` 后由 GitHub Actions 自动编译（`.github/workflows/build.yml`），产物在 Actions 的 Artifacts；
- 本地：Java 8 + `./gradlew build`，产物为 `build/libs/AncientRuins-<version>.jar`。

说明：编译使用的 Forge 版本为 2768（`build.gradle` 中有注释解释为什么不能改成 2860），运行目标是 2860，两者 API 兼容。
