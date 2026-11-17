package com.lex.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.satisfy.brewery.core.effect.DrunkEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DrunkEffect.class)
public abstract class DrunkEffectMixin {
    // Sobering and tolerance now belong to the player, not the potion timer.
    @Inject(method = "applyEffectTick", at = @At("HEAD"), cancellable = true)
    private void morebrewery$managedAlcohol(LivingEntity entity, int amplifier, CallbackInfo ci) {
        if (entity instanceof Player) ci.cancel();
    }
}
