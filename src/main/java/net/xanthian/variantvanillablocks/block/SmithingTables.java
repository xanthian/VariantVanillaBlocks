package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SmithingTableBlock;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class SmithingTables {

    /** Registered variants, keyed by wood name. */
    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();

    public static final RegistryObject<Block> ACACIA_SMITHING_TABLE = register("acacia");
    public static final RegistryObject<Block> BAMBOO_SMITHING_TABLE = register("bamboo");
    public static final RegistryObject<Block> BIRCH_SMITHING_TABLE = register("birch");
    public static final RegistryObject<Block> CHERRY_SMITHING_TABLE = register("cherry");
    public static final RegistryObject<Block> CRIMSON_SMITHING_TABLE = register("crimson");
    public static final RegistryObject<Block> DARK_OAK_SMITHING_TABLE = register("dark_oak");
    public static final RegistryObject<Block> JUNGLE_SMITHING_TABLE = register("jungle");
    // Vanilla Smithing Table is made from Mangrove
    public static final RegistryObject<Block> OAK_SMITHING_TABLE = register("oak");
    public static final RegistryObject<Block> SPRUCE_SMITHING_TABLE = register("spruce");
    public static final RegistryObject<Block> WARPED_SMITHING_TABLE = register("warped");

    private SmithingTables() {
    }

    private static RegistryObject<Block> register(String wood) {
        return BlockRegistration.register(VARIANTS, wood, "smithing_table", 300,
                () -> new SmithingTableBlock(BlockRegistration.properties(Blocks.SMITHING_TABLE, wood)));
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }
}
