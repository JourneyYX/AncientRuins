package com.ancientruins.world;

import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

/**
 * 第一阶段原型：在主世界地下尝试生成一个小型石室。
 * 后续版本会改为结构模板生成，并加入地形检查与区块边界保护。
 */
public class RuinsWorldGenerator implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.isRemote || world.provider.getDimension() != 0) return;
        if (random.nextInt(35) != 0) return;

        int x = chunkX * 16 + 4 + random.nextInt(8);
        int z = chunkZ * 16 + 4 + random.nextInt(8);
        int y = 20 + random.nextInt(25);

        // 避免在未加载的区块之外写入；此原型仅在当前区块内放置小型结构。
        BlockPos origin = new BlockPos(x, y, z);
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    BlockPos p = origin.add(dx, dy, dz);
                    boolean wall = Math.abs(dx) == 3 || Math.abs(dz) == 3
                            || dy == -2 || dy == 2;
                    if (wall) {
                        world.setBlockState(p, Blocks.STONEBRICK.getDefaultState(), 2);
                    } else {
                        world.setBlockToAir(p);
                    }
                }
            }
        }
        world.setBlockState(origin, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 2);
    }
}
