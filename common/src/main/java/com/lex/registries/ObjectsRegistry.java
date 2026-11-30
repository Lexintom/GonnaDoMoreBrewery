package com.lex.registries;

import com.lex.MoreBrewery;
import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.Registrar;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.satisfy.brewery.core.block.BeverageBlock;
import net.satisfy.brewery.core.item.DrinkBlockItem;

import java.util.function.Supplier;

public class ObjectsRegistry {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(MoreBrewery.MODID, Registries.ITEM);
    public static final Registrar<Item> ITEM_REGISTRAR = ITEMS.getRegistrar();

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(MoreBrewery.MODID, Registries.BLOCK);
    public static final Registrar<Block> BLOCK_REGISTRAR = BLOCKS.getRegistrar();


    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(MoreBrewery.MODID, Registries.CREATIVE_MODE_TAB);


    public static final RegistrySupplier<CreativeModeTab> DRINKS_TAB = TABS.register("drinks", () ->
            CreativeTabRegistry.create(Component.translatableWithFallback("itemGroup." + MoreBrewery.MODID + ".drinks", "More Brewery"),
                    () -> new ItemStack(ObjectsRegistry.CACHACA.get())));

    public static final RegistrySupplier<Block> CACHACA = registerBeer("cachaca", EffectsRegistry.LIGHT_HEADED);
    public static final RegistrySupplier<Block> VODKA = registerBeer("vodka", EffectsRegistry.CONFUSION_TOUCH);
    public static final RegistrySupplier<Block> MEAD = registerBeer("mead", EffectsRegistry.FEEDING);
    public static final RegistrySupplier<Block> ETHANOL = registerBeer("alcohol", () -> MobEffects.WITHER);
    public static final RegistrySupplier<Block> GROG = registerBeer("grog", EffectsRegistry.PIRATE_FEAST);
    public static final RegistrySupplier<Block> ALE = registerBeer("golden_ale", EffectsRegistry.HEALING_SPREE);
    public static final RegistrySupplier<Block> MOONSHINE = registerBeer("moonshine", EffectsRegistry.FALL_RESCUE);


    public static RegistrySupplier<Block> registerBeer(String name, Supplier<? extends MobEffect> effect) {
        RegistrySupplier<Block> toReturn = BLOCKS.register(name, () -> new BeverageBlock(BlockBehaviour.Properties.copy(Blocks.GLASS).instabreak().noOcclusion(), 1));
        ITEMS.register(name, () -> new DrinkBlockItem(effect.get(), 600, toReturn.get(), new Item.Properties().arch$tab(DRINKS_TAB).food(new FoodProperties.Builder().nutrition(2).saturationMod(1).alwaysEat().build())));
        return toReturn;
    }

    public static void init() {
        TABS.register();
        BLOCKS.register();
        ITEMS.register();
    }
}


