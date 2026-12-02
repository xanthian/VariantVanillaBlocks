package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.*;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FletchingTableBlock;
import net.minecraft.block.MapColor;
import net.minecraft.util.Identifier;

public final class FletchingTables {
    private FletchingTables() { }

    public static final FletchingTableBlock ACACIA_FLETCHING_TABLE = new FletchingTableBlock(AbstractBlock.Settings.copy(Blocks.FLETCHING_TABLE));
    public static final FletchingTableBlock BAMBOO_FLETCHING_TABLE = new FletchingTableBlock(AbstractBlock.Settings.copy(Blocks.FLETCHING_TABLE));
    // Vanilla Fletching Table is made from Birch
    public static final FletchingTableBlock CHERRY_FLETCHING_TABLE = new FletchingTableBlock(AbstractBlock.Settings.copy(Blocks.FLETCHING_TABLE));
    public static final FletchingTableBlock CRIMSON_FLETCHING_TABLE = new FletchingTableBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.FLETCHING_TABLE).mapColor(MapColor.DARK_CRIMSON)));
    public static final FletchingTableBlock DARK_OAK_FLETCHING_TABLE = new FletchingTableBlock(AbstractBlock.Settings.copy(Blocks.FLETCHING_TABLE));
    public static final FletchingTableBlock JUNGLE_FLETCHING_TABLE = new FletchingTableBlock(AbstractBlock.Settings.copy(Blocks.FLETCHING_TABLE));
    public static final FletchingTableBlock MANGROVE_FLETCHING_TABLE = new FletchingTableBlock(AbstractBlock.Settings.copy(Blocks.FLETCHING_TABLE));
    public static final FletchingTableBlock OAK_FLETCHING_TABLE = new FletchingTableBlock(AbstractBlock.Settings.copy(Blocks.FLETCHING_TABLE));
    public static final FletchingTableBlock SPRUCE_FLETCHING_TABLE = new FletchingTableBlock(AbstractBlock.Settings.copy(Blocks.FLETCHING_TABLE));
    public static final FletchingTableBlock WARPED_FLETCHING_TABLE = new FletchingTableBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.FLETCHING_TABLE).mapColor(MapColor.DARK_AQUA)));
    public static final Map<Identifier, Block> MOD_FLETCHING_TABLES = new LinkedHashMap<>();

    public static void registerVanillaTables() {
        registerBlock("acacia_fletching_table", ACACIA_FLETCHING_TABLE);
        registerBlock("bamboo_fletching_table", BAMBOO_FLETCHING_TABLE);
        registerBlock("cherry_fletching_table", CHERRY_FLETCHING_TABLE);
        registerBlock("crimson_fletching_table", CRIMSON_FLETCHING_TABLE);
        registerBlock("dark_oak_fletching_table", DARK_OAK_FLETCHING_TABLE);
        registerBlock("jungle_fletching_table", JUNGLE_FLETCHING_TABLE);
        registerBlock("mangrove_fletching_table", MANGROVE_FLETCHING_TABLE);
        registerBlock("oak_fletching_table", OAK_FLETCHING_TABLE);
        registerBlock("spruce_fletching_table", SPRUCE_FLETCHING_TABLE);
        registerBlock("warped_fletching_table", WARPED_FLETCHING_TABLE);
    }

    private static void registerBlock(String name, Block block) {
        BlockRegistration.register(name, block, MOD_FLETCHING_TABLES);
    }
}
