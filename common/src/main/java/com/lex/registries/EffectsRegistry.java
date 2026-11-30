package com.lex.registries;

import com.lex.MoreBrewery;
import com.lex.effect.brewery.*;
import com.lex.effect.brewery.hurt.Confusion;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class EffectsRegistry {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(MoreBrewery.MODID, Registries.MOB_EFFECT);
    public static final RegistrySupplier<MobEffect> TEMPLATE = EFFECTS.register("template", () -> new ExampleEffect(MobEffectCategory.NEUTRAL, 0xFFFFFF));
    public static final RegistrySupplier<MobEffect> LIGHT_HEADED = EFFECTS.register("lightheaded", LightHeaded::new);
    public static final RegistrySupplier<MobEffect> CONFUSION_TOUCH = EFFECTS.register("confusion_touch", ConfusionTouch::new);
    public static final RegistrySupplier<MobEffect> CONFUSION = EFFECTS.register("confusion", Confusion::new);
    public static final RegistrySupplier<MobEffect> FEEDING = EFFECTS.register("feeding", FeedingEffect::new);
    public static final RegistrySupplier<MobEffect> PIRATE_FEAST = EFFECTS.register("feast", PirateFeast::new);
    public static final RegistrySupplier<MobEffect> HEALING_SPREE = EFFECTS.register("healing", HealingSpree::new);
    public static final RegistrySupplier<MobEffect> FALL_RESCUE = EFFECTS.register("fall_rescue", FallRescue::new);
    public static void init() {
        EFFECTS.register();
    }
}
