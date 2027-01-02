package com.ancientruins.proxy;

import com.ancientruins.client.gui.BossHealthOverlay;
import com.ancientruins.client.render.RenderSkeletonKnight;
import com.ancientruins.entity.EntitySkeletonKnight;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

/**
 * 客户端代理：只在这里注册那些在服务端不存在的渲染类，避免服务端加载崩溃。
 */
public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        RenderingRegistry.registerEntityRenderingHandler(
            EntitySkeletonKnight.class,
            new IRenderFactory<EntitySkeletonKnight>() {
                @Override
                public Render<? super EntitySkeletonKnight> createRenderFor(RenderManager manager) {
                    return new RenderSkeletonKnight(manager);
                }
            }
        );
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        // 屏幕上方 Boss 血条与预警提示
        MinecraftForge.EVENT_BUS.register(new BossHealthOverlay());
    }
}
