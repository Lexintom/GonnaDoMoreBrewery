package com.lex.handlers;

import com.lex.registries.EffectsRegistry;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.event.events.common.TickEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class EffectHandler {

    public static void AttackEffects() {
        EntityEvent.LIVING_HURT.register((entity, source, amount) -> {
            if (!(entity.level() instanceof ServerLevel level)) return EventResult.pass();
            if (!(source.getEntity() instanceof LivingEntity attacker)) return EventResult.pass();

            var random = level.getRandom();

            // Light-Headed: mantém o sorteio compartilhado do código original.
            var lightHeaded = EffectsRegistry.LIGHT_HEADED.get();
            var erro = attacker.getEffect(lightHeaded);
            var esquiva = entity.getEffect(lightHeaded);

            if (erro != null || esquiva != null) {
                int sorteio = random.nextInt(10);
                if ((erro != null && sorteio <= erro.getAmplifier())
                        || (esquiva != null && sorteio <= esquiva.getAmplifier())) {
                    return EventResult.interruptFalse();
                }
            }

            // Pirate Feast: nível I = 10%, II = 20%, ... X = 100%.
            var feast = attacker.getEffect(EffectsRegistry.PIRATE_FEAST.get());
            if (feast != null && random.nextInt(10) <= feast.getAmplifier()) {
                if (entity instanceof ServerPlayer player) {
                    droparDoInventario(player, random);
                } else {
                    droparDaTabela(level, entity, attacker, source);
                }
            }

            var touch = attacker.getEffect(EffectsRegistry.CONFUSION_TOUCH.get());
            if (touch != null) {
                int duration = 15 * 20 * (1 + touch.getAmplifier());
                entity.addEffect(new MobEffectInstance(EffectsRegistry.CONFUSION.get(), duration));
            }

            return EventResult.pass();
        });
    }

    private static void droparDoInventario(ServerPlayer player, RandomSource random) {
        Inventory inventario = player.getInventory();
        int ocupados = 0;

        for (ItemStack pilha : inventario.items) {
            if (!pilha.isEmpty()) ocupados++;
        }

        if (ocupados == 0) return;

        // Por exemplo, 0 escolhe o primeiro slot ocupado, 1 escolhe o segundo.
        int escolhido = random.nextInt(ocupados);
        for (int slot = 0; slot < inventario.items.size(); slot++) {
            if (inventario.getItem(slot).isEmpty()) continue;

            if (escolhido == 0) {
                ItemStack item = inventario.removeItem(slot, 1);
                inventario.setChanged();
                player.spawnAtLocation(item);
                return;
            }
            escolhido--;
        }
    }

    private static void droparDaTabela(ServerLevel level, LivingEntity alvo,
                                       LivingEntity atacante, DamageSource source) {
        var contexto = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, alvo)
                .withParameter(LootContextParams.ORIGIN, alvo.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, source)
                .withParameter(LootContextParams.KILLER_ENTITY, atacante)
                .withOptionalParameter(LootContextParams.DIRECT_KILLER_ENTITY, source.getDirectEntity());

        if (atacante instanceof ServerPlayer player) {
            contexto.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player);
            contexto.withLuck(player.getLuck());
        }

        var tabela = level.getServer().getLootData().getLootTable(alvo.getLootTable());
        var drops = tabela.getRandomItems(contexto.create(LootContextParamSets.ENTITY));
        if (drops.isEmpty()) return;

        ItemStack pilha = drops.get(level.getRandom().nextInt(drops.size()));
        alvo.spawnAtLocation(pilha.split(1));
    }

    public static void PlayerTickEffects() {
        TickEvent.PLAYER_POST.register(player -> {
            if (player.level().isClientSide()) return;
            var feeding = player.getEffect(EffectsRegistry.FEEDING.get());
            var healing = player.getEffect(EffectsRegistry.HEALING_SPREE.get());

            //Feeding

            if (feeding != null) {
                int amp = feeding.getAmplifier();
                int ticks = Math.max(1, 100 - 20 * amp);
                if (player.tickCount % ticks == 0) {
                    player.getFoodData().eat(3 * (1 + amp), 2.0F);
                }
            }

            //HealingSpree
            if (healing != null) {
                int amp = healing.getAmplifier();
                int ticks = Math.max(1, 200 - 40 * amp);
                if (player.tickCount % ticks == 0) {
                    player.heal(4);
                }
            }
        });
    }

    public static void init() {
        AttackEffects();
        PlayerTickEffects();
    }
}