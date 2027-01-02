package com.ancientruins.client.render;

import com.ancientruins.client.model.ModelDreadlord;
import com.ancientruins.client.render.layer.LayerDreadlordGlow;
import com.ancientruins.entity.EntityDreadlord;

import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

/**
 * 恐惧魔王渲染器：多段紫袍骷髅模型 + 128×128 主贴图 + 发光层（紫眼/符文）。
 */
public class RenderDreadlord extends RenderLivingBase<EntityDreadlord> {

    private static final ResourceLocation TEXTURE =
        new ResourceLocation("ancientruins", "textures/entity/dreadlord.png");

    public RenderDreadlord(RenderManager renderManager) {
        super(renderManager, new ModelDreadlord(), 0.6F);
        this.addLayer(new LayerDreadlordGlow());
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityDreadlord entity) {
        return TEXTURE;
    }
}
