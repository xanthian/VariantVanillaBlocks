package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ChiseledBookshelves {

    /** Registered variants, keyed by wood name. */
    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();

    public static final RegistryObject<Block> ACACIA_CHISELED_BOOKSHELF = register("acacia");
    public static final RegistryObject<Block> BAMBOO_CHISELED_BOOKSHELF = register("bamboo");
    public static final RegistryObject<Block> BIRCH_CHISELED_BOOKSHELF = register("birch");
    public static final RegistryObject<Block> CHERRY_CHISELED_BOOKSHELF = register("cherry");
    public static final RegistryObject<Block> CRIMSON_CHISELED_BOOKSHELF = register("crimson");
    public static final RegistryObject<Block> DARK_OAK_CHISELED_BOOKSHELF = register("dark_oak");
    public static final RegistryObject<Block> JUNGLE_CHISELED_BOOKSHELF = register("jungle");
    public static final RegistryObject<Block> MANGROVE_CHISELED_BOOKSHELF = register("mangrove");
    // Vanilla Chiseled Bookshelf is made from Oak
    public static final RegistryObject<Block> SPRUCE_CHISELED_BOOKSHELF = register("spruce");
    public static final RegistryObject<Block> WARPED_CHISELED_BOOKSHELF = register("warped");

    private ChiseledBookshelves() {
    }

    private static RegistryObject<Block> register(String wood) {
        return BlockRegistration.register(VARIANTS, wood, "chiseled_bookshelf", 300,
                () -> new ChiseledBookShelfBlock(BlockRegistration.properties(Blocks.CHISELED_BOOKSHELF, wood)));
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }
}
