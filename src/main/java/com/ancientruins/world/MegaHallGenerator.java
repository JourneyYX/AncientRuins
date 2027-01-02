package com.ancientruins.world;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import com.ancientruins.structure.MegaHall;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * 巨型遗迹（主厅 + 分支）的世界生成调度器。
 *
 * <p>设计要点：</p>
 * <ul>
 *   <li><b>低频 + 不重叠</b>：把世界按 24 个区块（384 格）划成网格，每个格子最多放 1 座，
 *       且中心只在格子中间 4~19 区块的范围内取点，所以相邻两座至少隔开 9 个区块，
 *       不会出现「一个没探索完又挖出另一个」的尴尬。</li>
 *   <li><b>整座埋在地下</b>：选址时会在中心附近采样 9 个点，取最低的地表高度，
 *       再让整座结构整体下沉到地表以下，头顶至少保留 5 格覆盖层；遇到海洋/岩浆直接放弃。</li>
 *   <li><b>跨区块安全</b>：主厅 + 分支最远跨 5~6 个区块，不能在世界生成时直接写。
 *       这里先登记坐标，等到包含它的全部区块都加载好之后，在下一个 tick 一次性放下。</li>
 * </ul>
 */
public class MegaHallGenerator implements IWorldGenerator {

    /** 网格边长（单位：区块）。384 格 */
    private static final int REGION_CHUNKS = 24;

    /** 结构中心在网格内的区块偏移范围 [OFFSET_MIN, OFFSET_MIN + OFFSET_RANGE) */
    private static final int OFFSET_MIN = 4;
    private static final int OFFSET_RANGE = 16;

    /** 每个网格出现结构的概率 */
    private static final double CHANCE = 0.35D;

    /** 穹顶上方至少保留的覆盖层格数 */
    private static final int BURY_MARGIN = 5;

    /** 地板最低允许高度（避开基岩层） */
    private static final int MIN_FLOOR_Y = 6;

    /** 等待放置的结构队列（只在服务器线程访问） */
    private static final List<Pending> PENDING = new ArrayList<Pending>();

    private static final class Pending {
        final int x;
        final int z;

        Pending(int x, int z) {
            this.x = x;
            this.z = z;
        }
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ,
                         World world, IChunkGenerator chunkGenerator,
                         IChunkProvider chunkProvider) {

        if (world == null || world.isRemote || world.provider.getDimension() != 0) {
            return;
        }

        // 用「网格 + 世界种子」决定这一片要不要有、放在哪
        int rx = Math.floorDiv(chunkX, REGION_CHUNKS);
        int rz = Math.floorDiv(chunkZ, REGION_CHUNKS);

        long seed = world.getSeed()
                ^ (rx * 0x9E3779B97F4A7C15L)
                ^ (rz * 0xC2B2AE3D27D4EB4FL);
        Random regionRnd = new Random(seed);

        if (regionRnd.nextDouble() >= CHANCE) {
            return;
        }

        int targetCX = rx * REGION_CHUNKS + OFFSET_MIN + regionRnd.nextInt(OFFSET_RANGE);
        int targetCZ = rz * REGION_CHUNKS + OFFSET_MIN + regionRnd.nextInt(OFFSET_RANGE);

        // 只有恰好是「目标区块」生成时才登记，避免同一座被登记多次
        if (chunkX != targetCX || chunkZ != targetCZ) {
            return;
        }

        int centerX = targetCX * 16 + 8;
        int centerZ = targetCZ * 16 + 8;

        for (Pending p : PENDING) {
            if (p.x == centerX && p.z == centerZ) {
                return;
            }
        }
        PENDING.add(new Pending(centerX, centerZ));
    }

    /** 每个世界 tick 检查一次：有没有排队的结构已经满足放置条件 */
    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        World world = event.world;
        if (world == null || world.isRemote || world.provider.getDimension() != 0) {
            return;
        }
        if (PENDING.isEmpty()) {
            return;
        }

        Iterator<Pending> it = PENDING.iterator();
        while (it.hasNext()) {
            Pending p = it.next();
            if (!chunksReady(world, p.x, p.z)) {
                continue;
            }
            it.remove();
            tryPlace(world, p.x, p.z);
        }
    }

    /** 结构覆盖到的全部区块是否都已加载 */
    private static boolean chunksReady(World world, int x, int z) {
        int minCX = (x - MegaHall.MAX_REACH_X) >> 4;
        int maxCX = (x + MegaHall.MAX_REACH_X) >> 4;
        int minCZ = (z - MegaHall.HALF_Z) >> 4;
        int maxCZ = (z + MegaHall.HALF_Z) >> 4;

        for (int cx = minCX; cx <= maxCX; cx++) {
            for (int cz = minCZ; cz <= maxCZ; cz++) {
                if (!world.isBlockLoaded(new BlockPos(cx * 16 + 8, 64, cz * 16 + 8))) {
                    return false;
                }
            }
        }
        return true;
    }

    /** 选址安全检查 + 下沉到地下 + 生成 */
    private static void tryPlace(World world, int x, int z) {
        int minSurface = Integer.MAX_VALUE;
        int[] offsets = {-16, 0, 16};

        for (int dx : offsets) {
            for (int dz : offsets) {
                int px = x + dx;
                int pz = z + dz;
                int h = world.getHeight(px, pz);

                // 地表下面是水或岩浆 → 放弃（不在海里/岩浆湖边生成）
                if (h <= 1) {
                    return;
                }
                IBlockState below = world.getBlockState(new BlockPos(px, h - 1, pz));
                if (below.getMaterial().isLiquid()) {
                    return;
                }
                if (h < minSurface) {
                    minSurface = h;
                }
            }
        }

        // 整座结构整体下沉：让穹顶最高点也在最低地表之下至少 BURY_MARGIN 格
        int floorY = minSurface - MegaHall.VAULT_TOP - BURY_MARGIN;
        if (floorY < MIN_FLOOR_Y) {
            return;
        }

        MegaHall.generate(world, new BlockPos(x, floorY, z));
    }
}
