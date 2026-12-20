package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrindstoneBlock;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Grindstones {

    /** Registered variants, keyed by wood name. */
    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();

    public static final RegistryObject<Block> ACACIA_GRINDSTONE = register("acacia");
    public static final RegistryObject<Block> BAMBOO_GRINDSTONE = register("bamboo");
    public static final RegistryObject<Block> BIRCH_GRINDSTONE = register("birch");
    public static final RegistryObject<Block> CHERRY_GRINDSTONE = register("cherry");
    public static final RegistryObject<Block> CRIMSON_GRINDSTONE = register("crimson");
    // Vanilla Grindstone is made from Dark Oak
    public static final RegistryObject<Block> JUNGLE_GRINDSTONE = register("jungle");
    public static final RegistryObject<Block> MANGROVE_GRINDSTONE = register("mangrove");
    public static final RegistryObject<Block> OAK_GRINDSTONE = register("oak");
    public static final RegistryObject<Block> SPRUCE_GRINDSTONE = register("spruce");
    public static final RegistryObject<Block> WARPED_GRINDSTONE = register("warped");

    private Grindstones() {
    }

    private static RegistryObject<Block> register(String wood) {
        return BlockRegistration.register(VARIANTS, wood, "grindstone", -1,
                () -> new GrindstoneBlock(BlockRegistration.properties(Blocks.GRINDSTONE, wood)));
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }
}
