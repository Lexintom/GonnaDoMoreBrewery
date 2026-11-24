package com.lex.handlers;

import com.lex.registries.EffectsRegistry;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.EntityEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.Random;

public class EffectHandler {

    public static void AttackEffects() {
        EntityEvent.LIVING_HURT.register((entity, source, amount) -> {
                    if (entity.level().isClientSide()) return EventResult.pass();
                    if (!(source.getEntity() instanceof LivingEntity attacker)) return EventResult.pass();
                    int chance = new Random().nextInt(10);
                    MobEffect lighthead = EffectsRegistry.LIGHT_HEADED.get();
                    MobEffect confusiontouch = EffectsRegistry.CONFUSION_TOUCH.get();
                    MobEffect confusion = EffectsRegistry.CONFUSION.get();

                    //LightHeaded
                    if (attacker.hasEffect(lighthead)) {
                        int amp = attacker.getEffect(lighthead).getAmplifier();
                        if (1 + amp > chance) {
                            return EventResult.interruptFalse();
                        }
                    }
                    if (entity.hasEffect(lighthead)) {
                        int amp = entity.getEffect(lighthead).getAmplifier();
                        if (1 + amp > chance) {
                            return EventResult.interruptFalse();
                        }
                    }

                    MobEffectInstance touch = attacker.getEffect(confusiontouch);
                    if (touch != null) {
                        int duration = 20 * 15 * (1 + touch.getAmplifier());
                        entity.addEffect(new MobEffectInstance(confusion, duration));
                    }

                    return EventResult.pass();
                }
        );
    }


    public static void init() {
        AttackEffects();
    }
}
