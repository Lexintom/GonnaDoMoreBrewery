package com.lex.mixin;

import com.lex.registries.EffectsRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Mob.class)
public abstract class ConfusedMobMixin {

    @Unique
    private int morebrewery$ticksUntilRetarget;

    @Inject(method = "serverAiStep", at = @At("TAIL"))
    private void morebrewery$updateConfusion(CallbackInfo ci) {
        Mob mob = (Mob) (Object) this;

        if (!mob.hasEffect(EffectsRegistry.CONFUSION.get())) {
            morebrewery$ticksUntilRetarget = 0;
            return;
        }

        if (morebrewery$ticksUntilRetarget > 0) {
            morebrewery$ticksUntilRetarget--;
            return;
        }

        morebrewery$ticksUntilRetarget = 20 * 15 - 1;

        List<LivingEntity> targets = mob.level().getEntitiesOfClass(
                LivingEntity.class,
                mob.getBoundingBox().inflate(16),
                target -> target != mob
                        && target != mob.getTarget()
                        && target.isAlive()
                        && mob.distanceToSqr(target) <= 16 * 16
                        && !mob.isAlliedTo(target)
                        && mob.canAttack(target)
        );

        if (targets.isEmpty()) return;

        LivingEntity target = targets.get(mob.getRandom().nextInt(targets.size()));
        mob.setTarget(target);

        Brain<?> brain = mob.getBrain();
        if (brain.checkMemory(MemoryModuleType.ATTACK_TARGET, MemoryStatus.REGISTERED)) {
            brain.setMemory(MemoryModuleType.ATTACK_TARGET, target);
        }
    }
}