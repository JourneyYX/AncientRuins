package com.ancientruins.client.model;

import com.ancientruins.entity.EntityDreadlord;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/**
 * 恐惧魔王（Dreadlord / Naeus，紫袍骷髅）的多段骨架方块模型。
 *
 * <p>对照参考图复刻：紫色连帽长袍、骷髅脸红眼、胸口外露肋骨、骨手、
 * 金腰带、长袍下摆、黑裤腿 + 骨纹、背后一对黑色蝙蝠翼、暗青细剑。</p>
 *
 * <p>坐标约定：模型空间 +Y 向下，-Z 为正面，1 格 = 16 像素；脚底位于 y = 24
 * （RenderLivingBase 会把模型原点放在脚底上方 1.5 格）。整体高约 44 像素（约 2.75 格），
 * 翼展约 35 像素。</p>
 *
 * <p>骨架层级：躯干 → 腰带/袍摆/左右翼（翼根 → 翼尖）；兜帽 → 顶褶；
 * 上臂 → 前臂 → 骨手 → 剑；大腿 → 小腿 → 靴子。共 28 个部件。</p>
 *
 * <p>贴图 128×128：textures/entity/dreadlord.png；发光层：textures/entity/dreadlord_glow.png。</p>
 */
public class ModelDreadlord extends ModelBase {

    public final ModelRenderer torso;
    public final ModelRenderer belt;
    public final ModelRenderer skirt;
    public final ModelRenderer hood;
    public final ModelRenderer hoodFold;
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
    public final ModelRenderer wingR1;
    public final ModelRenderer wingR2;
    public final ModelRenderer wingR3;
    public final ModelRenderer wingL1;
    public final ModelRenderer wingL2;
    public final ModelRenderer wingL3;

    public ModelDreadlord() {
        this.textureWidth = 128;
        this.textureHeight = 128;

        torso = part(41, 0);
        torso.addBox(-5.5F, -14F, -3F, 11, 14, 6);
        torso.setRotationPoint(0F, 4F, 0F);

        belt = part(17, 51);
        belt.addBox(-6F, -3F, -3.5F, 12, 3, 7);
        belt.setRotationPoint(0F, 0F, 0F);
        torso.addChild(belt);

        skirt = part(76, 0);
        skirt.addBox(-6F, -2F, -3.5F, 12, 11, 7);
        skirt.setRotationPoint(0F, -2F, 0F);
        torso.addChild(skirt);

        hood = part(0, 0);
        hood.addBox(-5F, -11F, -5F, 10, 10, 10);
        hood.setRotationPoint(0F, -10F, 0F);

        hoodFold = part(99, 51);
        hoodFold.addBox(-3.5F, 0F, -2.5F, 7, 1, 5);
        hoodFold.setRotationPoint(0F, -11F, 0F);
        hoodFold.rotateAngleX = 0.1F;
        hood.addChild(hoodFold);

        armRight = part(67, 38);
        armRight.addBox(-2F, 0F, -2F, 4, 7, 4);
        armRight.setRotationPoint(-6.2F, -8F, 0F);
        armRight.rotateAngleX = -0.16F;
        armRight.rotateAngleZ = 0.1F;

        forearmRight = part(84, 38);
        forearmRight.addBox(-2F, 0F, -2F, 4, 7, 4);
        forearmRight.setRotationPoint(0F, 7F, 0F);
        forearmRight.rotateAngleX = -0.2F;
        armRight.addChild(forearmRight);

        handRight = part(56, 51);
        handRight.addBox(-2F, 0F, -2F, 4, 4, 4);
        handRight.setRotationPoint(0F, 7F, 0F);
        handRight.rotateAngleX = 0.1F;
        forearmRight.addChild(handRight);

        sword = new ModelRenderer(this, 0, 0);
        sword.setRotationPoint(0F, 2.5F, -0.5F);
        sword.rotateAngleX = -0.55F;
        handRight.addChild(sword);

        grip = part(90, 51);
        grip.addBox(-1F, -2F, -1F, 2, 6, 2);
        grip.setRotationPoint(0F, 0F, 0F);
        sword.addChild(grip);

        guard = part(0, 63);
        guard.addBox(-3.5F, 4F, -1.5F, 7, 1, 3);
        guard.setRotationPoint(0F, 0F, 0F);
        sword.addChild(guard);

        blade = part(115, 0);
        blade.addBox(-1.5F, 5F, -0.5F, 3, 16, 1);
        blade.setRotationPoint(0F, 0F, 0F);
        sword.addChild(blade);

        bladeTip = part(21, 63);
        bladeTip.addBox(-0.5F, 21F, -0.5F, 1, 2, 1);
        bladeTip.setRotationPoint(0F, 0F, 0F);
        sword.addChild(bladeTip);

        armLeft = part(101, 38);
        armLeft.addBox(-2F, 0F, -2F, 4, 7, 4);
        armLeft.setRotationPoint(6.2F, -8F, 0F);
        armLeft.rotateAngleX = -0.1F;
        armLeft.rotateAngleZ = -0.1F;

        forearmLeft = part(0, 51);
        forearmLeft.addBox(-2F, 0F, -2F, 4, 7, 4);
        forearmLeft.setRotationPoint(0F, 7F, 0F);
        forearmLeft.rotateAngleX = -0.14F;
        armLeft.addChild(forearmLeft);

        handLeft = part(73, 51);
        handLeft.addBox(-2F, 0F, -2F, 4, 4, 4);
        handLeft.setRotationPoint(0F, 7F, 0F);
        handLeft.rotateAngleX = 0.08F;
        forearmLeft.addChild(handLeft);

        thighRight = part(78, 21);
        thighRight.addBox(-2F, 0F, -2F, 4, 8, 4);
        thighRight.setRotationPoint(-2.3F, 4F, 0F);

        shinRight = part(95, 21);
        shinRight.addBox(-2F, 0F, -2F, 4, 8, 4);
        shinRight.setRotationPoint(0F, 8F, 0F);
        thighRight.addChild(shinRight);

        bootRight = part(17, 38);
        bootRight.addBox(-2.5F, 0F, -3.5F, 5, 4, 7);
        bootRight.setRotationPoint(0F, 8F, 0F);
        shinRight.addChild(bootRight);

        thighLeft = part(112, 21);
        thighLeft.addBox(-2F, 0F, -2F, 4, 8, 4);
        thighLeft.setRotationPoint(2.3F, 4F, 0F);

        shinLeft = part(0, 38);
        shinLeft.addBox(-2F, 0F, -2F, 4, 8, 4);
        shinLeft.setRotationPoint(0F, 8F, 0F);
        thighLeft.addChild(shinLeft);

        bootLeft = part(42, 38);
        bootLeft.addBox(-2.5F, 0F, -3.5F, 5, 4, 7);
        bootLeft.setRotationPoint(0F, 8F, 0F);
        shinLeft.addChild(bootLeft);

        wingR1 = part(0, 21);
        wingR1.addBox(-5F, -15F, 0F, 5, 15, 1);
        wingR1.setRotationPoint(-2.5F, -11.5F, 3.2F);
        wingR1.rotateAngleX = 0.05F;
        wingR1.rotateAngleZ = -0.12F;
        torso.addChild(wingR1);

        wingR2 = part(26, 21);
        wingR2.addBox(-5F, -14F, 0F, 5, 14, 1);
        wingR2.setRotationPoint(-2.5F, -11.5F, 3.2F);
        wingR2.rotateAngleX = 0.05F;
        wingR2.rotateAngleZ = -0.62F;
        torso.addChild(wingR2);

        wingR3 = part(52, 21);
        wingR3.addBox(-5F, -12F, 0F, 5, 12, 1);
        wingR3.setRotationPoint(-2.5F, -11.5F, 3.2F);
        wingR3.rotateAngleX = 0.05F;
        wingR3.rotateAngleZ = -1.15F;
        torso.addChild(wingR3);

        wingL1 = part(13, 21);
        wingL1.addBox(0F, -15F, 0F, 5, 15, 1);
        wingL1.setRotationPoint(2.5F, -11.5F, 3.2F);
        wingL1.rotateAngleX = 0.05F;
        wingL1.rotateAngleZ = 0.12F;
        torso.addChild(wingL1);

        wingL2 = part(39, 21);
        wingL2.addBox(0F, -14F, 0F, 5, 14, 1);
        wingL2.setRotationPoint(2.5F, -11.5F, 3.2F);
        wingL2.rotateAngleX = 0.05F;
        wingL2.rotateAngleZ = 0.62F;
        torso.addChild(wingL2);

        wingL3 = part(65, 21);
        wingL3.addBox(0F, -12F, 0F, 5, 12, 1);
        wingL3.setRotationPoint(2.5F, -11.5F, 3.2F);
        wingL3.rotateAngleX = 0.05F;
        wingL3.rotateAngleZ = 1.15F;
        torso.addChild(wingL3);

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

        hood.rotateAngleY = netHeadYaw * 0.017453292F;
        hood.rotateAngleX = headPitch * 0.017453292F + 0.02F + breathe * 0.018F;
        hood.rotateAngleZ = 0.0F;
        hoodFold.rotateAngleX = 0.10F + MathHelper.sin(ageInTicks * 0.075F) * 0.05F + walk * 0.12F;

        torso.rotateAngleX = 0.03F + breathe * 0.014F;
        torso.rotateAngleY = 0.0F;
        torso.rotateAngleZ = sway * 0.015F * (0.4F + walk);
        skirt.rotateAngleX = breathe * 0.010F + walk * 0.10F;

        float flap = MathHelper.sin(ageInTicks * 0.075F) * 0.09F;
        float sweep = MathHelper.cos(ageInTicks * 0.055F) * 0.05F;
        wingR1.rotateAngleZ = -0.12F - flap - walk * 0.10F;
        wingL1.rotateAngleZ = 0.12F + flap + walk * 0.10F;
        wingR2.rotateAngleZ = -0.62F - flap * 0.95F - walk * 0.16F;
        wingL2.rotateAngleZ = 0.62F + flap * 0.95F + walk * 0.16F;
        wingR3.rotateAngleZ = -1.15F - flap * 0.80F - walk * 0.22F;
        wingL3.rotateAngleZ = 1.15F + flap * 0.80F + walk * 0.22F;
        wingR1.rotateAngleY = sweep;
        wingL1.rotateAngleY = -sweep;
        wingR1.rotateAngleX = 0.05F + breathe * 0.02F;
        wingL1.rotateAngleX = 0.05F + breathe * 0.02F;
        wingR2.rotateAngleX = 0.05F + breathe * 0.02F;
        wingL2.rotateAngleX = 0.05F + breathe * 0.02F;
        wingR3.rotateAngleX = 0.05F + breathe * 0.02F;
        wingL3.rotateAngleX = 0.05F + breathe * 0.02F;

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

        float armL = MathHelper.cos(phase + (float) Math.PI) * 0.40F * walk;
        armLeft.rotateAngleX = -0.10F + armL;
        armLeft.rotateAngleY = 0.0F;
        armLeft.rotateAngleZ = -0.10F - 0.04F * walk;
        forearmLeft.rotateAngleX = -0.14F - Math.max(0.0F, armL / 0.40F) * 0.35F * walk;
        handLeft.rotateAngleX = 0.08F + 0.10F * walk;

        armRight.rotateAngleX = -0.16F + breathe * 0.03F - 0.10F * walk + MathHelper.cos(phase) * 0.10F * walk;
        armRight.rotateAngleY = 0.0F;
        armRight.rotateAngleZ = 0.10F + 0.02F * MathHelper.sin(ageInTicks * 0.05F);
        forearmRight.rotateAngleX = -0.20F + 0.04F * walk;
        handRight.rotateAngleX = 0.10F;
        sword.rotateAngleX = -0.55F;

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
                float p = clamp01(tick / (float) EntityDreadlord.CHARGE_WINDUP_TICKS);
                float shake = MathHelper.sin(ageInTicks * 2.6F) * 0.025F * p;
                torso.rotateAngleX += 0.10F * p + shake;
                hood.rotateAngleX -= 0.20F * p;
                thighRight.rotateAngleX = -0.42F * p;
                shinRight.rotateAngleX = 0.62F * p;
                bootRight.rotateAngleX = -0.25F * p;
                thighLeft.rotateAngleX = 0.32F * p;
                shinLeft.rotateAngleX = 0.30F * p;
                bootLeft.rotateAngleX = -0.10F * p;
                armRight.rotateAngleX = -0.16F - 0.70F * p + shake;
                forearmRight.rotateAngleX = -0.20F - 0.30F * p;
                sword.rotateAngleX = -0.55F + 0.20F * p;
                armLeft.rotateAngleX = -0.10F + 0.55F * p;
                armLeft.rotateAngleZ = -0.10F - 0.25F * p;
                forearmLeft.rotateAngleX = -0.14F - 0.55F * p;
                wingR1.rotateAngleZ = -0.12F - 0.62F * p + shake;
                wingL1.rotateAngleZ = 0.12F + 0.62F * p - shake;
                wingR2.rotateAngleZ = -0.62F - 0.52F * p + shake;
                wingL2.rotateAngleZ = 0.62F + 0.52F * p - shake;
                wingR3.rotateAngleZ = -1.15F - 0.36F * p + shake;
                wingL3.rotateAngleZ = 1.15F + 0.36F * p - shake;
                skirt.rotateAngleX += 0.10F * p;
                break;
            }
            case EntityDreadlord.STATE_CHARGING: {
                float bob = MathHelper.sin(ageInTicks * 1.5F) * 0.03F;
                torso.rotateAngleX += 0.22F + bob;
                hood.rotateAngleX -= 0.34F;
                thighRight.rotateAngleX = -0.78F;
                shinRight.rotateAngleX = 0.36F;
                bootRight.rotateAngleX = -0.12F;
                thighLeft.rotateAngleX = 0.72F;
                shinLeft.rotateAngleX = 0.55F;
                bootLeft.rotateAngleX = 0.20F;
                armRight.rotateAngleX = -1.30F + bob;
                forearmRight.rotateAngleX = -0.08F;
                handRight.rotateAngleX = 0.0F;
                sword.rotateAngleX = -0.10F;
                armLeft.rotateAngleX = 0.88F;
                armLeft.rotateAngleZ = -0.38F;
                forearmLeft.rotateAngleX = -0.55F;
                wingR1.rotateAngleZ = -0.70F + bob;
                wingL1.rotateAngleZ = 0.70F - bob;
                wingR2.rotateAngleZ = -1.00F + bob;
                wingL2.rotateAngleZ = 1.00F - bob;
                wingR3.rotateAngleZ = -1.32F + bob;
                wingL3.rotateAngleZ = 1.32F - bob;
                wingR1.rotateAngleX = -0.38F;
                wingL1.rotateAngleX = -0.38F;
                wingR2.rotateAngleX = -0.38F;
                wingL2.rotateAngleX = -0.38F;
                wingR3.rotateAngleX = -0.38F;
                wingL3.rotateAngleX = -0.38F;
                skirt.rotateAngleX += 0.22F;
                break;
            }
            case EntityDreadlord.STATE_CLEAVE_WINDUP: {
                float p = clamp01(tick / (float) EntityDreadlord.CLEAVE_WINDUP_TICKS);
                float shake = MathHelper.sin(ageInTicks * 2.2F) * 0.02F * p;
                torso.rotateAngleX -= 0.10F * p + shake;
                hood.rotateAngleX -= 0.14F * p;
                armRight.rotateAngleX = -0.16F - 2.35F * p;
                forearmRight.rotateAngleX = -0.20F - 0.25F * p;
                handRight.rotateAngleX = 0.10F - 0.10F * p;
                sword.rotateAngleX = -0.55F + 0.90F * p;
                armLeft.rotateAngleX = -0.10F - 0.55F * p;
                armLeft.rotateAngleZ = -0.10F - 0.40F * p;
                forearmLeft.rotateAngleX = -0.14F - 0.45F * p;
                thighRight.rotateAngleX = -0.14F * p;
                thighLeft.rotateAngleX = 0.16F * p;
                shinRight.rotateAngleX = 0.20F * p;
                wingR1.rotateAngleZ = -0.12F - 0.60F * p;
                wingL1.rotateAngleZ = 0.12F + 0.60F * p;
                wingR2.rotateAngleZ = -0.62F - 0.46F * p;
                wingL2.rotateAngleZ = 0.62F + 0.46F * p;
                wingR3.rotateAngleZ = -1.15F - 0.30F * p;
                wingL3.rotateAngleZ = 1.15F + 0.30F * p;
                break;
            }
            case EntityDreadlord.STATE_CLEAVING: {
                float p = clamp01(tick / (float) EntityDreadlord.CLEAVING_TICKS);
                float swing = clamp01(p / 0.5F);
                swing = swing * swing * (3.0F - 2.0F * swing);
                armRight.rotateAngleX = -2.51F + 3.30F * swing;
                forearmRight.rotateAngleX = -0.45F + 0.95F * swing;
                handRight.rotateAngleX = 0.10F;
                sword.rotateAngleX = 0.35F - 1.35F * swing;
                torso.rotateAngleX += 0.02F + 0.14F * swing;
                hood.rotateAngleX += 0.10F * swing - 0.16F * (1.0F - swing);
                armLeft.rotateAngleX = -0.65F + 0.80F * swing;
                armLeft.rotateAngleZ = -0.50F + 0.38F * swing;
                forearmLeft.rotateAngleX = -0.59F + 0.50F * swing;
                thighRight.rotateAngleX = -0.38F * swing;
                shinRight.rotateAngleX = 0.42F * swing;
                bootRight.rotateAngleX = -0.15F * swing;
                thighLeft.rotateAngleX = 0.32F * swing;
                shinLeft.rotateAngleX = 0.36F * swing;
                bootLeft.rotateAngleX = 0.16F * swing;
                wingR1.rotateAngleZ = -0.72F + 0.42F * swing;
                wingL1.rotateAngleZ = 0.72F - 0.42F * swing;
                wingR2.rotateAngleZ = -1.08F + 0.34F * swing;
                wingL2.rotateAngleZ = 1.08F - 0.34F * swing;
                wingR3.rotateAngleZ = -1.45F + 0.24F * swing;
                wingL3.rotateAngleZ = 1.45F - 0.24F * swing;
                skirt.rotateAngleX += 0.10F * swing;
                break;
            }
            case EntityDreadlord.STATE_RECOVER: {
                float p = clamp01(tick / (float) EntityDreadlord.RECOVER_TICKS);
                armRight.rotateAngleX = -0.16F + 0.16F * p;
                forearmRight.rotateAngleX = -0.20F + 0.10F * p;
                torso.rotateAngleX += 0.05F * (1.0F - p);
                break;
            }
            case EntityDreadlord.STATE_MELEE: {
                float p = clamp01(tick / (float) EntityDreadlord.MELEE_TICKS);
                float raise = p < 0.30F ? p / 0.30F : 1.0F;
                float chop = p < 0.30F ? 0.0F : (p < 0.65F ? (p - 0.30F) / 0.35F : 1.0F);
                float back = p < 0.65F ? 0.0F : (p - 0.65F) / 0.35F;
                armRight.rotateAngleX = -0.16F - 1.45F * raise + 2.05F * chop + 0.18F * back;
                forearmRight.rotateAngleX = -0.20F - 0.35F * raise + 0.55F * chop;
                sword.rotateAngleX = -0.55F - 0.15F * raise + 0.50F * chop;
                torso.rotateAngleX += 0.12F * chop - 0.05F * raise;
                hood.rotateAngleX += 0.08F * chop;
                armLeft.rotateAngleX = -0.10F + 0.35F * raise - 0.50F * chop;
                forearmLeft.rotateAngleX = -0.14F - 0.35F * raise + 0.25F * chop;
                thighRight.rotateAngleX += -0.18F * chop;
                shinRight.rotateAngleX += 0.22F * chop;
                wingR1.rotateAngleZ -= 0.22F * chop;
                wingL1.rotateAngleZ += 0.22F * chop;
                wingR2.rotateAngleZ -= 0.18F * chop;
                wingL2.rotateAngleZ += 0.18F * chop;
                wingR3.rotateAngleZ -= 0.12F * chop;
                wingL3.rotateAngleZ += 0.12F * chop;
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
