package com.ancientruins.entity;

import java.util.List;
import java.util.Random;

import com.ancientruins.entity.ai.EntityAISkeletonKnightCombat;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * 骷髅骑士：黑甲巨剑 Boss（第二阶段：冲锋 + 重劈 + 命中反馈）。
 *
 * <p>所有技能都走同一套状态机：预警（站定、蓄力、地面/扇形粒子提示）→ 动作（伤害判定 + 音效 + 粒子）→
 * 后摇。状态与已进行 tick 通过 {@link EntityDataManager} 同步给客户端，模型据此播放抬剑、劈砍、前倾等动作。</p>
 *
 * <p>数值都提成常量，试玩后直接改这里再编译即可。</p>
 */
public class EntitySkeletonKnight extends EntityMob {

    // ---------- 动作状态 ----------
    public static final int STATE_IDLE = 0;
    public static final int STATE_CHARGE_WINDUP = 1;
    public static final int STATE_CHARGING = 2;
    public static final int STATE_CLEAVE_WINDUP = 3;
    public static final int STATE_CLEAVING = 4;
    public static final int STATE_RECOVER = 5;
    public static final int STATE_MELEE = 6;

    // ---------- 各阶段时长（tick，20 tick = 1 秒） ----------
    public static final int CHARGE_WINDUP_TICKS = 20;
    public static final int CLEAVE_WINDUP_TICKS = 16;
    public static final int CLEAVING_TICKS = 10;
    public static final int CLEAVE_HIT_TICK = 5;
    public static final int RECOVER_TICKS = 8;
    public static final int MELEE_TICKS = 10;
    public static final int MELEE_HIT_TICK = 4;

    // ---------- 冷却（tick） ----------
    public static final int CHARGE_COOLDOWN = 110;
    public static final int CLEAVE_COOLDOWN = 70;
    public static final int MELEE_COOLDOWN = 22;

    // ---------- 数值 ----------
    public static final float CHARGE_SPEED = 0.85F;     // 每 tick 位移（约 17 格/秒）
    public static final float CHARGE_DAMAGE = 12.0F;
    public static final float CLEAVE_DAMAGE = 16.0F;
    public static final float MELEE_DAMAGE = 8.0F;
    public static final double CLEAVE_RANGE = 4.2D;
    public static final double CLEAVE_ARC_DOT = 0.42D;  // cos(约 65°)
    public static final double MELEE_RANGE = 3.2D;
    public static final double MELEE_ARC_DOT = 0.5D;    // cos(约 60°)

    private static final DataParameter<Integer> ACTION_STATE =
        EntityDataManager.createKey(EntitySkeletonKnight.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> ACTION_TICK =
        EntityDataManager.createKey(EntitySkeletonKnight.class, DataSerializers.VARINT);

    /** 冲锋方向（水平单位向量，蓄力开始时锁定） */
    private Vec3d chargeDir = Vec3d.ZERO;
    /** 本次冲锋最多持续多少 tick（按蓄力时的距离估算，避免冲过头） */
    private int chargeRemain;
    private int chargeStuck;

    private int chargeCooldown;
    private int cleaveCooldown;
    private int meleeCooldown;

    public EntitySkeletonKnight(World world) {
        super(world);
        this.setSize(1.2F, 2.9F);
        this.experienceValue = 50;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(ACTION_STATE, Integer.valueOf(STATE_IDLE));
        this.dataManager.register(ACTION_TICK, Integer.valueOf(0));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(100.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.28D);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(8.0D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(32.0D);
        this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(0.6D);
        this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(6.0D);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(1, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAISkeletonKnightCombat(this));
        this.tasks.addTask(6, new EntityAIWanderAvoidWater(this, 1.0D));
        this.tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 12.0F));
        this.tasks.addTask(8, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, true));
    }

    // =====================================================================
    // 数据同步与查询
    // =====================================================================

    public int getActionState() {
        return this.dataManager.get(ACTION_STATE);
    }

    public int getActionTick() {
        return this.dataManager.get(ACTION_TICK);
    }

    /** 正在做动作（预警 / 冲锋 / 劈砍 / 后摇 / 近战）时返回 true，此时不执行常规追击。 */
    public boolean isBusy() {
        return this.getActionState() != STATE_IDLE;
    }

    public Random getRandom() {
        return this.rand;
    }

    /** 给屏幕 Boss 血条用的预警提示，没有则返回 null。 */
    public String getActionTip() {
        switch (this.getActionState()) {
            case STATE_CHARGE_WINDUP:
                return "蓄力冲锋 —— 快躲开直线！";
            case STATE_CHARGING:
                return "冲锋！";
            case STATE_CLEAVE_WINDUP:
                return "重劈预警 —— 离开正面扇形！";
            case STATE_CLEAVING:
                return "重劈！";
            default:
                return null;
        }
    }

    private void setActionState(int state) {
        if (!this.world.isRemote) {
            this.dataManager.set(ACTION_STATE, Integer.valueOf(state));
            this.dataManager.set(ACTION_TICK, Integer.valueOf(0));
        }
    }

    // =====================================================================
    // 主循环
    // =====================================================================

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.world.isRemote) {
            return;
        }
        if (this.chargeCooldown > 0) {
            this.chargeCooldown--;
        }
        if (this.cleaveCooldown > 0) {
            this.cleaveCooldown--;
        }
        if (this.meleeCooldown > 0) {
            this.meleeCooldown--;
        }
        this.tickAction();
    }

    /** 忙碌阶段由技能逻辑接管位移，屏蔽 AI 行走与重力，避免站定蓄力时被推着走。 */
    @Override
    public void travel(float strafe, float vertical, float forward) {
        if (!this.world.isRemote && this.isBusy()) {
            this.motionX = 0.0D;
            this.motionZ = 0.0D;
            return;
        }
        super.travel(strafe, vertical, forward);
    }

    private void tickAction() {
        int state = this.getActionState();
        if (state == STATE_IDLE) {
            return;
        }
        int tick = this.getActionTick();
        int before = state;

        switch (state) {
            case STATE_CHARGE_WINDUP:
                this.faceDirection(this.chargeDir);
                this.spawnChargeWarning(tick);
                if (tick >= CHARGE_WINDUP_TICKS) {
                    this.beginCharge();
                }
                break;
            case STATE_CHARGING:
                this.tickCharge(tick);
                break;
            case STATE_CLEAVE_WINDUP:
                this.faceTarget(this.getAttackTarget());
                this.spawnCleaveWarning(tick);
                if (tick >= CLEAVE_WINDUP_TICKS) {
                    this.beginCleave();
                }
                break;
            case STATE_CLEAVING:
                if (tick == CLEAVE_HIT_TICK) {
                    this.applyCleaveDamage();
                }
                if (tick >= CLEAVING_TICKS) {
                    this.cleaveCooldown = CLEAVE_COOLDOWN;
                    this.setActionState(STATE_RECOVER);
                }
                break;
            case STATE_RECOVER:
                if (tick >= RECOVER_TICKS) {
                    this.setActionState(STATE_IDLE);
                }
                break;
            case STATE_MELEE:
                if (tick == MELEE_HIT_TICK) {
                    this.doMeleeHit();
                }
                if (tick >= MELEE_TICKS) {
                    this.setActionState(STATE_IDLE);
                }
                break;
            default:
                this.setActionState(STATE_IDLE);
                break;
        }

        // 状态未切换时推进动作计时；切换时新状态已把计时清零
        if (this.getActionState() == before) {
            this.dataManager.set(ACTION_TICK, Integer.valueOf(tick + 1));
        }
    }

    // =====================================================================
    // 技能入口（由 AI 任务调用）
    // =====================================================================

    public boolean canStartCharge(double dist) {
        if (this.isBusy() || this.chargeCooldown > 0) {
            return false;
        }
        if (dist < 4.5D || dist > 20.0D) {
            return false;
        }
        return this.hasLineOfSight(this.getAttackTarget());
    }

    public boolean canStartCleave(double dist) {
        return !this.isBusy() && this.cleaveCooldown <= 0 && dist <= 3.9D;
    }

    public boolean canStartMelee() {
        return !this.isBusy() && this.meleeCooldown <= 0;
    }

    public boolean startCharge(EntityLivingBase target) {
        if (this.isBusy() || this.chargeCooldown > 0 || target == null) {
            return false;
        }
        double dx = target.posX - this.posX;
        double dz = target.posZ - this.posZ;
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist < 1.0E-3D) {
            return false;
        }
        this.chargeDir = new Vec3d(dx / dist, 0.0D, dz / dist);
        this.chargeRemain = (int) Math.min(40.0D, Math.ceil(dist / CHARGE_SPEED) + 6.0D);
        this.chargeStuck = 0;
        this.faceDirection(this.chargeDir);
        this.setActionState(STATE_CHARGE_WINDUP);
        this.getNavigator().clearPath();
        this.world.playSound(null, this.posX, this.posY, this.posZ,
            SoundEvents.ENTITY_IRONGOLEM_HURT, SoundCategory.HOSTILE, 1.8F, 0.55F);
        return true;
    }

    public boolean startCleave() {
        if (this.isBusy() || this.cleaveCooldown > 0) {
            return false;
        }
        this.faceTarget(this.getAttackTarget());
        this.setActionState(STATE_CLEAVE_WINDUP);
        this.getNavigator().clearPath();
        this.world.playSound(null, this.posX, this.posY, this.posZ,
            SoundEvents.ENTITY_IRONGOLEM_HURT, SoundCategory.HOSTILE, 1.6F, 0.7F);
        return true;
    }

    public boolean startMelee() {
        if (this.isBusy() || this.meleeCooldown > 0) {
            return false;
        }
        this.meleeCooldown = MELEE_COOLDOWN;
        this.setActionState(STATE_MELEE);
        this.getNavigator().clearPath();
        return true;
    }

    // =====================================================================
    // 冲锋
    // =====================================================================

    private void beginCharge() {
        this.setActionState(STATE_CHARGING);
        this.world.playSound(null, this.posX, this.posY, this.posZ,
            SoundEvents.ENTITY_IRONGOLEM_ATTACK, SoundCategory.HOSTILE, 1.6F, 0.75F);
    }

    private void tickCharge(int tick) {
        if (tick > this.chargeRemain || this.collidedHorizontally) {
            this.finishCharge();
            return;
        }

        double bx = this.posX;
        double bz = this.posZ;
        this.move(MoverType.SELF, this.chargeDir.x * CHARGE_SPEED, 0.0D, this.chargeDir.z * CHARGE_SPEED);
        this.motionX = 0.0D;
        this.motionZ = 0.0D;

        // 撞墙 / 被挡住：连续两 tick 没走出应有距离就停下
        double progress = (this.posX - bx) * this.chargeDir.x + (this.posZ - bz) * this.chargeDir.z;
        if (progress < CHARGE_SPEED * 0.4D) {
            this.chargeStuck++;
            if (this.chargeStuck >= 2) {
                this.spawn(EnumParticleTypes.SMOKE_LARGE, this.posX, this.posY + 0.4D, this.posZ, 8, 0.4D, 0.3D, 0.4D, 0.03D);
                this.world.playSound(null, this.posX, this.posY, this.posZ,
                    SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.HOSTILE, 0.7F, 1.4F);
                this.finishCharge();
                return;
            }
        } else {
            this.chargeStuck = 0;
        }

        // 冲锋残影
        if (tick % 2 == 0) {
            this.spawn(EnumParticleTypes.SMOKE_LARGE, this.posX, this.posY + 0.15D, this.posZ, 2, 0.25D, 0.05D, 0.25D, 0.01D);
            this.spawn(EnumParticleTypes.FLAME, this.posX + this.chargeDir.x * 1.1D, this.posY + 1.2D,
                this.posZ + this.chargeDir.z * 1.1D, 2, 0.18D, 0.3D, 0.18D, 0.01D);
        }

        // 命中玩家：造成伤害 + 击飞，并立刻停下
        List<EntityPlayer> players = this.world.getEntitiesWithinAABB(EntityPlayer.class,
            this.getEntityBoundingBox().grow(0.55D, 0.4D, 0.55D));
        for (EntityPlayer player : players) {
            if (player.capabilities.disableDamage || player.isSpectator()) {
                continue;
            }
            if (this.hitTarget(player, CHARGE_DAMAGE, 1.15F, 0.42D)) {
                this.world.playSound(null, player.posX, player.posY, player.posZ,
                    SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK, SoundCategory.HOSTILE, 1.2F, 0.7F);
                this.spawn(EnumParticleTypes.EXPLOSION_NORMAL, player.posX, player.posY + 0.8D, player.posZ,
                    6, 0.3D, 0.3D, 0.3D, 0.08D);
                this.finishCharge();
                return;
            }
        }
    }

    private void finishCharge() {
        this.chargeCooldown = CHARGE_COOLDOWN;
        this.setActionState(STATE_RECOVER);
    }

    private void spawnChargeWarning(int tick) {
        Vec3d dir = this.chargeDir;
        if (dir.x == 0.0D && dir.z == 0.0D) {
            return;
        }
        double maxLen = Math.max(4.0D, Math.min(20.0D, (this.chargeRemain + CHARGE_WINDUP_TICKS) * CHARGE_SPEED));
        Vec3d start = new Vec3d(this.posX, this.posY + 0.2D, this.posZ);
        Vec3d end = new Vec3d(this.posX + dir.x * maxLen, this.posY + 0.2D, this.posZ + dir.z * maxLen);
        RayTraceResult hit = this.world.rayTraceBlocks(start, end, false, true, false);
        double len = maxLen;
        if (hit != null && hit.hitVec != null) {
            len = Math.max(0.0D, hit.hitVec.distanceTo(start) - 0.6D);
        }

        // 沿冲锋路径滚动的预警虚线
        double phase = (tick % 10) * 0.36D;
        for (double d = phase + 0.6D; d < len; d += 1.8D) {
            double px = this.posX + dir.x * d;
            double pz = this.posZ + dir.z * d;
            this.spawn(EnumParticleTypes.FLAME, px, this.posY + 0.12D, pz, 1, 0.16D, 0.02D, 0.16D, 0.0D);
            if (tick % 4 == 0) {
                this.spawn(EnumParticleTypes.SMOKE_LARGE, px, this.posY + 0.15D, pz, 1, 0.2D, 0.02D, 0.2D, 0.0D);
            }
        }
        // 脚下蓄力烟尘
        this.spawn(EnumParticleTypes.SMOKE_LARGE, this.posX, this.posY + 0.1D, this.posZ, 3, 0.5D, 0.05D, 0.5D, 0.02D);
        if (tick % 5 == 0) {
            this.world.playSound(null, this.posX, this.posY, this.posZ,
                SoundEvents.ENTITY_IRONGOLEM_STEP, SoundCategory.HOSTILE, 1.2F, 0.6F);
        }
    }

    // =====================================================================
    // 重劈
    // =====================================================================

    private void beginCleave() {
        this.setActionState(STATE_CLEAVING);
    }

    private void applyCleaveDamage() {
        Vec3d fwd = this.horizontalLook();
        double baseAngle = Math.atan2(fwd.z, fwd.x);

        this.world.playSound(null, this.posX, this.posY, this.posZ,
            SoundEvents.ENTITY_IRONGOLEM_ATTACK, SoundCategory.HOSTILE, 1.9F, 0.7F);
        this.world.playSound(null, this.posX, this.posY, this.posZ,
            SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.HOSTILE, 1.0F, 1.15F);

        // 地面扇形冲击波
        for (double a = -0.95D; a <= 0.95D; a += 0.19D) {
            double angle = baseAngle + a;
            double r = 2.2D + 1.4D * Math.cos(a * 0.9D);
            double px = this.posX + Math.cos(angle) * r;
            double pz = this.posZ + Math.sin(angle) * r;
            this.spawn(EnumParticleTypes.SMOKE_LARGE, px, this.posY + 0.15D, pz, 1, 0.15D, 0.05D, 0.15D, 0.02D);
            this.spawn(EnumParticleTypes.FLAME, px, this.posY + 0.1D, pz, 1, 0.2D, 0.02D, 0.2D, 0.0D);
        }
        // 剑锋扫过的弧光
        for (double a = -1.0D; a <= 1.0D; a += 0.25D) {
            double angle = baseAngle + a;
            double px = this.posX + Math.cos(angle) * 2.6D;
            double pz = this.posZ + Math.sin(angle) * 2.6D;
            this.spawn(EnumParticleTypes.SWEEP_ATTACK, px, this.posY + 1.4D, pz, 1, 0.02D, 0.02D, 0.02D, 0.0D);
        }

        List<EntityPlayer> players = this.world.getEntitiesWithinAABB(EntityPlayer.class,
            this.getEntityBoundingBox().grow(3.0D, 2.0D, 3.0D));
        for (EntityPlayer player : players) {
            if (player.capabilities.disableDamage || player.isSpectator()) {
                continue;
            }
            double dx = player.posX - this.posX;
            double dz = player.posZ - this.posZ;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > CLEAVE_RANGE + 0.4D) {
                continue;
            }
            if (player.posY - this.posY > 3.2D || this.posY - player.posY > 4.0D) {
                continue;
            }
            double dot = dist < 0.05D ? 1.0D : (dx * fwd.x + dz * fwd.z) / dist;
            if (dot < CLEAVE_ARC_DOT) {
                continue;
            }
            this.hitTarget(player, CLEAVE_DAMAGE, 0.95F, 0.35D);
        }
    }

    private void spawnCleaveWarning(int tick) {
        Vec3d fwd = this.horizontalLook();
        double base = Math.atan2(fwd.z, fwd.x);
        // 从一侧扫到另一侧的扇形预警
        double sweep = ((tick % 8) / 8.0D) * 2.0D - 1.0D;
        for (int i = 0; i < 3; i++) {
            double a = base + (sweep + 0.07D * i) * 1.05D;
            double r = 3.0D + 0.4D * i;
            this.spawn(EnumParticleTypes.FLAME, this.posX + Math.cos(a) * r, this.posY + 0.12D,
                this.posZ + Math.sin(a) * r, 1, 0.1D, 0.02D, 0.1D, 0.0D);
        }
        // 剑身聚能
        this.spawn(EnumParticleTypes.FLAME, this.posX + fwd.x * 1.15D, this.posY + 2.5D,
            this.posZ + fwd.z * 1.15D, 2, 0.18D, 0.3D, 0.18D, 0.01D);
        if (tick % 4 == 0) {
            this.world.playSound(null, this.posX, this.posY, this.posZ,
                SoundEvents.BLOCK_ANVIL_HIT, SoundCategory.HOSTILE, 0.6F, 1.5F);
        }
    }

    // =====================================================================
    // 近战
    // =====================================================================

    private void doMeleeHit() {
        Vec3d fwd = this.horizontalLook();
        this.world.playSound(null, this.posX, this.posY, this.posZ,
            SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, SoundCategory.HOSTILE, 1.0F, 0.65F);

        List<EntityPlayer> players = this.world.getEntitiesWithinAABB(EntityPlayer.class,
            this.getEntityBoundingBox().grow(1.6D, 1.2D, 1.6D));
        for (EntityPlayer player : players) {
            if (player.capabilities.disableDamage || player.isSpectator()) {
                continue;
            }
            double dx = player.posX - this.posX;
            double dz = player.posZ - this.posZ;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > MELEE_RANGE) {
                continue;
            }
            double dot = dist < 0.05D ? 1.0D : (dx * fwd.x + dz * fwd.z) / dist;
            if (dot < MELEE_ARC_DOT) {
                continue;
            }
            this.hitTarget(player, MELEE_DAMAGE, 0.45F, 0.2D);
        }
    }

    // =====================================================================
    // 通用：命中反馈 / 朝向 / 粒子
    // =====================================================================

    /** 造成伤害 + 击退 + 暴击粒子（命中反馈）。返回是否真的打中。 */
    private boolean hitTarget(EntityLivingBase target, float damage, float knockback, double launchUp) {
        boolean damaged = target.attackEntityFrom(DamageSource.causeMobDamage(this), damage);
        if (!damaged) {
            return false;
        }
        double dx = target.posX - this.posX;
        double dz = target.posZ - this.posZ;
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1.0E-4D) {
            dx = 0.0D;
            dz = 1.0D;
            len = 1.0D;
        }
        target.knockBack(this, knockback, dx / len, dz / len);
        if (launchUp > 0.0D) {
            target.motionY = Math.max(target.motionY, launchUp);
        }
        this.spawn(EnumParticleTypes.CRIT, target.posX, target.posY + target.height * 0.6D, target.posZ,
            10, 0.3D, 0.35D, 0.3D, 0.12D);
        this.spawn(EnumParticleTypes.CRIT_MAGIC, target.posX, target.posY + target.height * 0.6D, target.posZ,
            4, 0.25D, 0.3D, 0.25D, 0.1D);
        return true;
    }

    public void faceTarget(EntityLivingBase target) {
        if (target == null) {
            return;
        }
        double dx = target.posX - this.posX;
        double dz = target.posZ - this.posZ;
        if (dx * dx + dz * dz < 1.0E-4D) {
            return;
        }
        float yaw = (float) (MathHelper.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        this.rotationYaw = yaw;
        this.rotationYawHead = yaw;
        this.renderYawOffset = yaw;
    }

    private void faceDirection(Vec3d dir) {
        if (dir.x == 0.0D && dir.z == 0.0D) {
            return;
        }
        float yaw = (float) (MathHelper.atan2(dir.z, dir.x) * (180.0D / Math.PI)) - 90.0F;
        this.rotationYaw = yaw;
        this.rotationYawHead = yaw;
        this.renderYawOffset = yaw;
    }

    private Vec3d horizontalLook() {
        float yaw = this.rotationYaw * 0.017453292F;
        return new Vec3d(-MathHelper.sin(yaw), 0.0D, MathHelper.cos(yaw));
    }

    private boolean hasLineOfSight(EntityLivingBase target) {
        if (target == null) {
            return false;
        }
        Vec3d from = new Vec3d(this.posX, this.posY + 2.0D, this.posZ);
        Vec3d to = new Vec3d(target.posX, target.posY + 1.0D, target.posZ);
        return this.world.rayTraceBlocks(from, to, false, true, false) == null;
    }

    private void spawn(EnumParticleTypes type, double x, double y, double z,
                       int count, double dx, double dy, double dz, double speed) {
        if (this.world instanceof WorldServer) {
            ((WorldServer) this.world).spawnParticle(type, x, y, z, count, dx, dy, dz, speed);
        }
    }

    // =====================================================================
    // 声音 / 生成
    // =====================================================================

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_SKELETON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SoundEvents.ENTITY_SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_SKELETON_DEATH;
    }

    @Override
    protected float getSoundPitch() {
        return 0.65F;
    }

    @Override
    protected float getSoundVolume() {
        return 1.2F;
    }

    @Override
    public boolean getCanSpawnHere() {
        // 目前只通过调试命令生成，不参与自然刷怪
        return false;
    }
}
