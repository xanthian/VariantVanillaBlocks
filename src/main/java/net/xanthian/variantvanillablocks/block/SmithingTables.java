package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.*;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.SmithingTableBlock;
import net.minecraft.util.Identifier;

public final class SmithingTables {
    private SmithingTables() { }

    public static final SmithingTableBlock ACACIA_SMITHING_TABLE = new SmithingTableBlock(AbstractBlock.Settings.copy(Blocks.SMITHING_TABLE));
    public static final SmithingTableBlock BAMBOO_SMITHING_TABLE = new SmithingTableBlock(AbstractBlock.Settings.copy(Blocks.SMITHING_TABLE));
    public static final SmithingTableBlock BIRCH_SMITHING_TABLE = new SmithingTableBlock(AbstractBlock.Settings.copy(Blocks.SMITHING_TABLE));
    public static final SmithingTableBlock CHERRY_SMITHING_TABLE = new SmithingTableBlock(AbstractBlock.Settings.copy(Blocks.SMITHING_TABLE));
    public static final SmithingTableBlock CRIMSON_SMITHING_TABLE = new SmithingTableBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.SMITHING_TABLE).mapColor(MapColor.DARK_CRIMSON)));
    public static final SmithingTableBlock DARK_OAK_SMITHING_TABLE = new SmithingTableBlock(AbstractBlock.Settings.copy(Blocks.SMITHING_TABLE));
    public static final SmithingTableBlock JUNGLE_SMITHING_TABLE = new SmithingTableBlock(AbstractBlock.Settings.copy(Blocks.SMITHING_TABLE));
    // Vanilla Smithing Table block is made from Mangrove
    public static final SmithingTableBlock OAK_SMITHING_TABLE = new SmithingTableBlock(AbstractBlock.Settings.copy(Blocks.SMITHING_TABLE));
    public static final SmithingTableBlock SPRUCE_SMITHING_TABLE = new SmithingTableBlock(AbstractBlock.Settings.copy(Blocks.SMITHING_TABLE));
    public static final SmithingTableBlock WARPED_SMITHING_TABLE = new SmithingTableBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.SMITHING_TABLE).mapColor(MapColor.DARK_AQUA)));
    public static final Map<Identifier, Block> MOD_SMITHING_TABLES = new LinkedHashMap<>();

    public static void registerVanillaSmithingTables() {
        registerBlock("acacia_smithing_table", ACACIA_SMITHING_TABLE);
        registerBlock("bamboo_smithing_table", BAMBOO_SMITHING_TABLE);
        registerBlock("birch_smithing_table", BIRCH_SMITHING_TABLE);
        registerBlock("cherry_smithing_table", CHERRY_SMITHING_TABLE);
        registerBlock("crimson_smithing_table", CRIMSON_SMITHING_TABLE);
        registerBlock("dark_oak_smithing_table", DARK_OAK_SMITHING_TABLE);
        registerBlock("jungle_smithing_table", JUNGLE_SMITHING_TABLE);
        registerBlock("oak_smithing_table", OAK_SMITHING_TABLE);
        registerBlock("spruce_smithing_table", SPRUCE_SMITHING_TABLE);
        registerBlock("warped_smithing_table", WARPED_SMITHING_TABLE);
    }

    private static void registerBlock(String name, Block block) {
        BlockRegistration.register(name, block, MOD_SMITHING_TABLES);
    }
}
