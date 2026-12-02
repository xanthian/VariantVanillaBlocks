package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.*;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CraftingTableBlock;
import net.minecraft.block.MapColor;
import net.minecraft.util.Identifier;

public final class CraftingTables {
    private CraftingTables() { }

    // Vanilla
    public static final CraftingTableBlock ACACIA_CRAFTING_TABLE = new CraftingTableBlock(AbstractBlock.Settings.copy(Blocks.CRAFTING_TABLE));
    public static final CraftingTableBlock BAMBOO_CRAFTING_TABLE = new CraftingTableBlock(AbstractBlock.Settings.copy(Blocks.CRAFTING_TABLE));
    public static final CraftingTableBlock BIRCH_CRAFTING_TABLE = new CraftingTableBlock(AbstractBlock.Settings.copy(Blocks.CRAFTING_TABLE));
    public static final CraftingTableBlock CHERRY_CRAFTING_TABLE = new CraftingTableBlock(AbstractBlock.Settings.copy(Blocks.CRAFTING_TABLE));
    public static final CraftingTableBlock CRIMSON_CRAFTING_TABLE = new CraftingTableBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.CRAFTING_TABLE).mapColor(MapColor.DARK_CRIMSON)));
    public static final CraftingTableBlock DARK_OAK_CRAFTING_TABLE = new CraftingTableBlock(AbstractBlock.Settings.copy(Blocks.CRAFTING_TABLE));
    public static final CraftingTableBlock JUNGLE_CRAFTING_TABLE = new CraftingTableBlock(AbstractBlock.Settings.copy(Blocks.CRAFTING_TABLE));
    public static final CraftingTableBlock MANGROVE_CRAFTING_TABLE = new CraftingTableBlock(AbstractBlock.Settings.copy(Blocks.CRAFTING_TABLE));
    // Vanilla Crafting Table is made from Oak
    public static final CraftingTableBlock SPRUCE_CRAFTING_TABLE = new CraftingTableBlock(AbstractBlock.Settings.copy(Blocks.CRAFTING_TABLE));
    public static final CraftingTableBlock WARPED_CRAFTING_TABLE = new CraftingTableBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.CRAFTING_TABLE).mapColor(MapColor.DARK_AQUA)));
    public static final Map<Identifier, Block> MOD_CRAFTING_TABLES = new LinkedHashMap<>();

    public static void registerVanillaTables() {
        registerBlock("acacia_crafting_table", ACACIA_CRAFTING_TABLE);
        registerBlock("bamboo_crafting_table", BAMBOO_CRAFTING_TABLE);
        registerBlock("birch_crafting_table", BIRCH_CRAFTING_TABLE);
        registerBlock("cherry_crafting_table", CHERRY_CRAFTING_TABLE);
        registerBlock("crimson_crafting_table", CRIMSON_CRAFTING_TABLE);
        registerBlock("dark_oak_crafting_table", DARK_OAK_CRAFTING_TABLE);
        registerBlock("jungle_crafting_table", JUNGLE_CRAFTING_TABLE);
        registerBlock("mangrove_crafting_table", MANGROVE_CRAFTING_TABLE);
        registerBlock("spruce_crafting_table", SPRUCE_CRAFTING_TABLE);
        registerBlock("warped_crafting_table", WARPED_CRAFTING_TABLE);
    }

    private static void registerBlock(String name, Block block) {
        BlockRegistration.register(name, block, MOD_CRAFTING_TABLES);
    }
}
