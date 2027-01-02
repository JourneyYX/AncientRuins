package com.ancientruins.client.gui;

import com.ancientruins.entity.EntitySkeletonKnight;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * 屏幕上方 Boss 血条：附近 48 格内有骷髅骑士时显示，带预警提示文字。
 */
public class BossHealthOverlay {

    private static final double SHOW_RANGE_SQ = 48.0D * 48.0D;

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.HOTBAR) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.player;
        if (player == null || mc.world == null) {
            return;
        }

        EntitySkeletonKnight boss = null;
        double best = SHOW_RANGE_SQ;
        for (Entity entity : mc.world.loadedEntityList) {
            if (!(entity instanceof EntitySkeletonKnight)) {
                continue;
            }
            double distSq = entity.getDistanceSq(player);
            if (distSq < best) {
                best = distSq;
                boss = (EntitySkeletonKnight) entity;
            }
        }
        if (boss == null) {
            return;
        }

        ScaledResolution resolution = event.getResolution();
        int screenWidth = resolution.getScaledWidth();
        int barWidth = 200;
        int left = (screenWidth - barWidth) / 2;
        int top = 14;

        float ratio = MathHelper.clamp(boss.getHealth() / boss.getMaxHealth(), 0.0F, 1.0F);

        GlStateManager.enableBlend();
        Gui.drawRect(left - 2, top - 2, left + barWidth + 2, top + 10, 0x88000000);
        Gui.drawRect(left, top, left + barWidth, top + 8, 0xAA1A1A1A);
        if (ratio > 0.0F) {
            int fillWidth = Math.max(1, (int) (barWidth * ratio));
            Gui.drawRect(left, top, left + fillWidth, top + 8, 0xFFB02020);
            Gui.drawRect(left, top, left + fillWidth, top + 3, 0xFFE05040);
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();

        mc.fontRenderer.drawStringWithShadow("骷髅骑士", left, top - 12, 0xFFFFFFFF);
        String hpText = String.format("%.0f / %.0f", boss.getHealth(), boss.getMaxHealth());
        mc.fontRenderer.drawStringWithShadow(hpText,
            left + barWidth - mc.fontRenderer.getStringWidth(hpText), top - 12, 0xFFC0C0C0);

        String tip = boss.getActionTip();
        if (tip != null) {
            int tipWidth = mc.fontRenderer.getStringWidth(tip);
            mc.fontRenderer.drawStringWithShadow(tip, (screenWidth - tipWidth) / 2, top + 14, 0xFFFF8840);
        }
    }
}
