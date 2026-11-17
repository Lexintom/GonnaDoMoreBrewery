package com.lex.mixin;

import com.lex.alcohol.AlcoholSystem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.satisfy.brewery.core.item.DrinkBlockItem;
import net.satisfy.brewery.core.registry.MobEffectRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DrinkBlockItem.class)
public abstract class DrinkBlockItemMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void morebrewery$checkLimit(Level world, Player player, InteractionHand hand,
                                       CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (!AlcoholSystem.canDrink(player)) {
            AlcoholSystem.notifyLimit(player);
            cir.setReturnValue(InteractionResultHolder.fail(player.getItemInHand(hand)));
        }
    }

    // Recheck before the original method consumes food or gives back a mug.
    @Inject(method = "finishUsingItem", at = @At("HEAD"), cancellable = true)
    private void morebrewery$checkFinish(ItemStack stack, Level world, LivingEntity entity,
                                        CallbackInfoReturnable<ItemStack> cir) {
        if (entity instanceof Player player && !AlcoholSystem.canDrink(player)) {
            AlcoholSystem.notifyLimit(player);
            cir.setReturnValue(stack);
        }
    }

    @Redirect(method = "finishUsingItem", at = @At(value = "INVOKE",
            target = "Lnet/satisfy/brewery/core/effect/alcohol/AlcoholManager;drinkAlcohol(Lnet/minecraft/server/level/ServerPlayer;)V",
            remap = false))
    private void morebrewery$addAlcohol(ServerPlayer player) {
        AlcoholSystem.drink(player);
    }

    // Keep the drink's special effect and quality, but never apply DRUNK directly.
    @Redirect(method = "finishUsingItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z"))
    private boolean morebrewery$specialEffect(ServerPlayer player, MobEffectInstance effect) {
        return effect.getEffect() != MobEffectRegistry.DRUNK.get() && player.addEffect(effect);
    }
}
