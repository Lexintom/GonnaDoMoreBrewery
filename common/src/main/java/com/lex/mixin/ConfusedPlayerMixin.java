package com.lex.mixin.client;

import com.lex.registries.EffectsRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class ConfusedPlayerMixin {

    @Unique
    private int morebrewery$normalTicks;

    @Unique
    private int morebrewery$invertedTicks;

    @Inject(method = "tick", at = @At("TAIL"))
    private void morebrewery$invertMovement(
            boolean slowDown, float slowDownFactor, CallbackInfo ci
    ) {
        LocalPlayer player = Minecraft.getInstance().player;

        if (player == null || !player.hasEffect(EffectsRegistry.CONFUSION.get())) {
            morebrewery$normalTicks = 0;
            morebrewery$invertedTicks = 0;
            return;
        }

        if (morebrewery$invertedTicks == 0) {
            if (morebrewery$normalTicks == 0) {
                morebrewery$normalTicks = 40 + player.getRandom().nextInt(81);
            }

            morebrewery$normalTicks--;
            if (morebrewery$normalTicks == 0) {
                morebrewery$invertedTicks = 60;
            }
            return;
        }

        morebrewery$invertedTicks--;

        Input input = (Input) (Object) this;
        input.forwardImpulse = -input.forwardImpulse;
        input.leftImpulse = -input.leftImpulse;

        boolean up = input.up;
        input.up = input.down;
        input.down = up;

        boolean left = input.left;
        input.left = input.right;
        input.right = left;
    }
}