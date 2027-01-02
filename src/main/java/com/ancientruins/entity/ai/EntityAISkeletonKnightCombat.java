package com.ancientruins.entity.ai;

import com.ancientruins.entity.EntitySkeletonKnight;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;

/**
 * 骷髅骑士的战斗 AI：追人 + 选技能。
 *
 * <p>近战、重劈、冲锋的伤害判定和冷却都在 {@link EntitySkeletonKnight} 里，
 * 这里只负责“什么时候起手”：距离近就劈或平砍，距离中等就偶尔冲锋，其余时间追着玩家走。</p>
 */
public class EntityAISkeletonKnightCombat extends EntityAIBase {

    private final EntitySkeletonKnight boss;

    public EntityAISkeletonKnightCombat(EntitySkeletonKnight boss) {
        this.boss = boss;
        this.setMutexBits(3); // 占用移动与视角，避免和闲逛任务打架
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase target = this.boss.getAttackTarget();
        return target != null && target.isEntityAlive();
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.shouldExecute();
    }

    @Override
    public void updateTask() {
        EntityLivingBase target = this.boss.getAttackTarget();
        if (target == null || this.boss.isBusy()) {
            return;
        }

        this.boss.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);
        double dist = this.boss.getDistance(target);

        // 中距离：偶尔冲锋
        if (this.boss.canStartCharge(dist) && this.boss.getRandom().nextInt(7) == 0) {
            this.boss.startCharge(target);
            return;
        }
        // 近距离：偶尔重劈
        if (this.boss.canStartCleave(dist) && this.boss.getRandom().nextInt(6) == 0) {
            this.boss.startCleave();
            return;
        }

        if (dist <= 2.9D) {
            this.boss.getNavigator().clearPath();
            if (this.boss.canStartMelee()) {
                this.boss.faceTarget(target);
                this.boss.startMelee();
            }
            return;
        }

        this.boss.getNavigator().tryMoveToEntityLiving(target, 1.1D);
    }
}
