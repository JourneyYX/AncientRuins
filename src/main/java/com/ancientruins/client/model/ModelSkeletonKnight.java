package com.ancientruins.client.model;

import com.ancientruins.entity.EntitySkeletonKnight;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/**
 * 骷髅骑士（黑甲巨剑 Boss）的方块模型。
 *
 * <p>坐标约定：模型空间里 +X 为模型的一侧、+Y 向下、-Z 为正面，1 格 = 16 像素。
 * 整体高约 49 像素（约 3 格），肩宽约 29 像素（约 1.8 格）。</p>
 *
 * <p>贴图 128×128，见 assets/ancientruins/textures/entity/skeleton_knight.png。
 * 各部件留成 public，后续写冲锋 / 劈砍 / 狂暴动作时直接改 rotateAngle。</p>
 */
public class ModelSkeletonKnight extends ModelBase {

    public final ModelRenderer head;
    public final ModelRenderer crest;
    public final ModelRenderer hornA;
    public final ModelRenderer hornTipA;
    public final ModelRenderer hornB;
    public final ModelRenderer hornTipB;

    public final ModelRenderer torso;
    public final ModelRenderer belt;
    public final ModelRenderer cloak;

    public final ModelRenderer armRight;
    public final ModelRenderer pauldronRight;
    public final ModelRenderer spikeRight;
    public final ModelRenderer sword;
    public final ModelRenderer grip;
    public final ModelRenderer guard;
    public final ModelRenderer blade;
    public final ModelRenderer bladeTip;

    public final ModelRenderer armLeft;
    public final ModelRenderer pauldronLeft;
    public final ModelRenderer spikeLeft;

    public final ModelRenderer legRight;
    public final ModelRenderer legLeft;

    public ModelSkeletonKnight() {
        this.textureWidth = 128;
        this.textureHeight = 128;

        // ---------- 头 / 头盔 / 角 ----------
        head = part(0, 0);
        head.addBox(-5F, -11F, -5F, 10, 11, 10);
        head.setRotationPoint(0F, 0F, 0F);

        crest = part(42, 16);
        crest.addBox(-1.5F, -4F, -5.5F, 3, 4, 11);
        crest.setRotationPoint(0F, -11F, 0F);
        head.addChild(crest);

        // 双角：两段式，先向外斜、角尖再向上弯回来，角尖为深色
        hornA = part(42, 0);
        hornA.addBox(-1.5F, -5F, -1.5F, 3, 5, 3);
        hornA.setRotationPoint(-4.5F, -9F, 0F);
        hornA.rotateAngleZ = -0.55F;
        head.addChild(hornA);

        hornTipA = part(104, 0);
        hornTipA.addBox(-1F, -5F, -1F, 2, 5, 2);
        hornTipA.setRotationPoint(0F, -5F, 0F);
        hornTipA.rotateAngleZ = 0.35F;
        hornA.addChild(hornTipA);

        hornB = part(42, 0);
        hornB.addBox(-1.5F, -5F, -1.5F, 3, 5, 3);
        hornB.setRotationPoint(4.5F, -9F, 0F);
        hornB.rotateAngleZ = 0.55F;
        head.addChild(hornB);

        hornTipB = part(104, 0);
        hornTipB.addBox(-1F, -5F, -1F, 2, 5, 2);
        hornTipB.setRotationPoint(0F, -5F, 0F);
        hornTipB.rotateAngleZ = -0.35F;
        hornB.addChild(hornTipB);

        // ---------- 躯干 / 腰带 / 披风 ----------
        torso = part(0, 24);
        torso.addBox(-8F, 0F, -4F, 16, 17, 8);
        torso.setRotationPoint(0F, 0F, 0F);

        belt = part(0, 51);
        belt.addBox(-8.5F, 0F, -4.5F, 17, 3, 9);
        belt.setRotationPoint(0F, 15F, 0F);
        torso.addChild(belt);

        cloak = part(28, 66);
        cloak.addBox(-7F, 0F, 0F, 14, 22, 1);
        cloak.setRotationPoint(0F, 1F, 4F);
        cloak.rotateAngleX = 0.12F;

        // ---------- 右臂（持剑） ----------
        armRight = part(56, 0);
        armRight.addBox(-2.5F, 0F, -2.5F, 5, 16, 5);
        armRight.setRotationPoint(-10.5F, 1F, 0F);
        armRight.rotateAngleX = -0.78F;
        armRight.rotateAngleZ = 0.12F;

        pauldronRight = part(56, 22);
        pauldronRight.addBox(-4F, -4F, -4F, 8, 5, 8);
        pauldronRight.setRotationPoint(0F, -1F, 0F);
        armRight.addChild(pauldronRight);

        spikeRight = part(92, 0);
        spikeRight.addBox(-1F, -5F, -1F, 2, 5, 2);
        spikeRight.setRotationPoint(-2.5F, -2.5F, 0F);
        spikeRight.rotateAngleZ = -0.4F;
        armRight.addChild(spikeRight);

        sword = part(80, 50);
        sword.setRotationPoint(0F, 15F, 0F);
        armRight.addChild(sword);

        grip = part(80, 50);
        grip.addBox(-1F, -2F, -1F, 2, 7, 2);
        grip.setRotationPoint(0F, 0F, 0F);
        sword.addChild(grip);

        guard = part(80, 42);
        guard.addBox(-6.5F, 5F, -1.5F, 13, 2, 3);
        guard.setRotationPoint(0F, 0F, 0F);
        sword.addChild(guard);

        blade = part(62, 42);
        blade.addBox(-2.5F, 7F, -1F, 5, 16, 2);
        blade.setRotationPoint(0F, 0F, 0F);
        sword.addChild(blade);

        bladeTip = part(92, 50);
        bladeTip.addBox(-1.5F, 23F, -1F, 3, 4, 2);
        bladeTip.setRotationPoint(0F, 0F, 0F);
        sword.addChild(bladeTip);

        // ---------- 左臂 ----------
        armLeft = part(56, 0);
        armLeft.addBox(-2.5F, 0F, -2.5F, 5, 16, 5);
        armLeft.setRotationPoint(10.5F, 1F, 0F);
        armLeft.rotateAngleX = -0.05F;
        armLeft.rotateAngleZ = -0.10F;

        pauldronLeft = part(56, 22);
        pauldronLeft.addBox(-4F, -4F, -4F, 8, 5, 8);
        pauldronLeft.setRotationPoint(0F, -1F, 0F);
        armLeft.addChild(pauldronLeft);

        spikeLeft = part(92, 0);
        spikeLeft.addBox(-1F, -5F, -1F, 2, 5, 2);
        spikeLeft.setRotationPoint(2.5F, -2.5F, 0F);
        spikeLeft.rotateAngleZ = 0.4F;
        armLeft.addChild(spikeLeft);

        // ---------- 双腿 ----------
        legRight = part(0, 66);
        legRight.addBox(-3F, 0F, -3F, 6, 17, 6);
        legRight.setRotationPoint(-4.5F, 17F, 0F);

        legLeft = part(0, 66);
        legLeft.addBox(-3F, 0F, -3F, 6, 17, 6);
        legLeft.setRotationPoint(4.5F, 17F, 0F);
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

        head.render(scale);
        torso.render(scale);
        cloak.render(scale);
        armRight.render(scale);
        armLeft.render(scale);
        legRight.render(scale);
        legLeft.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks,
                                  float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
        float walk = limbSwingAmount;
        float breathe = MathHelper.sin(ageInTicks * 0.06F);

        // 头部跟随视线
        head.rotateAngleY = netHeadYaw * 0.017453292F;
        head.rotateAngleX = headPitch * 0.017453292F;

        // 双腿交替迈步
        legRight.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 0.7F * walk;
        legLeft.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 0.7F * walk;

        // 躯干轻微起伏
        torso.rotateAngleX = 0.02F + breathe * 0.012F;

        // 左臂自然摆动
        armLeft.rotateAngleX = -0.05F + MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 0.35F * walk;
        armLeft.rotateAngleZ = -0.10F;

        // 右臂保持持剑姿势，只做很小幅度的呼吸/走动晃动
        armRight.rotateAngleX = -0.78F + breathe * 0.03F - walk * 0.12F;
        armRight.rotateAngleZ = 0.12F;

        // 披风在身后轻轻摆动
        cloak.rotateAngleX = 0.12F + MathHelper.sin(ageInTicks * 0.08F) * 0.04F + walk * 0.22F;

        // ---------- 技能动作：根据服务端同步的状态和已进行 tick 摆姿势 ----------
        if (!(entityIn instanceof EntitySkeletonKnight)) {
            return;
        }
        EntitySkeletonKnight boss = (EntitySkeletonKnight) entityIn;
        int state = boss.getActionState();
        if (state == EntitySkeletonKnight.STATE_IDLE) {
            return;
        }
        int tick = boss.getActionTick();

        switch (state) {
            case EntitySkeletonKnight.STATE_CHARGE_WINDUP: {
                // 前倾压低身体、双臂后收，蓄力发抖
                float p = clamp01(tick / (float) EntitySkeletonKnight.CHARGE_WINDUP_TICKS);
                float shake = MathHelper.sin(ageInTicks * 2.4F) * 0.03F * p;
                torso.rotateAngleX += 0.05F * p + shake;
                head.rotateAngleX -= 0.10F * p;
                legRight.rotateAngleX = -0.30F * p;
                legLeft.rotateAngleX = 0.26F * p;
                armRight.rotateAngleX = -0.78F - 0.35F * p;
                armRight.rotateAngleZ = 0.12F + 0.30F * p;
                armLeft.rotateAngleX = -0.05F + 0.45F * p;
                armLeft.rotateAngleZ = -0.10F - 0.25F * p;
                cloak.rotateAngleX = 0.12F + 0.35F * p + shake;
                break;
            }
            case EntitySkeletonKnight.STATE_CHARGING: {
                // 俯身冲刺：一腿前伸一腿后蹬，披风向后拉直
                float bob = MathHelper.sin(ageInTicks * 1.4F) * 0.04F;
                torso.rotateAngleX += 0.14F + bob;
                head.rotateAngleX -= 0.16F;
                legRight.rotateAngleX = -0.62F;
                legLeft.rotateAngleX = 0.58F;
                armRight.rotateAngleX = -0.35F;
                armRight.rotateAngleZ = 0.45F;
                armLeft.rotateAngleX = 0.95F;
                armLeft.rotateAngleZ = -0.20F;
                cloak.rotateAngleX = 0.65F + bob * 2.0F;
                break;
            }
            case EntitySkeletonKnight.STATE_CLEAVE_WINDUP: {
                // 举剑过顶，身体略后仰，蓄力发抖
                float p = clamp01(tick / (float) EntitySkeletonKnight.CLEAVE_WINDUP_TICKS);
                float shake = MathHelper.sin(ageInTicks * 2.0F) * 0.025F * p;
                armRight.rotateAngleX = -0.78F - 1.97F * p;
                armRight.rotateAngleZ = 0.12F - 0.20F * p;
                armLeft.rotateAngleX = -0.05F - 0.55F * p;
                armLeft.rotateAngleZ = -0.10F - 0.35F * p;
                torso.rotateAngleX -= 0.06F * p + shake;
                head.rotateAngleX -= 0.12F * p;
                cloak.rotateAngleX = 0.12F + 0.28F * p;
                break;
            }
            case EntitySkeletonKnight.STATE_CLEAVING: {
                // 快速下劈：前 5 tick 落剑（与伤害判定同拍），之后保持收势
                float p = clamp01(tick / (float) EntitySkeletonKnight.CLEAVING_TICKS);
                float swing = clamp01(p / 0.5F);
                swing = swing * swing * (3.0F - 2.0F * swing);
                armRight.rotateAngleX = -2.75F + 3.15F * swing;
                armRight.rotateAngleZ = -0.08F;
                armLeft.rotateAngleX = -0.60F + 0.75F * swing;
                armLeft.rotateAngleZ = -0.45F + 0.40F * swing;
                torso.rotateAngleX += 0.10F * swing;
                head.rotateAngleX += 0.10F * swing;
                legRight.rotateAngleX = -0.15F * swing;
                legLeft.rotateAngleX = 0.15F * swing;
                cloak.rotateAngleX = 0.40F - 0.25F * swing;
                break;
            }
            case EntitySkeletonKnight.STATE_RECOVER: {
                // 收势回气
                float p = clamp01(tick / (float) EntitySkeletonKnight.RECOVER_TICKS);
                armRight.rotateAngleX = -0.78F + 0.18F * p;
                torso.rotateAngleX += 0.05F * (1.0F - p);
                break;
            }
            case EntitySkeletonKnight.STATE_MELEE: {
                // 普攻：抬起 → 下劈 → 回位
                float p = clamp01(tick / (float) EntitySkeletonKnight.MELEE_TICKS);
                float raise = p < 0.30F ? p / 0.30F : 1.0F;
                float chop = p < 0.30F ? 0.0F : (p < 0.65F ? (p - 0.30F) / 0.35F : 1.0F);
                float back = p < 0.65F ? 0.0F : (p - 0.65F) / 0.35F;
                float angle = -0.78F - 1.35F * raise + 1.95F * chop;
                armRight.rotateAngleX = angle + 0.18F * back;
                torso.rotateAngleX += 0.12F * chop - 0.04F * raise;
                armLeft.rotateAngleX = -0.05F + 0.35F * raise - 0.55F * chop;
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
