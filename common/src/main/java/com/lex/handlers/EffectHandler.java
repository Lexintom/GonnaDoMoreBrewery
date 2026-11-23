package com.lex.handlers;

import com.lex.registries.EffectsRegistry;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.EntityEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;

import java.util.Random;

public class EffectHandler {

    public static void LightHeaded() {
        EntityEvent.LIVING_HURT.register((entity, source, amount) -> {
                    LivingEntity attacker = (LivingEntity) source.getEntity();
                    MobEffect effect = EffectsRegistry.LIGHT_HEADED.get();
                    int chance = new Random().nextInt(10);
                    if (attacker.hasEffect(effect)) {
                        int amp = attacker.getEffect(effect).getAmplifier();
                        if (1 + amp > chance) {
                            return EventResult.interruptFalse();
                        }
                    }
                    if (entity.hasEffect(effect)){
                        int amp = entity.getEffect(effect).getAmplifier();
                        if (1+amp > chance){
                            return EventResult.interruptFalse();
                        }
                    }
                    return EventResult.pass();
                }
        );
    }
    public static void init() {
        LightHeaded();
    }
}
