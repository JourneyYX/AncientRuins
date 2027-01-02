package com.ancientruins;

import com.ancientruins.command.CommandAncientRuins;
import com.ancientruins.world.RuinsWorldGenerator;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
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
    public static final String VERSION = "1.3";

    @Mod.Instance(MODID)
    public static AncientRuins INSTANCE;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        GameRegistry.registerWorldGenerator(new RuinsWorldGenerator(), 0);
    }

    // 只注册一个调试命令，不改动任何世界生成行为
    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandAncientRuins());
    }
}
