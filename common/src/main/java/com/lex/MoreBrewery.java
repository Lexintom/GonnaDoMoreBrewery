package com.lex;

import com.lex.handlers.EffectHandlers;
import com.lex.registries.EffectsRegistries;
import com.lex.registries.ObjectRegistries;

public final class MoreBrewery {
    public static final String MODID = "morebrewery";

    public static void init() {
        EffectsRegistries.init();
        ObjectRegistries.init();
        EffectHandlers.init();
    }
}
