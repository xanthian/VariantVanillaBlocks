package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class CraftingTables {

    /** Registered variants, keyed by wood name. */
    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();

    public static final RegistryObject<Block> ACACIA_CRAFTING_TABLE = register("acacia");
    public static final RegistryObject<Block> BAMBOO_CRAFTING_TABLE = register("bamboo");
    public static final RegistryObject<Block> BIRCH_CRAFTING_TABLE = register("birch");
    public static final RegistryObject<Block> CHERRY_CRAFTING_TABLE = register("cherry");
    public static final RegistryObject<Block> CRIMSON_CRAFTING_TABLE = register("crimson");
    public static final RegistryObject<Block> DARK_OAK_CRAFTING_TABLE = register("dark_oak");
    public static final RegistryObject<Block> JUNGLE_CRAFTING_TABLE = register("jungle");
    public static final RegistryObject<Block> MANGROVE_CRAFTING_TABLE = register("mangrove");
    // Vanilla Crafting Table is made from Oak
    public static final RegistryObject<Block> SPRUCE_CRAFTING_TABLE = register("spruce");
    public static final RegistryObject<Block> WARPED_CRAFTING_TABLE = register("warped");

    private CraftingTables() {
    }

    private static RegistryObject<Block> register(String wood) {
        return BlockRegistration.register(VARIANTS, wood, "crafting_table", 300,
                () -> new CraftingTableBlock(BlockRegistration.properties(Blocks.CRAFTING_TABLE, wood)));
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }
}
