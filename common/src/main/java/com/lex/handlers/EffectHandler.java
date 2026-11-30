package com.lex.handlers;

import com.lex.registries.EffectsRegistry;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.event.events.common.TickEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

public class EffectHandler {

    private static final Map<ServerPlayer, TerrenoSeguro> ultimoTerrenoSeguro =
            new WeakHashMap<>();

    public static void AttackEffects() {
        EntityEvent.LIVING_HURT.register((entity, source, amount) -> {
            if (!(entity.level() instanceof ServerLevel level)) return EventResult.pass();

            // Lava e void podem causar dano antes do próximo tick do jogador.
            if (entity instanceof ServerPlayer player) {
                boolean danoDeLava = source.is(DamageTypes.LAVA);
                boolean danoDeVoid = source.is(DamageTypes.FELL_OUT_OF_WORLD)
                        && player.getY() < level.getMinBuildHeight();

                if ((danoDeLava || danoDeVoid) && resgatarMoonshine(player)) {
                    return EventResult.interruptFalse();
                }
            }

            if (!(source.getEntity() instanceof LivingEntity attacker)) {
                return EventResult.pass();
            }

            var random = level.getRandom();

            // Light-Headed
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

            // Pirate Feast
            var feast = attacker.getEffect(EffectsRegistry.PIRATE_FEAST.get());

            if (feast != null && random.nextInt(10) <= feast.getAmplifier()) {
                if (entity instanceof ServerPlayer player) {
                    droparDoInventario(player, random);
                } else {
                    droparDaTabela(level, entity, attacker, source);
                }
            }

            // Confusion Touch
            var touch = attacker.getEffect(EffectsRegistry.CONFUSION_TOUCH.get());

            if (touch != null) {
                int duration = 15 * 20 * (1 + touch.getAmplifier());
                entity.addEffect(new MobEffectInstance(EffectsRegistry.CONFUSION.get(), duration));
            }

            return EventResult.pass();
        });
    }

    public static void PlayerTickEffects() {
        TickEvent.PLAYER_POST.register(player -> {
            if (!(player instanceof ServerPlayer serverPlayer)) return;

            tickMoonshine(serverPlayer);

            // Feeding
            var feeding = player.getEffect(EffectsRegistry.FEEDING.get());

            if (feeding != null) {
                int amp = feeding.getAmplifier();
                int ticks = Math.max(1, 100 - 20 * amp);

                if (player.tickCount % ticks == 0) {
                    player.getFoodData().eat(3 * (1 + amp), 2.0F);
                }
            }

            // Healing Spree
            var healing = player.getEffect(EffectsRegistry.HEALING_SPREE.get());

            if (healing != null) {
                int amp = healing.getAmplifier();
                int ticks = Math.max(1, 200 - 40 * amp);

                if (player.tickCount % ticks == 0) {
                    player.heal(4);
                }
            }
        });
    }

    private static void tickMoonshine(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return;

        ServerLevel level = player.serverLevel();
        TerrenoSeguro ultimo = ultimoTerrenoSeguro.get(player);

        if (ultimo != null && ultimo.dimensao() != level.dimension()) {
            ultimoTerrenoSeguro.remove(player);
            ultimo = null;
        }

        if (player.isInLava() || player.getY() < level.getMinBuildHeight()) {
            resgatarMoonshine(player);
            return;
        }

        // Guarda o último chão seguro mesmo se o jogador beber durante a queda.
        if (!player.onGround() || player.isPassenger()) return;

        Vec3 posicao = player.position();
        if (ultimo != null && ultimo.posicao().equals(posicao)) return;

        if (terrenoSeguro(player, posicao)) {
            ultimoTerrenoSeguro.put(player, new TerrenoSeguro(level.dimension(), posicao));
        }
    }

    private static boolean terrenoSeguro(ServerPlayer player, Vec3 posicao) {
        ServerLevel level = player.serverLevel();
        AABB corpo = player.getDimensions(Pose.STANDING).makeBoundingBox(posicao);

        if (posicao.y < level.getMinBuildHeight()
                || !level.getWorldBorder().isWithinBounds(corpo)
                || !level.noCollision(player, corpo)) {
            return false;
        }

        // Usa a colisão sob os pés para aceitar também lajes e escadas.
        AABB apoio = new AABB(
                posicao.x - 0.01, posicao.y - 0.04, posicao.z - 0.01,
                posicao.x + 0.01, posicao.y, posicao.z + 0.01
        );

        if (!level.getBlockCollisions(player, apoio).iterator().hasNext()) return false;

        BlockPos inicio = BlockPos.containing(corpo.minX, corpo.minY - 0.04, corpo.minZ);
        BlockPos fim = BlockPos.containing(corpo.maxX, corpo.maxY, corpo.maxZ);

        // Em terreno seco, a varredura de perigos já cobre toda a caixa do corpo.
        boolean encontrouFluido = false;
        for (BlockPos bloco : BlockPos.betweenClosed(inicio, fim)) {
            var estado = level.getBlockState(bloco);

            encontrouFluido = encontrouFluido || !estado.getFluidState().isEmpty();
            if (estado.is(BlockTags.FIRE)
                    || estado.is(Blocks.MAGMA_BLOCK)
                    || estado.is(Blocks.CACTUS)
                    || estado.is(Blocks.SWEET_BERRY_BUSH)
                    || estado.is(Blocks.WITHER_ROSE)
                    || estado.is(Blocks.POWDER_SNOW)
                    || CampfireBlock.isLitCampfire(estado)) {
                return false;
            }
        }

        return !encontrouFluido || !level.containsAnyLiquid(corpo);
    }

    private static boolean resgatarMoonshine(ServerPlayer player) {
        var efeito = player.getEffect(EffectsRegistry.FALL_RESCUE.get());
        if (efeito == null) return false;

        TerrenoSeguro ultimo = ultimoTerrenoSeguro.get(player);
        if (ultimo == null || ultimo.dimensao() != player.level().dimension()) return false;

        Vec3 destino = ultimo.posicao();

        // Revalida o chão e evita gastar outro nível no mesmo teleporte.
        if (destino.equals(player.position()) || !terrenoSeguro(player, destino)) {
            return false;
        }

        player.stopRiding();
        if (player.isFallFlying()) player.stopFallFlying();

        player.connection.teleport(
                destino.x, destino.y, destino.z,
                player.getYRot(), player.getXRot()
        );

        player.setDeltaMovement(Vec3.ZERO);
        player.connection.send(new ClientboundSetEntityMotionPacket(player));
        player.fallDistance = 0;
        player.clearFire();

        // III vira II, II vira I e o último resgate encerra o efeito.
        player.removeEffect(efeito.getEffect());

        if (efeito.getAmplifier() > 0) {
            player.addEffect(new MobEffectInstance(
                    efeito.getEffect(),
                    efeito.getDuration(),
                    efeito.getAmplifier() - 1,
                    efeito.isAmbient(),
                    efeito.isVisible(),
                    efeito.showIcon()
            ));
        }

        return true;
    }

    private static void droparDoInventario(ServerPlayer player, RandomSource random) {
        Inventory inventario = player.getInventory();
        int ocupados = 0;

        for (ItemStack pilha : inventario.items) {
            if (!pilha.isEmpty()) ocupados++;
        }

        if (ocupados == 0) return;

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

    public static void init() {
        AttackEffects();
        PlayerTickEffects();
    }

    private record TerrenoSeguro(ResourceKey<Level> dimensao, Vec3 posicao) {
    }
}
