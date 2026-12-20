package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Bookshelves {

    /** Registered variants, keyed by wood name. */
    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();

    public static final RegistryObject<Block> ACACIA_BOOKSHELF = register("acacia");
    public static final RegistryObject<Block> BAMBOO_BOOKSHELF = register("bamboo");
    public static final RegistryObject<Block> BIRCH_BOOKSHELF = register("birch");
    public static final RegistryObject<Block> CHERRY_BOOKSHELF = register("cherry");
    public static final RegistryObject<Block> CRIMSON_BOOKSHELF = register("crimson");
    public static final RegistryObject<Block> DARK_OAK_BOOKSHELF = register("dark_oak");
    public static final RegistryObject<Block> JUNGLE_BOOKSHELF = register("jungle");
    public static final RegistryObject<Block> MANGROVE_BOOKSHELF = register("mangrove");
    // Vanilla Bookshelf is made from Oak
    public static final RegistryObject<Block> SPRUCE_BOOKSHELF = register("spruce");
    public static final RegistryObject<Block> WARPED_BOOKSHELF = register("warped");

    private Bookshelves() {
    }

    private static RegistryObject<Block> register(String wood) {
        return BlockRegistration.register(VARIANTS, wood, "bookshelf", 300,
                () -> new Block(BlockRegistration.properties(Blocks.BOOKSHELF, wood)));
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }
}
