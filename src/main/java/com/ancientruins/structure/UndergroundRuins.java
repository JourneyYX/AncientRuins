package com.ancientruins.structure;

import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 地下遗迹（v1.0 原型）：在地下生成一个 7×5×7 的石砖房间。
 *
 * <p>结构与 v1.0 完全一致：外壁 STONEBRICK、内部掏空、中央一块 MOSSY_COBBLESTONE（“祭坛”）、
 * -Z 面开 3 格高门洞。重构只是把这段逻辑从世界生成器里拆出来，方块与随机序列都没有变。</p>
 */
public final class UndergroundRuins {

    /** 房间在 X/Z 方向的半宽（含墙），所以实际宽度是 2*3+1 = 7 */
    public static final int HALF_WIDTH = 3;

    /** 房间在 Y 方向的半高（含地板和天花板），所以实际高度是 2*2+1 = 5 */
    public static final int HALF_HEIGHT = 2;

    private UndergroundRuins() {
    }

    /**
     * 在 origin 处尝试生成遗迹。
     *
     * @param world  服务端世界
     * @param origin 房间中心（地面层）
     */
    public static void generate(World world, BlockPos origin) {
        if (!canPlace(world, origin)) {
            return;
        }

        buildShell(world, origin);
        buildCenterpiece(world, origin);
        buildEntrance(world, origin);
    }

    /** 选址检查：区块必须已加载，且范围内不能碰到基岩 */
    private static boolean canPlace(World world, BlockPos origin) {
        for (int dx = -HALF_WIDTH; dx <= HALF_WIDTH; dx++) {
            for (int dy = -HALF_HEIGHT; dy <= HALF_HEIGHT; dy++) {
                for (int dz = -HALF_WIDTH; dz <= HALF_WIDTH; dz++) {
                    BlockPos p = origin.add(dx, dy, dz);

                    if (!world.isBlockLoaded(p)) {
                        return false;
                    }
                    if (world.getBlockState(p).getBlock() == Blocks.BEDROCK) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /** 外壳：周边与上下用石砖，内部掏空 */
    private static void buildShell(World world, BlockPos origin) {
        for (int dx = -HALF_WIDTH; dx <= HALF_WIDTH; dx++) {
            for (int dy = -HALF_HEIGHT; dy <= HALF_HEIGHT; dy++) {
                for (int dz = -HALF_WIDTH; dz <= HALF_WIDTH; dz++) {
                    BlockPos p = origin.add(dx, dy, dz);

                    boolean wall = Math.abs(dx) == HALF_WIDTH
                            || Math.abs(dz) == HALF_WIDTH
                            || dy == -HALF_HEIGHT || dy == HALF_HEIGHT;

                    if (wall) {
                        world.setBlockState(p, Blocks.STONEBRICK.getDefaultState(), 2);
                    } else {
                        world.setBlockToAir(p);
                    }
                }
            }
        }
    }

    /** 中央祭坛（苔石） */
    private static void buildCenterpiece(World world, BlockPos origin) {
        world.setBlockState(origin, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 2);
    }

    /** 门洞：-Z 方向的 3 格高开口 */
    private static void buildEntrance(World world, BlockPos origin) {
        for (int dy = -1; dy <= 1; dy++) {
            world.setBlockToAir(origin.add(0, dy, -HALF_WIDTH));
        }
    }
}
