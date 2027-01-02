package com.ancientruins;

import com.ancientruins.command.CommandAncientRuins;
import com.ancientruins.entity.EntitySkeletonKnight;
import com.ancientruins.proxy.CommonProxy;
import com.ancientruins.world.MegaHallGenerator;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod(
    modid = AncientRuins.MODID,
    name = AncientRuins.NAME,
    version = AncientRuins.VERSION,
    acceptedMinecraftVersions = "[1.12.2]"
)
public class AncientRuins {
    public static final String MODID = "ancientruins";
    public static final String NAME = "Ancient Ruins";
    public static final String VERSION = "1.6";

    @Mod.Instance(MODID)
    public static AncientRuins INSTANCE;

    @SidedProxy(
        clientSide = "com.ancientruins.proxy.ClientProxy",
        serverSide = "com.ancientruins.proxy.CommonProxy"
    )
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        // 骷髅骑士实体注册：追踪距离 80，每 3 tick 同步一次位置
        EntityRegistry.registerModEntity(
            new ResourceLocation(MODID, "skeleton_knight"),
            EntitySkeletonKnight.class,
            "skeleton_knight",
            0,
            this,
            80,
            3,
            true
        );
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        // 巨型遗迹（主厅 + 分支）：低频生成、整座埋在地下，用延迟队列处理跨区块放置
        MegaHallGenerator megaHall = new MegaHallGenerator();
        GameRegistry.registerWorldGenerator(megaHall, 0);
        MinecraftForge.EVENT_BUS.register(megaHall);
        proxy.init(event);
    }

    // 调试命令：/ancientruins place | boss
    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandAncientRuins());
    }
}
