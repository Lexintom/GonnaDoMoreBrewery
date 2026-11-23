package com.lex.registries;

import com.lex.MoreBrewery;
import com.lex.effect.ExampleEffect;
import com.lex.effect.LightHeaded;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;

public class EffectsRegistry {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(MoreBrewery.MODID, Registries.MOB_EFFECT);
    public static final RegistrySupplier<MobEffect> EXAMPLE = EFFECTS.register("example_effect", () -> new ExampleEffect(MobEffectCategory.NEUTRAL, MobEffects.BAD_OMEN.getColor()));
    public static final RegistrySupplier<MobEffect> LIGHT_HEADED = EFFECTS.register("lightheaded", LightHeaded::new);
    public static void init() {
        EFFECTS.register();
    };
}
