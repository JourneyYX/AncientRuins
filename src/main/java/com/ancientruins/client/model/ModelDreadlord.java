package com.ancientruins.client.model;

import com.ancientruins.entity.EntityDreadlord;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/**
 * 恐惧魔王（Dreadlord，紫袍骷髅）的多段骨架方块模型。
 *
 * <p>坐标约定：模型空间 +Y 向下，-Z 为正面，1 格 = 16 像素；脚底位于 y = 24
 * （RenderLivingBase 会把模型原点放在脚底上方 1.5 格）。整体高约 51 像素（约 3.2 格）。</p>
 *
 * <p>骨架层级：躯干 → 披肩/腰带/下摆/前襟/两段披风；兜帽 → 帽尖/下颌；
 * 上臂 → 前臂 → 骨手 → 剑；大腿 → 小腿 → 靴子。共 27 个部件。</p>
 *
 * <p>贴图 128×128：textures/entity/dreadlord.png；发光层：textures/entity/dreadlord_glow.png。</p>
 */
public class ModelDreadlord extends ModelBase {

    public final ModelRenderer torso;
    public final ModelRenderer mantle;
    public final ModelRenderer belt;
    public final ModelRenderer skirt;
    public final ModelRenderer tabard;
    public final ModelRenderer cape1;
    public final ModelRenderer cape2;
    public final ModelRenderer hood;
    public final ModelRenderer hoodTip;
    public final ModelRenderer jaw;
    public final ModelRenderer armRight;
    public final ModelRenderer forearmRight;
    public final ModelRenderer handRight;
    public final ModelRenderer sword;
    public final ModelRenderer grip;
    public final ModelRenderer guard;
    public final ModelRenderer blade;
    public final ModelRenderer bladeTip;
    public final ModelRenderer armLeft;
    public final ModelRenderer forearmLeft;
    public final ModelRenderer handLeft;
    public final ModelRenderer thighRight;
    public final ModelRenderer shinRight;
    public final ModelRenderer bootRight;
    public final ModelRenderer thighLeft;
    public final ModelRenderer shinLeft;
    public final ModelRenderer bootLeft;

    public ModelDreadlord() {
        this.textureWidth = 128;
        this.textureHeight = 128;

        torso = part(9, 0);
        torso.addBox(-7F, -12F, -4F, 14, 14, 8);
        torso.setRotationPoint(0F, -4F, 0F);

        mantle = part(49, 75);
        mantle.addBox(-8F, -12F, -4F, 16, 3, 8);
        mantle.setRotationPoint(0F, -12F, 0F);
        torso.addChild(mantle);

        belt = part(0, 75);
        belt.addBox(-7.5F, -3F, -4.5F, 15, 3, 9);
        belt.setRotationPoint(0F, 0F, 0F);
        torso.addChild(belt);

        skirt = part(0, 24);
        skirt.addBox(-8F, 0F, -5F, 16, 8, 10);
        skirt.setRotationPoint(0F, 2F, 0F);
        torso.addChild(skirt);

        tabard = part(96, 60);
        tabard.addBox(-2.5F, 0F, -0.5F, 5, 12, 1);
        tabard.setRotationPoint(0F, 1F, -5.2F);
        tabard.rotateAngleX = 0.05F;
        torso.addChild(tabard);

        cape1 = part(21, 43);
        cape1.addBox(-6F, 0F, 0F, 12, 14, 1);
        cape1.setRotationPoint(0F, -11F, 4.1F);
        cape1.rotateAngleX = 0.1F;
        torso.addChild(cape1);

        cape2 = part(48, 43);
        cape2.addBox(-5.5F, 0F, 0F, 11, 14, 1);
        cape2.setRotationPoint(0F, 13.5F, 0.4F);
        cape2.rotateAngleX = 0.06F;
        cape1.addChild(cape2);

        hood = part(54, 0);
        hood.addBox(-4.5F, -11F, -4.5F, 9, 11, 9);
        hood.setRotationPoint(0F, -16F, 0F);

        hoodTip = part(26, 88);
        hoodTip.addBox(-1.5F, -5F, 0F, 3, 5, 2);
        hoodTip.setRotationPoint(0F, -9F, 4.2F);
        hoodTip.rotateAngleX = 0.55F;
        hood.addChild(hoodTip);

        jaw = part(63, 88);
        jaw.addBox(-2.5F, 0F, -1F, 5, 3, 1);
        jaw.setRotationPoint(0F, -3F, -4.6F);
        hood.addChild(jaw);

        armRight = part(103, 24);
        armRight.addBox(-2.5F, 0F, -2.5F, 5, 11, 5);
        armRight.setRotationPoint(-8.5F, -14F, 0F);
        armRight.rotateAngleX = -0.3F;
        armRight.rotateAngleZ = 0.12F;

        forearmRight = part(62, 60);
        forearmRight.addBox(-2F, 0F, -2F, 4, 10, 4);
        forearmRight.setRotationPoint(0F, 11F, 0F);
        forearmRight.rotateAngleX = -0.62F;
        armRight.addChild(forearmRight);

        handRight = part(98, 75);
        handRight.addBox(-2F, 0F, -2F, 4, 4, 4);
        handRight.setRotationPoint(0F, 10F, 0F);
        handRight.rotateAngleX = 0.25F;
        forearmRight.addChild(handRight);

        sword = new ModelRenderer(this, 0, 0);
        sword.setRotationPoint(0F, 2.5F, -0.5F);
        sword.rotateAngleX = -0.85F;
        handRight.addChild(sword);

        grip = part(17, 88);
        grip.addBox(-1F, -2F, -1F, 2, 6, 2);
        grip.setRotationPoint(0F, 0F, 0F);
        sword.addChild(grip);

        guard = part(37, 88);
        guard.addBox(-3.5F, 4F, -1.5F, 7, 2, 3);
        guard.setRotationPoint(0F, 0F, 0F);
        sword.addChild(guard);

        blade = part(0, 0);
        blade.addBox(-1.5F, 6F, -0.5F, 3, 22, 1);
        blade.setRotationPoint(0F, 0F, 0F);
        sword.addChild(blade);

        bladeTip = part(58, 88);
        bladeTip.addBox(-0.5F, 28F, -0.5F, 1, 4, 1);
        bladeTip.setRotationPoint(0F, 0F, 0F);
        sword.addChild(bladeTip);

        armLeft = part(0, 43);
        armLeft.addBox(-2.5F, 0F, -2.5F, 5, 11, 5);
        armLeft.setRotationPoint(8.5F, -14F, 0F);
        armLeft.rotateAngleX = -0.12F;
        armLeft.rotateAngleZ = -0.1F;

        forearmLeft = part(79, 60);
        forearmLeft.addBox(-2F, 0F, -2F, 4, 10, 4);
        forearmLeft.setRotationPoint(0F, 11F, 0F);
        forearmLeft.rotateAngleX = -0.3F;
        armLeft.addChild(forearmLeft);

        handLeft = part(0, 88);
        handLeft.addBox(-2F, 0F, -2F, 4, 4, 4);
        handLeft.setRotationPoint(0F, 10F, 0F);
        handLeft.rotateAngleX = 0.15F;
        forearmLeft.addChild(handLeft);

        thighRight = part(53, 24);
        thighRight.addBox(-3F, 0F, -3F, 6, 10, 6);
        thighRight.setRotationPoint(-3.5F, -2F, 0F);

        shinRight = part(73, 43);
        shinRight.addBox(-2.5F, 0F, -2.5F, 5, 10, 5);
        shinRight.setRotationPoint(0F, 10F, 0F);
        thighRight.addChild(shinRight);

        bootRight = part(0, 60);
        bootRight.addBox(-3.5F, 0F, -4.2F, 7, 6, 8);
        bootRight.setRotationPoint(0F, 10F, 0F);
        shinRight.addChild(bootRight);

        thighLeft = part(78, 24);
        thighLeft.addBox(-3F, 0F, -3F, 6, 10, 6);
        thighLeft.setRotationPoint(3.5F, -2F, 0F);

        shinLeft = part(94, 43);
        shinLeft.addBox(-2.5F, 0F, -2.5F, 5, 10, 5);
        shinLeft.setRotationPoint(0F, 10F, 0F);
        thighLeft.addChild(shinLeft);

        bootLeft = part(31, 60);
        bootLeft.addBox(-3.5F, 0F, -4.2F, 7, 6, 8);
        bootLeft.setRotationPoint(0F, 10F, 0F);
        shinLeft.addChild(bootLeft);

    }

    private ModelRenderer part(int u, int v) {
        ModelRenderer r = new ModelRenderer(this, u, v);
        r.setTextureSize(128, 128);
        return r;
    }

    @Override
    public void render(Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks,
                       float netHeadYaw, float headPitch, float scale) {
        setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entityIn);

        torso.render(scale);
        hood.render(scale);
        armRight.render(scale);
        armLeft.render(scale);
        thighRight.render(scale);
        thighLeft.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks,
                                  float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
        float walk = limbSwingAmount;
        float phase = limbSwing * 0.6662F;
        float breathe = MathHelper.sin(ageInTicks * 0.06F);
        float sway = MathHelper.sin(ageInTicks * 0.045F);

        // ---------- 头部：兜帽随视线转动，帽尖与下颌轻晃 ----------
        hood.rotateAngleY = netHeadYaw * 0.017453292F;
        hood.rotateAngleX = headPitch * 0.017453292F + 0.02F + breathe * 0.018F;
        hood.rotateAngleZ = 0.0F;
        hoodTip.rotateAngleX = 0.55F + MathHelper.sin(ageInTicks * 0.075F) * 0.07F + walk * 0.22F;
        jaw.rotateAngleX = 0.04F + walk * 0.05F + MathHelper.sin(ageInTicks * 0.11F) * 0.015F;

        // ---------- 躯干与布料 ----------
        torso.rotateAngleX = 0.03F + breathe * 0.014F;
        torso.rotateAngleY = 0.0F;
        torso.rotateAngleZ = sway * 0.015F * (0.4F + walk);
        mantle.rotateAngleX = breathe * 0.008F;
        skirt.rotateAngleX = breathe * 0.010F + walk * 0.10F;
        tabard.rotateAngleX = 0.05F + MathHelper.sin(ageInTicks * 0.07F + 0.6F) * 0.03F + walk * 0.28F;

        // ---------- 两段式披风：错开相位摆动 ----------
        cape1.rotateAngleX = 0.10F + breathe * 0.022F + walk * 0.30F;
        cape2.rotateAngleX = 0.06F + MathHelper.sin(ageInTicks * 0.07F - 0.9F) * 0.055F + walk * 0.22F;

        // ---------- 双腿：髋 → 膝 → 踝 三节联动 ----------
        float legR = MathHelper.cos(phase) * 0.55F * walk;
        float legL = MathHelper.cos(phase + (float) Math.PI) * 0.55F * walk;
        float kneeR = Math.max(0.0F, MathHelper.sin(phase + 1.05F)) * 0.95F * walk;
        float kneeL = Math.max(0.0F, MathHelper.sin(phase + 1.05F + (float) Math.PI)) * 0.95F * walk;
        thighRight.rotateAngleX = legR;
        thighLeft.rotateAngleX = legL;
        shinRight.rotateAngleX = kneeR;
        shinLeft.rotateAngleX = kneeL;
        bootRight.rotateAngleX = -0.45F * kneeR - 0.10F * legR;
        bootLeft.rotateAngleX = -0.45F * kneeL - 0.10F * legL;

        // ---------- 左臂：肩 → 肘 → 腕 自由摆动 ----------
        float armL = MathHelper.cos(phase + (float) Math.PI) * 0.40F * walk;
        armLeft.rotateAngleX = -0.12F + armL;
        armLeft.rotateAngleY = 0.0F;
        armLeft.rotateAngleZ = -0.10F - 0.04F * walk;
        forearmLeft.rotateAngleX = -0.30F - Math.max(0.0F, armL / 0.40F) * 0.40F * walk;
        handLeft.rotateAngleX = 0.15F + 0.10F * walk;

        // ---------- 右臂：握剑，随步伐小幅晃动 ----------
        armRight.rotateAngleX = -0.30F + breathe * 0.03F - 0.10F * walk + MathHelper.cos(phase) * 0.10F * walk;
        armRight.rotateAngleY = 0.0F;
        armRight.rotateAngleZ = 0.12F + 0.02F * MathHelper.sin(ageInTicks * 0.05F);
        forearmRight.rotateAngleX = -0.62F + 0.06F * walk;
        handRight.rotateAngleX = 0.25F;
        sword.rotateAngleX = -0.85F;

        if (!(entityIn instanceof EntityDreadlord)) {
            return;
        }
        EntityDreadlord boss = (EntityDreadlord) entityIn;
        int state = boss.getActionState();
        if (state == EntityDreadlord.STATE_IDLE) {
            return;
        }
        int tick = boss.getActionTick();

        switch (state) {
            case EntityDreadlord.STATE_CHARGE_WINDUP: {
                // 压低身体、收剑蓄力，下颌张开，披风向两边炸起
                float p = clamp01(tick / (float) EntityDreadlord.CHARGE_WINDUP_TICKS);
                float shake = MathHelper.sin(ageInTicks * 2.6F) * 0.025F * p;
                torso.rotateAngleX += 0.10F * p + shake;
                hood.rotateAngleX -= 0.20F * p;
                jaw.rotateAngleX = 0.05F + 0.22F * p + shake;
                thighRight.rotateAngleX = -0.42F * p;
                shinRight.rotateAngleX = 0.62F * p;
                bootRight.rotateAngleX = -0.25F * p;
                thighLeft.rotateAngleX = 0.32F * p;
                shinLeft.rotateAngleX = 0.30F * p;
                bootLeft.rotateAngleX = -0.10F * p;
                armRight.rotateAngleX = -0.30F - 0.70F * p + shake;
                forearmRight.rotateAngleX = -0.62F - 0.30F * p;
                sword.rotateAngleX = -0.85F + 0.20F * p;
                armLeft.rotateAngleX = -0.12F + 0.55F * p;
                armLeft.rotateAngleZ = -0.10F - 0.25F * p;
                forearmLeft.rotateAngleX = -0.30F - 0.55F * p;
                cape1.rotateAngleX = 0.10F + 0.38F * p + shake;
                cape2.rotateAngleX = 0.06F + 0.25F * p + shake * 1.5F;
                skirt.rotateAngleX += 0.10F * p;
                tabard.rotateAngleX += 0.25F * p;
                break;
            }
            case EntityDreadlord.STATE_CHARGING: {
                // 弓步突刺：剑臂前伸、另一手后收，披风向后拉直
                float bob = MathHelper.sin(ageInTicks * 1.5F) * 0.03F;
                torso.rotateAngleX += 0.22F + bob;
                hood.rotateAngleX -= 0.34F;
                jaw.rotateAngleX = 0.28F;
                thighRight.rotateAngleX = -0.78F;
                shinRight.rotateAngleX = 0.36F;
                bootRight.rotateAngleX = -0.12F;
                thighLeft.rotateAngleX = 0.72F;
                shinLeft.rotateAngleX = 0.55F;
                bootLeft.rotateAngleX = 0.20F;
                armRight.rotateAngleX = -1.42F + bob;
                forearmRight.rotateAngleX = -0.08F;
                handRight.rotateAngleX = 0.0F;
                sword.rotateAngleX = -0.12F;
                armLeft.rotateAngleX = 0.88F;
                armLeft.rotateAngleZ = -0.38F;
                forearmLeft.rotateAngleX = -0.55F;
                cape1.rotateAngleX = 0.80F + bob * 2.0F;
                cape2.rotateAngleX = 0.50F + bob * 2.0F;
                skirt.rotateAngleX += 0.22F;
                tabard.rotateAngleX += 0.55F;
                break;
            }
            case EntityDreadlord.STATE_CLEAVE_WINDUP: {
                // 举剑过顶，身体后仰
                float p = clamp01(tick / (float) EntityDreadlord.CLEAVE_WINDUP_TICKS);
                float shake = MathHelper.sin(ageInTicks * 2.2F) * 0.02F * p;
                torso.rotateAngleX -= 0.10F * p + shake;
                hood.rotateAngleX -= 0.14F * p;
                jaw.rotateAngleX = 0.04F + 0.18F * p;
                armRight.rotateAngleX = -0.30F - 2.30F * p;
                forearmRight.rotateAngleX = -0.62F - 0.25F * p;
                handRight.rotateAngleX = 0.25F - 0.10F * p;
                sword.rotateAngleX = -0.85F + 0.90F * p;
                armLeft.rotateAngleX = -0.12F - 0.55F * p;
                armLeft.rotateAngleZ = -0.10F - 0.40F * p;
                forearmLeft.rotateAngleX = -0.30F - 0.45F * p;
                thighRight.rotateAngleX = -0.14F * p;
                thighLeft.rotateAngleX = 0.16F * p;
                shinRight.rotateAngleX = 0.20F * p;
                cape1.rotateAngleX = 0.10F + 0.30F * p;
                cape2.rotateAngleX = 0.06F + 0.20F * p;
                break;
            }
            case EntityDreadlord.STATE_CLEAVING: {
                // 前 5 tick 落剑（与伤害判定同拍），随后保持收势
                float p = clamp01(tick / (float) EntityDreadlord.CLEAVING_TICKS);
                float swing = clamp01(p / 0.5F);
                swing = swing * swing * (3.0F - 2.0F * swing);
                armRight.rotateAngleX = -2.60F + 3.30F * swing;
                forearmRight.rotateAngleX = -0.87F + 0.95F * swing;
                handRight.rotateAngleX = 0.15F;
                sword.rotateAngleX = 0.05F - 1.35F * swing;
                torso.rotateAngleX += 0.02F + 0.14F * swing;
                hood.rotateAngleX += 0.10F * swing - 0.16F * (1.0F - swing);
                jaw.rotateAngleX = 0.06F + 0.26F * swing;
                armLeft.rotateAngleX = -0.67F + 0.80F * swing;
                armLeft.rotateAngleZ = -0.50F + 0.38F * swing;
                forearmLeft.rotateAngleX = -0.75F + 0.60F * swing;
                thighRight.rotateAngleX = -0.38F * swing;
                shinRight.rotateAngleX = 0.42F * swing;
                bootRight.rotateAngleX = -0.15F * swing;
                thighLeft.rotateAngleX = 0.32F * swing;
                shinLeft.rotateAngleX = 0.36F * swing;
                bootLeft.rotateAngleX = 0.16F * swing;
                cape1.rotateAngleX = 0.45F - 0.25F * swing;
                cape2.rotateAngleX = 0.30F - 0.15F * swing;
                skirt.rotateAngleX += 0.10F * swing;
                tabard.rotateAngleX += 0.20F * (1.0F - swing);
                break;
            }
            case EntityDreadlord.STATE_RECOVER: {
                float p = clamp01(tick / (float) EntityDreadlord.RECOVER_TICKS);
                armRight.rotateAngleX = -0.30F + 0.16F * p;
                forearmRight.rotateAngleX = -0.62F + 0.10F * p;
                torso.rotateAngleX += 0.05F * (1.0F - p);
                break;
            }
            case EntityDreadlord.STATE_MELEE: {
                // 普攻：抬剑 → 斜劈 → 收剑
                float p = clamp01(tick / (float) EntityDreadlord.MELEE_TICKS);
                float raise = p < 0.30F ? p / 0.30F : 1.0F;
                float chop = p < 0.30F ? 0.0F : (p < 0.65F ? (p - 0.30F) / 0.35F : 1.0F);
                float back = p < 0.65F ? 0.0F : (p - 0.65F) / 0.35F;
                armRight.rotateAngleX = -0.30F - 1.45F * raise + 2.05F * chop + 0.18F * back;
                forearmRight.rotateAngleX = -0.62F - 0.35F * raise + 0.55F * chop;
                sword.rotateAngleX = -0.85F - 0.15F * raise + 0.50F * chop;
                torso.rotateAngleX += 0.12F * chop - 0.05F * raise;
                hood.rotateAngleX += 0.08F * chop;
                jaw.rotateAngleX = 0.05F + 0.15F * chop;
                armLeft.rotateAngleX = -0.12F + 0.35F * raise - 0.50F * chop;
                forearmLeft.rotateAngleX = -0.30F - 0.35F * raise + 0.25F * chop;
                thighRight.rotateAngleX += -0.18F * chop;
                shinRight.rotateAngleX += 0.22F * chop;
                cape1.rotateAngleX += 0.15F * chop;
                break;
            }
            default:
                break;
        }
    }

    private static float clamp01(float value) {
        return value < 0.0F ? 0.0F : (value > 1.0F ? 1.0F : value);
    }
}
