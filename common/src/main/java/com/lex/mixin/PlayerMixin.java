package com.lex.mixin;

import com.lex.alcohol.AlcoholRules;
import dev.architectury.networking.NetworkManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.satisfy.brewery.core.effect.alcohol.AlcoholLevel;
import net.satisfy.brewery.core.effect.alcohol.AlcoholManager;
import net.satisfy.brewery.core.effect.alcohol.AlcoholPlayer;
import net.satisfy.brewery.core.network.BreweryNetworking;
import net.satisfy.brewery.core.registry.MobEffectRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Unique private int morebrewery$soberTicks;
    @Unique private int morebrewery$metabolized;

    @Inject(method = "tick", at = @At("TAIL"))
    private void morebrewery$tickAlcohol(CallbackInfo ci) {
        if (!((Object) this instanceof ServerPlayer player) || !player.isAlive()) return;
        AlcoholPlayer access = (AlcoholPlayer) player;
        AlcoholLevel level = access.brewery$getAlcohol();
        int tolerance = AlcoholRules.tolerance(level.getImmunity());
        int alcohol = Math.max(0, Math.min(tolerance, level.getDrunkenness()));
        if (alcohol != level.getDrunkenness() || tolerance != level.getImmunity()) {
            level = new AlcoholLevel(alcohol, tolerance);
            access.brewery$setAlcohol(level);
        }
        if (alcohol > 0) {
            if (++morebrewery$soberTicks >= AlcoholRules.SOBER_TICKS) {
                morebrewery$soberTicks = 0;
                level.sober();
                morebrewery$metabolized = Math.min(AlcoholRules.LEVELS_PER_TOLERANCE,
                        morebrewery$metabolized + 1);
                // Apply gains only once sober, so drinking cannot raise its own limit.
                if (level.isSober() && morebrewery$metabolized >= AlcoholRules.LEVELS_PER_TOLERANCE) {
                    level.gainImmunity();
                    morebrewery$metabolized = 0;
                }
            }
        } else {
            morebrewery$soberTicks = 0;
        }

        MobEffect drunk = MobEffectRegistry.DRUNK.get();
        MobEffectInstance current = player.getEffect(drunk);
        if (level.isSober()) {
            if (current != null) player.removeEffect(drunk);
        } else {
            int amplifier = level.getDrunkenness() - 1;
            if (current == null || current.getAmplifier() != amplifier || current.getDuration() <= 20) {
                // Removing first permits a lower amplifier immediately (no hidden stronger effect).
                if (current != null) player.removeEffect(drunk);
                player.addEffect(new MobEffectInstance(drunk, 40, amplifier, false, level.isDrunk()));
            }
        }
        if (player.tickCount % 20 == 0) {
            AlcoholManager.syncAlcohol(player, level);
            // Also repairs visuals after milk, reconnecting or crossing the tolerance threshold.
            FriendlyByteBuf buf = BreweryNetworking.createPacketBuf();
            buf.writeBoolean(level.isDrunk());
            NetworkManager.sendToPlayer(player, BreweryNetworking.DRUNK_EFFECT_S2C_ID, buf);
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void morebrewery$saveAlcohol(CompoundTag tag, CallbackInfo ci) {
        tag.putInt("morebrewery.sober_ticks", morebrewery$soberTicks);
        tag.putInt("morebrewery.metabolized", morebrewery$metabolized);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void morebrewery$loadAlcohol(CompoundTag tag, CallbackInfo ci) {
        morebrewery$soberTicks = Math.max(0, Math.min(AlcoholRules.SOBER_TICKS - 1,
                tag.getInt("morebrewery.sober_ticks")));
        morebrewery$metabolized = Math.max(0, Math.min(AlcoholRules.LEVELS_PER_TOLERANCE,
                tag.getInt("morebrewery.metabolized")));
    }
}
