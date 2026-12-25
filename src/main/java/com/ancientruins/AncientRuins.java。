package com.ancientruins;

import com.ancientruins.world.RuinsWorldGenerator;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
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
    public static final String VERSION = "1.0";

    @Mod.Instance(MODID)
    public static AncientRuins INSTANCE;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        GameRegistry.registerWorldGenerator(new RuinsWorldGenerator(), 0);
    }
}
