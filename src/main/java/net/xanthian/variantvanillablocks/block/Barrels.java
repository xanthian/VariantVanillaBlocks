package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Barrels {

    /** Registered variants, keyed by wood name. */
    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();

    public static final RegistryObject<Block> ACACIA_BARREL = register("acacia");
    public static final RegistryObject<Block> BAMBOO_BARREL = register("bamboo");
    public static final RegistryObject<Block> BIRCH_BARREL = register("birch");
    public static final RegistryObject<Block> CHERRY_BARREL = register("cherry");
    public static final RegistryObject<Block> CRIMSON_BARREL = register("crimson");
    public static final RegistryObject<Block> DARK_OAK_BARREL = register("dark_oak");
    public static final RegistryObject<Block> JUNGLE_BARREL = register("jungle");
    public static final RegistryObject<Block> MANGROVE_BARREL = register("mangrove");
    public static final RegistryObject<Block> OAK_BARREL = register("oak");
    // Vanilla Barrel is made from Spruce
    public static final RegistryObject<Block> WARPED_BARREL = register("warped");

    private Barrels() {
    }

    private static RegistryObject<Block> register(String wood) {
        return BlockRegistration.register(VARIANTS, wood, "barrel", 300,
                () -> new BarrelBlock(BlockRegistration.properties(Blocks.BARREL, wood)));
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }
}
