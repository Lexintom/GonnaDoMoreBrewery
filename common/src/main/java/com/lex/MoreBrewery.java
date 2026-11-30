package com.lex;

import com.lex.handlers.EffectHandler;
import com.lex.handlers.HerbalHandler;
import com.lex.registries.*;
import dev.architectury.platform.Platform;

public final class MoreBrewery {
    public static final String MODID = "morebrewery";

    public static void init() {
        if (Platform.isModLoaded("brewery")) {
            ObjectsRegistry.init();
            EffectsRegistry.init();
            EffectHandler.init();
        }
        if (Platform.isModLoaded("herbalbrews")){
            EffectsHerbal.init();
            ObjectsHerbal.init();
            SoundRegistry.SOUNDS.register();
            HerbalHandler.init();
        }

    }
}
