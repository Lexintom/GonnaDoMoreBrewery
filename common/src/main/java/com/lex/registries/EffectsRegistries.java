package com.lex.registries;

import com.lex.MoreBrewery;
import com.lex.effect.LightHeadedEffect;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;

public class EffectsRegistries {

    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(MoreBrewery.MODID, Registries.MOB_EFFECT);

    public static final RegistrySupplier<MobEffect> LIGHTHEAD = EFFECTS.register("light_headed", LightHeadedEffect::new);
    public static void init() {
        EFFECTS.register();
    }
}
