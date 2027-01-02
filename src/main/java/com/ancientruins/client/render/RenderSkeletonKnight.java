package com.ancientruins.client.render;

import com.ancientruins.client.model.ModelSkeletonKnight;
import com.ancientruins.entity.EntitySkeletonKnight;

import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

/**
 * 骷髅骑士渲染器：使用自定义方块模型与 128×128 贴图。
 */
public class RenderSkeletonKnight extends RenderLivingBase<EntitySkeletonKnight> {

    private static final ResourceLocation TEXTURE =
        new ResourceLocation("ancientruins", "textures/entity/skeleton_knight.png");

    public RenderSkeletonKnight(RenderManager renderManager) {
        super(renderManager, new ModelSkeletonKnight(), 0.7F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntitySkeletonKnight entity) {
        return TEXTURE;
    }
}
