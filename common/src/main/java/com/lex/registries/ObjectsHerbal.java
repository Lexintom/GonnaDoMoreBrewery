package com.lex.registries;

import com.lex.MoreBrewery;
import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.Registrar;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.satisfy.herbalbrews.core.blocks.TeaCupBlock;
import net.satisfy.herbalbrews.core.items.DrinkBlockItem;

public class ObjectsHerbal {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(MoreBrewery.MODID, Registries.ITEM);
    public static final Registrar<Item> ITEM_REGISTRAR = ITEMS.getRegistrar();

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(MoreBrewery.MODID, Registries.BLOCK);
    public static final Registrar<Block> BLOCK_REGISTRAR = BLOCKS.getRegistrar();


    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(MoreBrewery.MODID, Registries.CREATIVE_MODE_TAB);

    public static final RegistrySupplier<CreativeModeTab> DRINKS_TAB = TABS.register("teas", () ->
            CreativeTabRegistry.create(Component.translatableWithFallback("itemGroup." + MoreBrewery.MODID + ".teas", "More HerbalBrews"),
                    () -> new ItemStack(ObjectsHerbal.TEMPLATE_TEA.get())));

    public static final RegistrySupplier<Block> TEMPLATE_TEA = registerTea("template_tea");

    public static final RegistrySupplier<Block> FLOWERY_TEA = registerTea("flowery_tea");

    public static RegistrySupplier<Block> registerTea(String name) {
        RegistrySupplier<Block> toReturn = BLOCKS.register(name, () -> new TeaCupBlock(BlockBehaviour.Properties.copy(Blocks.GLASS).noOcclusion().instabreak()));
        ITEMS.register(name, () -> new DrinkBlockItem(toReturn.get(), new Item.Properties().arch$tab(DRINKS_TAB).food(new FoodProperties.Builder().nutrition(Foods.SWEET_BERRIES.getNutrition()).saturationMod(Foods.SWEET_BERRIES.getSaturationModifier()).alwaysEat().build())));
        return toReturn;
    }

    public static void init(){
        ITEMS.register();
        BLOCKS.register();
        TABS.register();
    }
}
