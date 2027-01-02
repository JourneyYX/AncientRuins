package com.ancientruins.structure;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 巨型地下遗迹 —— 主厅（Grand Hall），v1.4 缩水版 + 侧翼分支。
 *
 * <p>主厅尺寸：东西 41 格（x = -20 ~ 20），南北 31 格（z = -15 ~ 15），最高点 21 格。</p>
 *
 * <p>造型沿用 v1.3：外墙 2 格厚带壁柱与铁栏杆壁龛；中殿（|x| ≤ 8）是逐级抬高的筒形穹顶；
 * 侧廊平顶；两排各 4 根 2×2 巨柱（x = ±6 ±7；z = -12/-4/4/12）；尽头是祭坛高台和两处岩浆火盆；
 * 入口开在 +Z 面；地面两条下凹水渠；火把与发光石照明；散落碎石。</p>
 *
 * <p>分支（{@link #generateFull}）：从左右两面外墙开 2~3 条分支走廊，尽头接 11×11 的小石室。
 * 分支数量、走向、长度由 origin 派生的随机数决定，同一个 origin 每次生成结果一致。</p>
 *
 * <p>坐标约定：origin 是地板中心（地板方块所在那一层）。所有写入都相对 origin 计算。</p>
 */
public final class MegaHall {

    /** 东西半宽（总宽 41） */
    public static final int HALF_X = 20;

    /** 南北半深（总深 31） */
    public static final int HALF_Z = 15;

    /** 侧廊 / 外墙顶高度 */
    public static final int WALL_TOP = 13;

    /** 中殿穹顶最高点 */
    public static final int VAULT_TOP = 21;

    /** 中殿半宽（|x| ≤ 8 的部分是穹顶） */
    private static final int NAVE_HALF = 8;

    /** 柱子的 z 坐标（每根柱子占 z0 和 z0+1 两格） */
    private static final int[] PILLAR_ROWS = {-12, -4, 4, 12};

    /** 柱子中心到中轴的距离（占 x = ±6 与 ±7） */
    private static final int PILLAR_NEAR = 6;
    private static final int PILLAR_FAR = 7;

    /** 水渠所在的 x（两边对称） */
    private static final int CHANNEL_X = 11;

    /** 水渠在 z 方向的半长 */
    private static final int CHANNEL_HALF_Z = 10;

    /** 分支走廊最短 / 最长长度 */
    private static final int BRANCH_LEN_MIN = 6;
    private static final int BRANCH_LEN_MAX = 12;

    /** 分支尽头小石室：半宽（5 → 11×11）与内部净高 */
    private static final int BRANCH_ROOM_R = 5;
    private static final int BRANCH_ROOM_H = 5;

    /** 分支最远能伸到主厅外墙外多少格（走廊 + 石室整间） */
    public static final int BRANCH_REACH_X = 1 + BRANCH_LEN_MAX + 1 + 2 * BRANCH_ROOM_R;

    /** 整个结构在 x 方向的最大半径（世界生成判断区块是否加载用） */
    public static final int MAX_REACH_X = HALF_X + BRANCH_REACH_X;

    private MegaHall() {
    }

    /**
     * 以 origin 为地板中心，生成主厅 + 分支（命令和世界生成都用这个）。
     *
     * @param world  服务端世界
     * @param origin 地板中心方块坐标（地板就落在这个 y 上）
     */
    public static void generate(World world, BlockPos origin) {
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
        buildBranches(world, origin, rnd);
    }

    // ------------------------------------------------------------------
    // 工具
    // ------------------------------------------------------------------

    private static void loadChunks(World world, BlockPos origin) {
        int minCX = (origin.getX() - MAX_REACH_X) >> 4;
        int maxCX = (origin.getX() + MAX_REACH_X) >> 4;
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
    // 主厅部件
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

                if (ax == CHANNEL_X && az <= CHANNEL_HALF_Z) {
                    setAir(world, origin, x, 0, z);
                    set(world, origin, x, -1, z, Blocks.WATER.getDefaultState());
                    set(world, origin, x, -2, z, sbCracked());
                    continue;
                }

                IBlockState state;
                if (ax >= HALF_X - 1 || az >= HALF_Z - 1) {
                    state = (rnd.nextInt(100) < 35) ? sbCracked() : sb();
                } else if (ax <= 3) {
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

                int top = (ax <= NAVE_HALF) ? VAULT_TOP + 2 : WALL_TOP + 3;

                for (int y = 1; y <= top; y++) {
                    set(world, origin, x, y, z, stone(rnd));
                }

                boolean innerXFace = isXWall && ax == HALF_X - 1;
                boolean innerZFace = isZWall && az == HALF_Z - 1;

                if (innerXFace && (z % 8 == 0)) {
                    for (int y = 1; y <= WALL_TOP; y++) {
                        set(world, origin, x, y, z, sbChiseled());
                    }
                } else if (innerXFace && (z % 8 == 4 || z % 8 == -4)) {
                    for (int dz = 0; dz <= 1; dz++) {
                        for (int y = 5; y <= 9; y++) {
                            set(world, origin, x, y, z + dz, Blocks.IRON_BARS.getDefaultState());
                        }
                    }
                    set(world, origin, x, 10, z, sbChiseled());
                    set(world, origin, x, 10, z + 1, sbChiseled());
                }

                if (innerZFace && (x % 8 == 0) && ax <= HALF_X - 4) {
                    for (int y = 1; y <= WALL_TOP; y++) {
                        set(world, origin, x, y, z, sbChiseled());
                    }
                }
            }
        }
    }

    /** 天花板：侧廊平顶 + 中殿穹顶（含肋条） */
    private static void buildCeilings(World world, BlockPos origin, Random rnd) {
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
                if (beam) {
                    set(world, origin, x, WALL_TOP - 1, z, sbChiseled());
                }
            }
        }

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
                for (int px = PILLAR_NEAR; px <= PILLAR_FAR; px++) {
                    int x = side * px;
                    int top = ceilY(x);
                    for (int pz = 0; pz <= 1; pz++) {
                        int z = z0 + pz;
                        for (int y = 1; y <= top; y++) {
                            IBlockState state;
                            if (y == 1 || y >= top - 1 || (y & 3) == 0) {
                                state = sbChiseled();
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
        for (int x = -NAVE_HALF; x <= NAVE_HALF; x++) {
            for (int z = -HALF_Z + 2; z <= -9; z++) {
                int ax = Math.abs(x);
                // 柱脚位置不覆盖，让柱子从平台里穿出来
                if (ax >= PILLAR_NEAR && ax <= PILLAR_FAR && (z == -12 || z == -11)) {
                    continue;
                }
                if (z <= -10) {
                    set(world, origin, x, 1, z, ((x + z) & 1) == 0 ? sbChiseled() : sb());
                    set(world, origin, x, 2, z, ((x + z) & 1) == 0 ? sb() : sbChiseled());
                } else {
                    set(world, origin, x, 1, z, stone(rnd));
                }
            }
        }

        for (int x = -1; x <= 1; x++) {
            for (int z = -12; z <= -10; z++) {
                boolean center = (x == 0 && z == -11);
                set(world, origin, x, 3, z, center ? sbMossy() : sbChiseled());
            }
        }

        for (int side = -1; side <= 1; side += 2) {
            set(world, origin, side * 4, 3, -11, sbChiseled());
            set(world, origin, side * 4, 4, -11, Blocks.LAVA.getDefaultState());
        }
    }

    /** +Z 面的大门：11 宽 12 高，带门框和门外石砖路 */
    private static void buildEntrance(World world, BlockPos origin) {
        for (int z = HALF_Z - 1; z <= HALF_Z; z++) {
            for (int x = -5; x <= 5; x++) {
                for (int y = 1; y <= 12; y++) {
                    setAir(world, origin, x, y, z);
                }
            }
            for (int y = 1; y <= 13; y++) {
                set(world, origin, -6, y, z, sbChiseled());
                set(world, origin, 6, y, z, sbChiseled());
            }
            for (int x = -6; x <= 6; x++) {
                set(world, origin, x, 13, z, sbChiseled());
                set(world, origin, x, 14, z, sbChiseled());
            }
        }

        for (int z = HALF_Z + 1; z <= HALF_Z + 5; z++) {
            for (int x = -6; x <= 6; x++) {
                set(world, origin, x, 0, z, (Math.abs(x) == 6) ? sbChiseled() : sb());
                setAir(world, origin, x, 1, z);
                setAir(world, origin, x, 2, z);
            }
        }
    }

    /** 照明：火把、发光石 */
    private static void buildLights(World world, BlockPos origin) {
        for (int z0 : PILLAR_ROWS) {
            for (int side = -1; side <= 1; side += 2) {
                set(world, origin, side * 5, 1, z0, Blocks.TORCH.getDefaultState());
                set(world, origin, side * 9, 1, z0 + 1, Blocks.TORCH.getDefaultState());
            }
        }

        for (int side = -1; side <= 1; side += 2) {
            for (int z = -8; z <= 8; z += 8) {
                set(world, origin, side * 17, 1, z, Blocks.TORCH.getDefaultState());
            }
        }

        for (int z : new int[]{-8, 0, 8}) {
            for (int side = -1; side <= 1; side += 2) {
                set(world, origin, side * 13, WALL_TOP, z, Blocks.GLOWSTONE.getDefaultState());
            }
        }

        for (int z : new int[]{-8, 0, 8}) {
            set(world, origin, 0, ceilY(0), z, Blocks.GLOWSTONE.getDefaultState());
        }
    }

    /** 散落碎石，增加破败感 */
    private static void buildRubble(World world, BlockPos origin, Random rnd) {
        int placed = 0;
        int guard = 0;
        while (placed < 12 && guard++ < 160) {
            int x = -16 + rnd.nextInt(33);
            int z = -12 + rnd.nextInt(25);
            int ax = Math.abs(x);

            if (ax >= 5 && ax <= 8) {
                continue;
            }
            if (ax == CHANNEL_X || z <= -8 || (ax <= 6 && z >= 8) || ax <= 3) {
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

    // ------------------------------------------------------------------
    // 分支：侧翼走廊 + 小石室
    // ------------------------------------------------------------------

    /** 从左右外墙开 2~3 条分支走廊，尽头接 11×11 小石室；门洞在 z = -8 / 0 / 8 */
    private static void buildBranches(World world, BlockPos origin, Random rnd) {
        List<int[]> candidates = new ArrayList<int[]>();
        for (int side = -1; side <= 1; side += 2) {
            for (int z : new int[]{-8, 0, 8}) {
                candidates.add(new int[]{side, z});
            }
        }
        Collections.shuffle(candidates, rnd);

        int count = 2 + rnd.nextInt(2); // 2 或 3 条
        for (int i = 0; i < count && i < candidates.size(); i++) {
            int side = candidates.get(i)[0];
            int zCenter = candidates.get(i)[1];
            buildBranch(world, origin, side, zCenter, rnd);
        }
    }

    private static void buildBranch(World world, BlockPos origin, int side, int zc, Random rnd) {
        int len = BRANCH_LEN_MIN + rnd.nextInt(BRANCH_LEN_MAX - BRANCH_LEN_MIN + 1);
        int wallInner = HALF_X - 1;
        int wallOuter = HALF_X;

        // 1) 外墙上开门洞：宽 3（zc-1 ~ zc+1）、高 4（y = 1 ~ 4）
        for (int x = side * wallInner; x != side * (wallOuter + 1); x += side) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int y = 1; y <= 4; y++) {
                    setAir(world, origin, x, y, zc + dz);
                }
                set(world, origin, x, 5, zc + dz, sbChiseled());
            }
            for (int y = 1; y <= 5; y++) {
                set(world, origin, x, y, zc - 2, sbChiseled());
                set(world, origin, x, y, zc + 2, sbChiseled());
            }
        }

        // 2) 走廊：从墙外 1 格开始向 side 方向延伸 len 格，3 宽 4 高
        for (int d = 1; d <= len; d++) {
            int x = side * (wallOuter + d);
            for (int dz = -2; dz <= 2; dz++) {
                set(world, origin, x, 0, zc + dz, stone(rnd));
            }
            for (int dz = -1; dz <= 1; dz++) {
                for (int y = 1; y <= 4; y++) {
                    setAir(world, origin, x, y, zc + dz);
                }
                set(world, origin, x, 5, zc + dz, sbChiseled());
            }
            for (int y = 1; y <= 5; y++) {
                set(world, origin, x, y, zc - 2, (y == 5) ? sbChiseled() : stone(rnd));
                set(world, origin, x, y, zc + 2, (y == 5) ? sbChiseled() : stone(rnd));
            }
            if (d % 4 == 2) {
                set(world, origin, x, 1, zc + 1, Blocks.TORCH.getDefaultState());
            }
        }

        // 3) 尽头小石室：11×11，内部净高 5
        int roomX = side * (wallOuter + len + 1 + BRANCH_ROOM_R);
        int R = BRANCH_ROOM_R;
        for (int dx = -R; dx <= R; dx++) {
            for (int dz = -R; dz <= R; dz++) {
                boolean wall = (Math.abs(dx) == R || Math.abs(dz) == R);
                set(world, origin, roomX + dx, 0, zc + dz, stone(rnd));
                for (int y = 1; y <= BRANCH_ROOM_H + 1; y++) {
                    if (wall || y == BRANCH_ROOM_H + 1) {
                        set(world, origin, roomX + dx, y, zc + dz, stone(rnd));
                    } else {
                        setAir(world, origin, roomX + dx, y, zc + dz);
                    }
                }
            }
        }

        // 四角雕纹石砖柱
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                for (int y = 1; y <= BRANCH_ROOM_H + 1; y++) {
                    set(world, origin, roomX + sx * R, y, zc + sz * R, sbChiseled());
                }
            }
        }

        // 石室朝走廊那面墙开门洞：宽 3、高 4
        int doorX = roomX - side * R;
        for (int dz = -1; dz <= 1; dz++) {
            for (int y = 1; y <= 4; y++) {
                setAir(world, origin, doorX, y, zc + dz);
            }
        }

        // 四角内侧火把
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                set(world, origin, roomX + sx * (R - 2), 1, zc + sz * (R - 2), Blocks.TORCH.getDefaultState());
            }
        }

        // 室内零星碎石（避开中间通道）
        for (int i = 0; i < 3; i++) {
            int rx = -R + 2 + rnd.nextInt(2 * R - 3);
            int rz = -R + 2 + rnd.nextInt(2 * R - 3);
            if (Math.abs(rx) < 1 && Math.abs(rz) < 1) {
                continue;
            }
            set(world, origin, roomX + rx, 1, zc + rz,
                rnd.nextBoolean() ? Blocks.COBBLESTONE.getDefaultState() : sbCracked());
        }
    }
}
