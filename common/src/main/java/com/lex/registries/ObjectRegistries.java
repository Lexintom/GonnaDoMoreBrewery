package com.lex.registries;

import com.lex.MoreBrewery;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.satisfy.brewery.core.block.BeverageBlock;
import net.satisfy.brewery.core.item.DrinkBlockItem;

import java.util.function.Supplier;

public class ObjectRegistries {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(MoreBrewery.MODID, Registries.ITEM);

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(MoreBrewery.MODID, Registries.BLOCK);

    public static final RegistrySupplier<Block> CACHACA =
            registerDrink("cachaca", EffectsRegistries.LIGHTHEAD);

    private static RegistrySupplier<Item> registerItem(String name, Supplier<MobEffect> effect, Supplier<Block> block) {
        return ITEMS.register(name, () -> new DrinkBlockItem(
                effect.get(), 600, block.get(),
                new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationMod(1).build())));
    }

    private static RegistrySupplier<Block> registerBlock(String name) {
        return BLOCKS.register(name, () -> new BeverageBlock(
                BlockBehaviour.Properties.copy(Blocks.GLASS).instabreak().noOcclusion(), 1));
    }

    private static RegistrySupplier<Block> registerDrink(String name, Supplier<MobEffect> effect) {
        RegistrySupplier<Block> block = registerBlock(name);
        registerItem(name, effect, block);
        return block;
    }

    public static void init() {
        BLOCKS.register();
        ITEMS.register();
    }
}