
package com.ancientruins.world;

import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

public class RuinsWorldGenerator implements IWorldGenerator {

    @Override
    public void generate(Random random, int chunkX, int chunkZ,
                         World world, IChunkGenerator chunkGenerator,
                         IChunkProvider chunkProvider) {

        if (world.isRemote || world.provider.getDimension() != 0) {
            return;
        }

        // 测试阶段：每个区块约有 1/8 的生成机会
        if (random.nextInt(8) != 0) {
            return;
        }

        // 房间完全放在当前区块内
        int x = chunkX * 16 + 4 + random.nextInt(8);
        int z = chunkZ * 16 + 4 + random.nextInt(8);
        int y = 30 + random.nextInt(20);

        BlockPos origin = new BlockPos(x, y, z);

        // 避免破坏基岩
        if (y < 6 || y + 3 >= 256) {
            return;
        }

        // 检查空间是否加载
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    BlockPos p = origin.add(dx, dy, dz);

                    if (!world.isBlockLoaded(p)) {
                        return;
                    }

                    if (world.getBlockState(p).getBlock() == Blocks.BEDROCK) {
                        return;
                    }
                }
            }
        }

        // 建造石砖房间
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    BlockPos p = origin.add(dx, dy, dz);

                    boolean wall = Math.abs(dx) == 3
                            || Math.abs(dz) == 3
                            || dy == -2 || dy == 2;

                    if (wall) {
                        world.setBlockState(
                            p, Blocks.STONEBRICK.getDefaultState(), 2
                        );
                    } else {
                        world.setBlockToAir(p);
                    }
                }
            }
        }

        // 中央祭坛
        world.setBlockState(
            origin, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 2
        );

        // 房间入口
        for (int dy = -1; dy <= 1; dy++) {
            BlockPos entrance = origin.add(0, dy, -3);
            world.setBlockToAir(entrance);
        }
    }
}
