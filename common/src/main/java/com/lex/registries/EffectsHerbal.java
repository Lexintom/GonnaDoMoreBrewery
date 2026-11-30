package com.lex.registries;

import com.lex.MoreBrewery;
import com.lex.effect.herbal.Photosynthesis;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;

public class EffectsHerbal {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(MoreBrewery.MODID, Registries.MOB_EFFECT);

    public static final RegistrySupplier<MobEffect> PHOTOSYNTHESIS = EFFECTS.register("photosynthesis", Photosynthesis::new);

    public static void init() {
        EFFECTS.register();
    }

}
