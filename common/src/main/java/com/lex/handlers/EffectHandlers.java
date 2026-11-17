package com.lex.handlers;

import com.lex.registries.EffectsRegistries;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.EntityEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;

import java.util.Random;

public class EffectHandlers {


    public static void lightHeaded() {

        EntityEvent.LIVING_HURT.register((entity, source, amount) -> {
                    if (entity.hasEffect(EffectsRegistries.LIGHTHEAD.get())) {
                        int amp = entity.getEffect(EffectsRegistries.LIGHTHEAD.get()).getAmplifier();
                        int rand = new Random().nextInt(10);
                        if (1 + amp > rand) {
                            entity.playSound(SoundEvents.FIRECHARGE_USE);
                            return EventResult.interruptFalse();
                        }
                    }
                    if (
                            source.getEntity() instanceof LivingEntity living && living.hasEffect(EffectsRegistries.LIGHTHEAD.get())
                    ) {
                        int amp = living.getEffect(EffectsRegistries.LIGHTHEAD.get()).getAmplifier();
                        int rand = new Random().nextInt(10);
                        if (1 + amp > rand) {
                            entity.playSound(SoundEvents.GENERIC_EXTINGUISH_FIRE);
                            return EventResult.interruptFalse();
                        }
                    }
                    return EventResult.pass();
                }

        );


    }

    public static void init() {
        lightHeaded();
    }
}
