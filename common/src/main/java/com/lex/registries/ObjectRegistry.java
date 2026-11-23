package com.lex.registries;

import com.lex.MoreBrewery;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.Registrar;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.Registry;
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

public class ObjectRegistry {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(MoreBrewery.MODID, Registries.ITEM);
    public static final Registrar<Item> ITEM_REGISTRAR = ITEMS.getRegistrar();
    public static final RegistrySupplier<Item> EXAMPLE = ITEMS.register("example_item", () -> new Item(new Item.Properties()));

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(MoreBrewery.MODID, Registries.BLOCK);
    public static final Registrar<Block> BLOCK_REGISTRAR = BLOCKS.getRegistrar();
    public static final RegistrySupplier<Block> EXAMPLE_BLOCK = BLOCKS.register("example_block", () -> new Block(BlockBehaviour.Properties.copy(Blocks.GLASS)));

    public static RegistrySupplier<Block> registerBeer(String name, Supplier<Block> block, RegistrySupplier<MobEffect> effect) {
    RegistrySupplier<Block> toReturn = BLOCKS.register(name, () -> new BeverageBlock(BlockBehaviour.Properties.copy(Blocks.GLASS).instabreak().noOcclusion(), 1));
    ITEMS.register(name, () -> new DrinkBlockItem(effect.get(), 600, block.get(), new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationMod(1).alwaysEat().build())));
    return toReturn;
    };
    public static void init() {
        ITEMS.register();
        BLOCKS.register();
    }
}
