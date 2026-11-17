package com.lex.alcohol;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.satisfy.brewery.core.effect.alcohol.AlcoholLevel;
import net.satisfy.brewery.core.effect.alcohol.AlcoholManager;
import net.satisfy.brewery.core.effect.alcohol.AlcoholPlayer;

public final class AlcoholSystem {
    private AlcoholSystem() {}

    public static boolean canDrink(Player player) {
        AlcoholLevel level = ((AlcoholPlayer) player).brewery$getAlcohol();
        return AlcoholRules.canDrink(level.getDrunkenness(), level.getImmunity());
    }

    public static void notifyLimit(Player player) {
        if (!player.level().isClientSide) {
            player.displayClientMessage(Component.translatable("message.morebrewery.alcohol_limit"), true);
        }
    }

    // No effects here: the server player tick derives them from the alcohol level.
    public static void drink(ServerPlayer player) {
        if (!canDrink(player)) return;
        AlcoholLevel level = ((AlcoholPlayer) player).brewery$getAlcohol();
        level.drink(1);
        AlcoholManager.syncAlcohol(player, level);
    }
}
