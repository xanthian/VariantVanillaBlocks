package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.*;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.Identifier;

public final class Bookshelves {
    private Bookshelves() { }

    public static final Block ACACIA_BOOKSHELF = new Block(AbstractBlock.Settings.copy(Blocks.BOOKSHELF));
    public static final Block BAMBOO_BOOKSHELF = new Block(AbstractBlock.Settings.copy(Blocks.BOOKSHELF));
    public static final Block BIRCH_BOOKSHELF = new Block(AbstractBlock.Settings.copy(Blocks.BOOKSHELF));
    public static final Block CHERRY_BOOKSHELF = new Block(AbstractBlock.Settings.copy(Blocks.BOOKSHELF));
    public static final Block DARK_OAK_BOOKSHELF = new Block(AbstractBlock.Settings.copy(Blocks.BOOKSHELF));
    public static final Block JUNGLE_BOOKSHELF = new Block(AbstractBlock.Settings.copy(Blocks.BOOKSHELF));
    public static final Block MANGROVE_BOOKSHELF = new Block(AbstractBlock.Settings.copy(Blocks.BOOKSHELF));
    // Vanilla Bookshelf is made from Oak
    public static final Block SPRUCE_BOOKSHELF = new Block(AbstractBlock.Settings.copy(Blocks.BOOKSHELF));
    public static final Block WARPED_BOOKSHELF = new Block(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.BOOKSHELF)));
    public static final Block CRIMSON_BOOKSHELF = new Block(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.BOOKSHELF)));
    public static final Map<Identifier, Block> MOD_BOOKSHELVES = new LinkedHashMap<>();

    public static void registerVanillaBookShelves() {
        registerBlock("acacia_bookshelf", ACACIA_BOOKSHELF);
        registerBlock("bamboo_bookshelf", BAMBOO_BOOKSHELF);
        registerBlock("birch_bookshelf", BIRCH_BOOKSHELF);
        registerBlock("cherry_bookshelf", CHERRY_BOOKSHELF);
        registerBlock("dark_oak_bookshelf", DARK_OAK_BOOKSHELF);
        registerBlock("jungle_bookshelf", JUNGLE_BOOKSHELF);
        registerBlock("mangrove_bookshelf", MANGROVE_BOOKSHELF);
        registerBlock("spruce_bookshelf", SPRUCE_BOOKSHELF);
        registerBlock("crimson_bookshelf", CRIMSON_BOOKSHELF);
        registerBlock("warped_bookshelf", WARPED_BOOKSHELF);
    }

    private static void registerBlock(String name, Block block) {
        BlockRegistration.register(name, block, MOD_BOOKSHELVES);
    }
}
