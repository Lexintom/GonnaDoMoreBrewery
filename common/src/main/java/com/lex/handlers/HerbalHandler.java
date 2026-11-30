package com.lex.handlers;

import com.lex.registries.EffectsHerbal;
import com.lex.registries.ObjectsHerbal;
import com.lex.registries.SoundRegistry;
import dev.architectury.event.events.common.TickEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class HerbalHandler {
    public static void onTeaCrafted(Player player, ItemStack result) {
        if (!(player.level() instanceof ServerLevel level)) return;
        if (!result.is(ObjectsHerbal.FLOWERY_TEA.get().asItem())) return;
        if (level.random.nextInt(100) != 0) return;

        result.setHoverName(Component.literal("Flowery's Flesh"));

        level.playSound(
                null,
                player.blockPosition(),
                SoundRegistry.FLOWERY_FLESH.get(),
                SoundSource.PLAYERS,
                1.0F,
                1.0F
        );
    }

    public static void Photosynthesis() {
        TickEvent.PLAYER_POST.register(player -> {
            Level level = player.level();
            if (level.isClientSide() || player.tickCount % 40 != 0) return;

            var efeito = player.getEffect(EffectsHerbal.PHOTOSYNTHESIS.get());
            if (efeito == null || !level.isDay()) return;
            if (!level.canSeeSky(player.blockPosition())) return;

            int nivel = efeito.getAmplifier() + 1;
            player.getFoodData().eat(2 * nivel, 1.0F);
        });
    }

    public static void init() {
        Photosynthesis();
    }

}
