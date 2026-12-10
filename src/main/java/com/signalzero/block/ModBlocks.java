package com.signalzero.block;

import com.signalzero.SignalZeroMod;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModBlocks {
    public static final Block BASE_GENERATOR = registerBlock("base_generator",
            new GeneratorBlock(AbstractBlock.Settings.copy(Blocks.IRON_BLOCK).strength(4.0f).luminance(state -> 12)));

    public static final Block CRACKING_BOILER = registerBlock("cracking_boiler",
            new CrackingBoilerBlock(AbstractBlock.Settings.copy(Blocks.BLAST_FURNACE).strength(3.5f)));

    public static final Block FUEL_PUDDLE = registerBlock("fuel_puddle",
            new FuelPuddleBlock(AbstractBlock.Settings.copy(Blocks.BLACK_CARPET).noCollision().breakInstantly()));

    public static final Block DISH_TERMINAL = registerBlock("dish_terminal",
            new DishTerminalBlock(AbstractBlock.Settings.copy(Blocks.NETHERITE_BLOCK).strength(-1.0f, 3600000.0f).luminance(state -> 10)));

    public static final Block MAIN_SERVER = registerBlock("main_server",
            new MainServerBlock(AbstractBlock.Settings.copy(Blocks.OBSIDIAN).strength(-1.0f, 3600000.0f).luminance(state -> 14)));

    private static Block registerBlock(String name, Block block) {
        Registry.register(Registries.ITEM, Identifier.of(SignalZeroMod.MOD_ID, name), new BlockItem(block, new Item.Settings()));
        return Registry.register(Registries.BLOCK, Identifier.of(SignalZeroMod.MOD_ID, name), block);
    }

    public static void registerModBlocks() {
        SignalZeroMod.LOGGER.info("Регистрация оборудования базы Сигнал-0...");
    }
}
