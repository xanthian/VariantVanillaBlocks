package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CartographyTableBlock;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class CartographyTables {

    /** Registered variants, keyed by wood name. */
    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();

    public static final RegistryObject<Block> ACACIA_CARTOGRAPHY_TABLE = register("acacia");
    public static final RegistryObject<Block> BAMBOO_CARTOGRAPHY_TABLE = register("bamboo");
    public static final RegistryObject<Block> BIRCH_CARTOGRAPHY_TABLE = register("birch");
    public static final RegistryObject<Block> CHERRY_CARTOGRAPHY_TABLE = register("cherry");
    public static final RegistryObject<Block> CRIMSON_CARTOGRAPHY_TABLE = register("crimson");
    // Vanilla Cartography Table is made from Dark Oak
    public static final RegistryObject<Block> JUNGLE_CARTOGRAPHY_TABLE = register("jungle");
    public static final RegistryObject<Block> MANGROVE_CARTOGRAPHY_TABLE = register("mangrove");
    public static final RegistryObject<Block> OAK_CARTOGRAPHY_TABLE = register("oak");
    public static final RegistryObject<Block> SPRUCE_CARTOGRAPHY_TABLE = register("spruce");
    public static final RegistryObject<Block> WARPED_CARTOGRAPHY_TABLE = register("warped");

    private CartographyTables() {
    }

    private static RegistryObject<Block> register(String wood) {
        return BlockRegistration.register(VARIANTS, wood, "cartography_table", 300,
                () -> new CartographyTableBlock(BlockRegistration.properties(Blocks.CARTOGRAPHY_TABLE, wood)));
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }
}
