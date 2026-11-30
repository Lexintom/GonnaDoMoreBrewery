package com.lex.registries;

import com.lex.MoreBrewery;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class SoundRegistry {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(MoreBrewery.MODID, Registries.SOUND_EVENT);

    public static final RegistrySupplier<SoundEvent> FLOWERY_FLESH =
            SOUNDS.register("flowery_flesh", () ->
                    SoundEvent.createVariableRangeEvent(
                            new ResourceLocation(MoreBrewery.MODID, "flowery_flesh")
                    )
            );
}