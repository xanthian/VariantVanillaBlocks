package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FletchingTableBlock;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class FletchingTables {

    /** Registered variants, keyed by wood name. */
    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();

    public static final RegistryObject<Block> ACACIA_FLETCHING_TABLE = register("acacia");
    public static final RegistryObject<Block> BAMBOO_FLETCHING_TABLE = register("bamboo");
    // Vanilla Fletching Table is made from Birch
    public static final RegistryObject<Block> CHERRY_FLETCHING_TABLE = register("cherry");
    public static final RegistryObject<Block> CRIMSON_FLETCHING_TABLE = register("crimson");
    public static final RegistryObject<Block> DARK_OAK_FLETCHING_TABLE = register("dark_oak");
    public static final RegistryObject<Block> JUNGLE_FLETCHING_TABLE = register("jungle");
    public static final RegistryObject<Block> MANGROVE_FLETCHING_TABLE = register("mangrove");
    public static final RegistryObject<Block> OAK_FLETCHING_TABLE = register("oak");
    public static final RegistryObject<Block> SPRUCE_FLETCHING_TABLE = register("spruce");
    public static final RegistryObject<Block> WARPED_FLETCHING_TABLE = register("warped");

    private FletchingTables() {
    }

    private static RegistryObject<Block> register(String wood) {
        return BlockRegistration.register(VARIANTS, wood, "fletching_table", 300,
                () -> new FletchingTableBlock(BlockRegistration.properties(Blocks.FLETCHING_TABLE, wood)));
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }
}
