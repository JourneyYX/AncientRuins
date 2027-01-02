package com.ancientruins.structure;

import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 巨型地下遗迹 —— 主厅（Grand Hall）。
 *
 * <p>尺寸：东西 61 格（x = -30 ~ 30），南北 43 格（z = -21 ~ 21），最高点 30 格。
 * 由以下几部分组成，全部用代码生成，不依赖任何 .nbt 模板：</p>
 * <ul>
 *   <li>外墙 2 格厚，内壁有壁柱和带铁栏杆的壁龛（假窗）</li>
 *   <li>中殿（|x| ≤ 11）顶部是逐级抬高的筒形穹顶，最高 30 格</li>
 *   <li>两侧侧廊顶部是 4 格厚的平顶，和穹顶在 19 格高处衔接</li>
 *   <li>两排各 5 根 2×2 巨柱（x = ±9 ±10；z = -16/-8/0/8/16），直通穹顶</li>
 *   <li>尽头（z < 0）是一座 2 级祭坛高台，带祭坛和两处岩浆火盆</li>
 *   <li>入口开在 +Z 面，宽 11 格、高 12 格，带石框和门外石阶</li>
 *   <li>地面两条下凹水渠（x = ±15），两侧有火把，顶上有发光石</li>
 * </ul>
 *
 * <p>坐标约定：origin 是地板中心（地板方块所在那一层）。所有写入都相对 origin 计算。</p>
 *
 * <p>注意：跨区块写入前会先把涉及的区块加载好；这里只保证「执行时能加载」，
 * 不负责延迟排队（那是世界生成时要做的事，命令放置不需要）。</p>
 */
public final class MegaHall {

    /** 东西半宽（总宽 61） */
    public static final int HALF_X = 30;

    /** 南北半深（总深 43） */
    public static final int HALF_Z = 21;

    /** 侧廊 / 外墙顶高度 */
    public static final int WALL_TOP = 19;

    /** 中殿穹顶最高点 */
    public static final int VAULT_TOP = 30;

    /** 中殿半宽（|x| ≤ 11 的部分是穹顶） */
    private static final int NAVE_HALF = 11;

    /** 柱子的 z 坐标（每根柱子占 z0 和 z0+1 两格） */
    private static final int[] PILLAR_ROWS = {-16, -8, 0, 8, 16};

    /** 水渠所在的 x（两边对称） */
    private static final int CHANNEL_X = 15;

    private MegaHall() {
    }

    /**
     * 以 origin 为地板中心，生成整座主厅。
     *
     * @param world  服务端世界
     * @param origin 地板中心方块坐标（地板就落在这个 y 上）
     */
    public static void generate(World world, BlockPos origin) {
        // 先把会用到的区块全部加载好，避免写入到未加载区块里丢方块
        loadChunks(world, origin);

        Random rnd = new Random(0x5EEDL ^ origin.getX() * 31L ^ origin.getZ() * 17L);

        clearInterior(world, origin);
        buildFloor(world, origin, rnd);
        buildWalls(world, origin, rnd);
        buildCeilings(world, origin, rnd);
        buildPillars(world, origin);
        buildDais(world, origin, rnd);
        buildEntrance(world, origin);
        buildLights(world, origin);
        buildRubble(world, origin, rnd);
    }

    // ------------------------------------------------------------------
    // 工具
    // ------------------------------------------------------------------

    private static void loadChunks(World world, BlockPos origin) {
        int minCX = (origin.getX() - HALF_X) >> 4;
        int maxCX = (origin.getX() + HALF_X) >> 4;
        int minCZ = (origin.getZ() - HALF_Z) >> 4;
        int maxCZ = (origin.getZ() + HALF_Z) >> 4;

        for (int cx = minCX; cx <= maxCX; cx++) {
            for (int cz = minCZ; cz <= maxCZ; cz++) {
                world.getChunk(cx, cz);
            }
        }
    }

    private static void set(World world, BlockPos origin, int x, int y, int z, IBlockState state) {
        world.setBlockState(origin.add(x, y, z), state, 3);
    }

    private static void setAir(World world, BlockPos origin, int x, int y, int z) {
        set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
    }

    // 方块状态（每次调用都拿新的，不使用静态字段，避免类加载时机问题）

    private static IBlockState sb() {
        return Blocks.STONEBRICK.getDefaultState();
    }

    private static IBlockState sbMossy() {
        return Blocks.STONEBRICK.getStateFromMeta(1);
    }

    private static IBlockState sbCracked() {
        return Blocks.STONEBRICK.getStateFromMeta(2);
    }

    private static IBlockState sbChiseled() {
        return Blocks.STONEBRICK.getStateFromMeta(3);
    }

    /** 石砖里掺一点裂纹和苔藓，避免一色到底 */
    private static IBlockState stone(Random rnd) {
        int n = rnd.nextInt(100);
        if (n < 9) {
            return sbCracked();
        }
        if (n < 17) {
            return sbMossy();
        }
        return sb();
    }

    /** 中殿穹顶在横坐标 x 处的顶面高度 */
    private static int ceilY(int x) {
        double t = Math.min(1.0D, Math.abs(x) / (double) NAVE_HALF);
        return WALL_TOP + (int) Math.round((VAULT_TOP - WALL_TOP) * Math.sqrt(1.0D - t * t));
    }

    // ------------------------------------------------------------------
    // 各部件
    // ------------------------------------------------------------------

    /** 把内部掏空 */
    private static void clearInterior(World world, BlockPos origin) {
        for (int x = -HALF_X + 2; x <= HALF_X - 2; x++) {
            for (int z = -HALF_Z + 2; z <= HALF_Z - 2; z++) {
                for (int y = 1; y <= VAULT_TOP + 2; y++) {
                    setAir(world, origin, x, y, z);
                }
            }
        }
    }

    /** 地板：中轴嵌石、两侧石砖、边缘裂纹，另挖两条水渠 */
    private static void buildFloor(World world, BlockPos origin, Random rnd) {
        for (int x = -HALF_X; x <= HALF_X; x++) {
            for (int z = -HALF_Z; z <= HALF_Z; z++) {
                int ax = Math.abs(x);
                int az = Math.abs(z);

                // 水渠：x = ±15，z = -12 ~ 12，下凹 1 格
                if (ax == CHANNEL_X && az <= 12) {
                    setAir(world, origin, x, 0, z);
                    set(world, origin, x, -1, z, Blocks.WATER.getDefaultState());
                    set(world, origin, x, -2, z, sbCracked());
                    continue;
                }

                IBlockState state;
                if (ax >= HALF_X - 1 || az >= HALF_Z - 1) {
                    state = (rnd.nextInt(100) < 35) ? sbCracked() : sb();
                } else if (ax <= 4) {
                    // 中轴带：隔一行一块雕纹石砖
                    state = ((z & 3) == 0) ? sbChiseled() : sb();
                } else {
                    state = stone(rnd);
                }

                set(world, origin, x, 0, z, state);

                // 地板下面垫两层，避免悬在半空（挖到洞穴时）
                set(world, origin, x, -1, z, Blocks.STONE.getDefaultState());
                set(world, origin, x, -2, z, sb());
            }
        }
    }

    /** 外墙：2 格厚，内壁带壁柱和铁栏杆壁龛 */
    private static void buildWalls(World world, BlockPos origin, Random rnd) {
        for (int x = -HALF_X; x <= HALF_X; x++) {
            for (int z = -HALF_Z; z <= HALF_Z; z++) {
                int ax = Math.abs(x);
                int az = Math.abs(z);
                boolean isXWall = ax >= HALF_X - 1;
                boolean isZWall = az >= HALF_Z - 1;
                if (!isXWall && !isZWall) {
                    continue;
                }

                // 中殿部分墙体要顶到穹顶，侧廊部分到平顶（22）即可
                int top = (ax <= NAVE_HALF) ? VAULT_TOP + 2 : WALL_TOP + 3;

                for (int y = 1; y <= top; y++) {
                    set(world, origin, x, y, z, stone(rnd));
                }

                // 内壁装饰：只在靠内那一层做
                boolean innerXFace = isXWall && ax == HALF_X - 1;
                boolean innerZFace = isZWall && az == HALF_Z - 1;

                if (innerXFace && (z % 8 == 0)) {
                    // 壁柱
                    for (int y = 1; y <= WALL_TOP; y++) {
                        set(world, origin, x, y, z, sbChiseled());
                    }
                } else if (innerXFace && (z % 8 == 4 || z % 8 == -4)) {
                    // 铁栏杆壁龛（两格宽、六格高），顶部加一排雕纹石砖当拱
                    for (int dz = 0; dz <= 1; dz++) {
                        for (int y = 7; y <= 12; y++) {
                            set(world, origin, x, y, z + dz, Blocks.IRON_BARS.getDefaultState());
                        }
                    }
                    set(world, origin, x, 13, z, sbChiseled());
                    set(world, origin, x, 13, z + 1, sbChiseled());
                }

                if (innerZFace && (x % 8 == 0) && ax <= 26) {
                    for (int y = 1; y <= WALL_TOP; y++) {
                        set(world, origin, x, y, z, sbChiseled());
                    }
                }
            }
        }
    }

    /** 天花板：侧廊平顶 + 中殿穹顶（含肋条） */
    private static void buildCeilings(World world, BlockPos origin, Random rnd) {
        // 侧廊平顶：|x| 从 11 到 28，y = 19 ~ 22
        for (int x = -HALF_X + 2; x <= HALF_X - 2; x++) {
            int ax = Math.abs(x);
            if (ax < NAVE_HALF) {
                continue;
            }
            for (int z = -HALF_Z + 2; z <= HALF_Z - 2; z++) {
                boolean beam = (z % 8 == 0 || z % 8 == 1);
                for (int y = WALL_TOP; y <= WALL_TOP + 3; y++) {
                    set(world, origin, x, y, z, (beam && y == WALL_TOP) ? sbChiseled() : stone(rnd));
                }
                // 悬空横梁：柱列位置再往下挂一格
                if (beam) {
                    set(world, origin, x, WALL_TOP - 1, z, sbChiseled());
                }
            }
        }

        // 中殿穹顶：逐级收窄抬高
        for (int x = -NAVE_HALF; x <= NAVE_HALF; x++) {
            int top = ceilY(x);
            for (int z = -HALF_Z + 2; z <= HALF_Z - 2; z++) {
                boolean rib = (z % 8 == 0 || z % 8 == 1);
                IBlockState surface = rib ? sbChiseled() : stone(rnd);
                set(world, origin, x, top, z, surface);
                for (int y = top + 1; y <= VAULT_TOP + 2; y++) {
                    set(world, origin, x, y, z, stone(rnd));
                }
            }
        }
    }

    /** 两排巨柱：2×2 截面，从地板直通穹顶 */
    private static void buildPillars(World world, BlockPos origin) {
        for (int z0 : PILLAR_ROWS) {
            for (int side = -1; side <= 1; side += 2) {
                for (int px = 9; px <= 10; px++) {
                    int x = side * px;
                    int top = ceilY(x);
                    for (int pz = 0; pz <= 1; pz++) {
                        int z = z0 + pz;
                        for (int y = 1; y <= top; y++) {
                            IBlockState state;
                            if (y == 1) {
                                state = sbChiseled();          // 柱础
                            } else if (y >= top - 1) {
                                state = sbChiseled();          // 柱头，接穹顶
                            } else if ((y & 3) == 0) {
                                state = sbChiseled();          // 柱身腰线
                            } else {
                                state = sb();
                            }
                            set(world, origin, x, y, z, state);
                        }
                    }
                }
            }
        }
    }

    /** 尽头（z < 0）的祭坛高台 */
    private static void buildDais(World world, BlockPos origin, Random rnd) {
        // 平台：z = -19 ~ -14 两级；z = -13 一级台阶
        for (int x = -12; x <= 12; x++) {
            for (int z = -HALF_Z + 2; z <= -13; z++) {
                if (z <= -14) {
                    set(world, origin, x, 1, z, ((x + z) & 1) == 0 ? sbChiseled() : sb());
                    set(world, origin, x, 2, z, ((x + z) & 1) == 0 ? sb() : sbChiseled());
                } else {
                    set(world, origin, x, 1, z, stone(rnd));
                }
            }
        }

        // 祭坛：3×3 的雕纹石砖底座 + 正中苔石
        for (int x = -1; x <= 1; x++) {
            for (int z = -17; z <= -15; z++) {
                boolean center = (x == 0 && z == -16);
                set(world, origin, x, 3, z, center ? sbMossy() : sbChiseled());
            }
        }

        // 两处岩浆火盆
        for (int side = -1; side <= 1; side += 2) {
            set(world, origin, side * 4, 3, -16, sbChiseled());
            set(world, origin, side * 4, 4, -16, Blocks.LAVA.getDefaultState());
        }
    }

    /** +Z 面的大门：11 宽 12 高，带门框和门外石阶 */
    private static void buildEntrance(World world, BlockPos origin) {
        // 打通门洞（墙厚 2 层）
        for (int z = HALF_Z - 1; z <= HALF_Z; z++) {
            for (int x = -5; x <= 5; x++) {
                for (int y = 1; y <= 12; y++) {
                    setAir(world, origin, x, y, z);
                }
            }
            // 门框：两侧立柱
            for (int y = 1; y <= 13; y++) {
                set(world, origin, -6, y, z, sbChiseled());
                set(world, origin, 6, y, z, sbChiseled());
            }
            // 门楣
            for (int x = -6; x <= 6; x++) {
                set(world, origin, x, 13, z, sbChiseled());
                set(world, origin, x, 14, z, sbChiseled());
            }
        }

        // 门外一段石砖路 + 两侧台阶状收边
        for (int z = HALF_Z + 1; z <= HALF_Z + 7; z++) {
            for (int x = -6; x <= 6; x++) {
                set(world, origin, x, 0, z, (Math.abs(x) == 6) ? sbChiseled() : sb());
                setAir(world, origin, x, 1, z);
                setAir(world, origin, x, 2, z);
            }
        }
    }

    /** 照明：火把、发光石 */
    private static void buildLights(World world, BlockPos origin) {
        // 每根巨柱旁边的落地火把
        for (int z0 : PILLAR_ROWS) {
            for (int side = -1; side <= 1; side += 2) {
                set(world, origin, side * 8, 1, z0, Blocks.TORCH.getDefaultState());
                set(world, origin, side * 12, 1, z0 + 1, Blocks.TORCH.getDefaultState());
            }
        }

        // 贴内墙的落地火把
        for (int side = -1; side <= 1; side += 2) {
            for (int z = -12; z <= 12; z += 8) {
                set(world, origin, side * 27, 1, z, Blocks.TORCH.getDefaultState());
            }
        }

        // 侧廊天花板上的发光石（嵌在顶面最低一层）
        for (int z0 : PILLAR_ROWS) {
            for (int side = -1; side <= 1; side += 2) {
                set(world, origin, side * 20, WALL_TOP, z0 + 4, Blocks.GLOWSTONE.getDefaultState());
            }
        }

        // 穹顶顶部的发光石（正中脊线上）
        for (int z0 : PILLAR_ROWS) {
            int y = ceilY(0);
            set(world, origin, 0, y, z0 + 4, Blocks.GLOWSTONE.getDefaultState());
        }
    }

    /** 散落碎石，增加破败感 */
    private static void buildRubble(World world, BlockPos origin, Random rnd) {
        int placed = 0;
        int guard = 0;
        while (placed < 18 && guard++ < 200) {
            int x = -26 + rnd.nextInt(53);
            int z = -18 + rnd.nextInt(37);
            int ax = Math.abs(x);

            // 避开柱子、水渠、高台、入口、中轴
            if (ax >= 8 && ax <= 11) {
                continue;
            }
            if (ax == CHANNEL_X || z <= -12 || (ax <= 6 && z >= 12) || ax <= 4) {
                continue;
            }

            IBlockState state = rnd.nextInt(100) < 55 ? Blocks.COBBLESTONE.getDefaultState() : sbCracked();
            set(world, origin, x, 1, z, state);
            if (rnd.nextInt(100) < 45) {
                set(world, origin, x, 2, z, state);
            }
            placed++;
        }
    }
}
