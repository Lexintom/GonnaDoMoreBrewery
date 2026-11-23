package com.lex;

import com.lex.handlers.EffectHandler;
import com.lex.registries.EffectsRegistry;
import com.lex.registries.ObjectRegistry;

public final class MoreBrewery {
    public static final String MODID = "morebrewery";

    public static void init() {
        ObjectRegistry.init();
        EffectsRegistry.init();
        EffectHandler.init();
    }
}
