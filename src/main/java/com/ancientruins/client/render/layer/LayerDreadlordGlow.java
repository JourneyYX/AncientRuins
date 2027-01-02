package com.ancientruins.client.render.layer;

import com.ancientruins.client.model.ModelDreadlord;
import com.ancientruins.entity.EntityDreadlord;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.util.ResourceLocation;

/**
 * 发光层：用同一套模型再画一遍，贴图只保留眼睛、胸前/披风/剑上的符文，
 * 关闭光照、满亮度、加法混合，做出“紫光”效果。
 */
public class LayerDreadlordGlow implements LayerRenderer<EntityDreadlord> {

    private static final ResourceLocation GLOW_TEXTURE =
        new ResourceLocation("ancientruins", "textures/entity/dreadlord_glow.png");

    /** 独立的一套模型实例，只换贴图，姿势由同样的参数计算，和主模型完全同步 */
    private final ModelDreadlord glowModel = new ModelDreadlord();

    @Override
    public void doRenderLayer(EntityDreadlord entity, float limbSwing, float limbSwingAmount, float partialTicks,
                              float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        if (entity.isInvisible()) {
            return;
        }
        Minecraft.getMinecraft().getTextureManager().bindTexture(GLOW_TEXTURE);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
            GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.disableLighting();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);

        glowModel.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);

        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.tryBlendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        int brightness = entity.getBrightnessForRender();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,
            (float) (brightness % 65536), (float) (brightness / 65536));
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }
}
