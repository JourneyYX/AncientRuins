package com.ancientruins.proxy;

import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

/**
 * 通用代理：服务端与客户端共用的初始化逻辑。
 */
public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        // 通用 preInit 暂时没有需要做的事；后续岩浆/粒子数据包注册可以放这里
    }

    public void init(FMLInitializationEvent event) {
        // 通用 init 暂时没有需要做的事
    }
}
