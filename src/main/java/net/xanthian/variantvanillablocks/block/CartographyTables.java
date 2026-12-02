package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.*;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CartographyTableBlock;
import net.minecraft.block.MapColor;
import net.minecraft.util.Identifier;

public final class CartographyTables {
    private CartographyTables() { }

    public static final CartographyTableBlock ACACIA_CARTOGRAPHY_TABLE = new CartographyTableBlock(AbstractBlock.Settings.copy(Blocks.CARTOGRAPHY_TABLE));
    public static final CartographyTableBlock BAMBOO_CARTOGRAPHY_TABLE = new CartographyTableBlock(AbstractBlock.Settings.copy(Blocks.CARTOGRAPHY_TABLE));
    public static final CartographyTableBlock BIRCH_CARTOGRAPHY_TABLE = new CartographyTableBlock(AbstractBlock.Settings.copy(Blocks.CARTOGRAPHY_TABLE));
    public static final CartographyTableBlock CHERRY_CARTOGRAPHY_TABLE = new CartographyTableBlock(AbstractBlock.Settings.copy(Blocks.CARTOGRAPHY_TABLE));
    public static final CartographyTableBlock CRIMSON_CARTOGRAPHY_TABLE = new CartographyTableBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.CARTOGRAPHY_TABLE).mapColor(MapColor.DARK_CRIMSON)));
    // Vanilla Cartography Table is Dark Oak
    public static final CartographyTableBlock JUNGLE_CARTOGRAPHY_TABLE = new CartographyTableBlock(AbstractBlock.Settings.copy(Blocks.CARTOGRAPHY_TABLE));
    public static final CartographyTableBlock MANGROVE_CARTOGRAPHY_TABLE = new CartographyTableBlock(AbstractBlock.Settings.copy(Blocks.CARTOGRAPHY_TABLE));
    public static final CartographyTableBlock OAK_CARTOGRAPHY_TABLE = new CartographyTableBlock(AbstractBlock.Settings.copy(Blocks.CARTOGRAPHY_TABLE));
    public static final CartographyTableBlock SPRUCE_CARTOGRAPHY_TABLE = new CartographyTableBlock(AbstractBlock.Settings.copy(Blocks.CARTOGRAPHY_TABLE));
    public static final CartographyTableBlock WARPED_CARTOGRAPHY_TABLE = new CartographyTableBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.CARTOGRAPHY_TABLE).mapColor(MapColor.DARK_AQUA)));
    public static final Map<Identifier, Block> MOD_CARTOGRAPHY_TABLES = new LinkedHashMap<>();

    public static void registerVanillaTables() {
        registerBlock("acacia_cartography_table", ACACIA_CARTOGRAPHY_TABLE);
        registerBlock("bamboo_cartography_table", BAMBOO_CARTOGRAPHY_TABLE);
        registerBlock("birch_cartography_table", BIRCH_CARTOGRAPHY_TABLE);
        registerBlock("cherry_cartography_table", CHERRY_CARTOGRAPHY_TABLE);
        registerBlock("crimson_cartography_table", CRIMSON_CARTOGRAPHY_TABLE);
        registerBlock("jungle_cartography_table", JUNGLE_CARTOGRAPHY_TABLE);
        registerBlock("mangrove_cartography_table", MANGROVE_CARTOGRAPHY_TABLE);
        registerBlock("oak_cartography_table", OAK_CARTOGRAPHY_TABLE);
        registerBlock("spruce_cartography_table", SPRUCE_CARTOGRAPHY_TABLE);
        registerBlock("warped_cartography_table", WARPED_CARTOGRAPHY_TABLE);
    }

    private static void registerBlock(String name, Block block) {
        BlockRegistration.register(name, block, MOD_CARTOGRAPHY_TABLES);
    }
}
