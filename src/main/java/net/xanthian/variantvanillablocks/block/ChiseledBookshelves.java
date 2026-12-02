package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.*;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChiseledBookshelfBlock;
import net.minecraft.block.MapColor;
import net.minecraft.util.Identifier;

public final class ChiseledBookshelves {
    private ChiseledBookshelves() { }

    // Vanilla
    public static final ChiseledBookshelfBlock ACACIA_CHISELED_BOOKSHELF = new ChiseledBookshelfBlock(AbstractBlock.Settings.copy(Blocks.CHISELED_BOOKSHELF));
    public static final ChiseledBookshelfBlock BAMBOO_CHISELED_BOOKSHELF = new ChiseledBookshelfBlock(AbstractBlock.Settings.copy(Blocks.CHISELED_BOOKSHELF));
    public static final ChiseledBookshelfBlock BIRCH_CHISELED_BOOKSHELF = new ChiseledBookshelfBlock(AbstractBlock.Settings.copy(Blocks.CHISELED_BOOKSHELF));
    public static final ChiseledBookshelfBlock CHERRY_CHISELED_BOOKSHELF = new ChiseledBookshelfBlock(AbstractBlock.Settings.copy(Blocks.CHISELED_BOOKSHELF));
    public static final ChiseledBookshelfBlock CRIMSON_CHISELED_BOOKSHELF = new ChiseledBookshelfBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.CHISELED_BOOKSHELF).mapColor(MapColor.DARK_CRIMSON)));
    public static final ChiseledBookshelfBlock DARK_OAK_CHISELED_BOOKSHELF = new ChiseledBookshelfBlock(AbstractBlock.Settings.copy(Blocks.CHISELED_BOOKSHELF));
    public static final ChiseledBookshelfBlock JUNGLE_CHISELED_BOOKSHELF = new ChiseledBookshelfBlock(AbstractBlock.Settings.copy(Blocks.CHISELED_BOOKSHELF));
    public static final ChiseledBookshelfBlock MANGROVE_CHISELED_BOOKSHELF = new ChiseledBookshelfBlock(AbstractBlock.Settings.copy(Blocks.CHISELED_BOOKSHELF));
    // Vanilla Chiseled Bookshelf block is made from Oak
    public static final ChiseledBookshelfBlock SPRUCE_CHISELED_BOOKSHELF = new ChiseledBookshelfBlock(AbstractBlock.Settings.copy(Blocks.CHISELED_BOOKSHELF));
    public static final ChiseledBookshelfBlock WARPED_CHISELED_BOOKSHELF = new ChiseledBookshelfBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.CHISELED_BOOKSHELF).mapColor(MapColor.DARK_AQUA)));
    public static final Map<Identifier, Block> MOD_CHISELED_BOOKSHELVES = new LinkedHashMap<>();

    public static void registerVanillaChiseledBookshelves() {
        registerBlock("acacia_chiseled_bookshelf", ACACIA_CHISELED_BOOKSHELF);
        registerBlock("bamboo_chiseled_bookshelf", BAMBOO_CHISELED_BOOKSHELF);
        registerBlock("birch_chiseled_bookshelf", BIRCH_CHISELED_BOOKSHELF);
        registerBlock("cherry_chiseled_bookshelf", CHERRY_CHISELED_BOOKSHELF);
        registerBlock("crimson_chiseled_bookshelf", CRIMSON_CHISELED_BOOKSHELF);
        registerBlock("dark_oak_chiseled_bookshelf", DARK_OAK_CHISELED_BOOKSHELF);
        registerBlock("jungle_chiseled_bookshelf", JUNGLE_CHISELED_BOOKSHELF);
        registerBlock("mangrove_chiseled_bookshelf", MANGROVE_CHISELED_BOOKSHELF);
        registerBlock("spruce_chiseled_bookshelf", SPRUCE_CHISELED_BOOKSHELF);
        registerBlock("warped_chiseled_bookshelf", WARPED_CHISELED_BOOKSHELF);
    }

    private static void registerBlock(String name, Block block) {
        BlockRegistration.register(name, block, MOD_CHISELED_BOOKSHELVES);
    }
}
