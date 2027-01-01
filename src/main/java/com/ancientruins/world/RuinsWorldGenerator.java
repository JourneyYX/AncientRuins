package com.ancientruins.world;

import java.util.Random;

import com.ancientruins.structure.UndergroundRuins;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

/**
 * 世界生成调度器：只负责“什么时候、在哪个坐标尝试生成”，具体结构交给 structure/ 包里的类。
 * 以后新增结构时，在这里加一行概率判断 + 调用即可。
 */
public class RuinsWorldGenerator implements IWorldGenerator {

    @Override
    public void generate(Random random, int chunkX, int chunkZ,
                         World world, IChunkGenerator chunkGenerator,
                         IChunkProvider chunkProvider) {

        // 只在服务端、主世界生成
        if (world.isRemote || world.provider.getDimension() != 0) {
            return;
        }

        // 测试阶段：每个区块约有 1/8 的生成机会
        if (random.nextInt(8) != 0) {
            return;
        }

        // 房间完全放在当前区块内（x、z 各偏移 0~7，房间半宽 3，不会跨区块）
        int x = chunkX * 16 + 4 + random.nextInt(8);
        int z = chunkZ * 16 + 4 + random.nextInt(8);
        int y = 30 + random.nextInt(20);

        UndergroundRuins.generate(world, new BlockPos(x, y, z));
    }
}
