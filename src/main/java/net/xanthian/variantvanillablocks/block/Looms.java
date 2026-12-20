package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LoomBlock;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Looms {

    /** Registered variants, keyed by wood name. */
    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();

    public static final RegistryObject<Block> ACACIA_LOOM = register("acacia");
    public static final RegistryObject<Block> BAMBOO_LOOM = register("bamboo");
    public static final RegistryObject<Block> BIRCH_LOOM = register("birch");
    public static final RegistryObject<Block> CHERRY_LOOM = register("cherry");
    public static final RegistryObject<Block> CRIMSON_LOOM = register("crimson");
    public static final RegistryObject<Block> DARK_OAK_LOOM = register("dark_oak");
    public static final RegistryObject<Block> JUNGLE_LOOM = register("jungle");
    public static final RegistryObject<Block> MANGROVE_LOOM = register("mangrove");
    // Vanilla Loom is made from Oak
    public static final RegistryObject<Block> SPRUCE_LOOM = register("spruce");
    public static final RegistryObject<Block> WARPED_LOOM = register("warped");

    private Looms() {
    }

    private static RegistryObject<Block> register(String wood) {
        return BlockRegistration.register(VARIANTS, wood, "loom", 300,
                () -> new LoomBlock(BlockRegistration.properties(Blocks.LOOM, wood)));
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }
}
