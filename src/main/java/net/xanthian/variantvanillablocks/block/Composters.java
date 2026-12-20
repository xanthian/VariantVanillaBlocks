package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Composters {

    /** Registered variants, keyed by wood name. */
    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();

    public static final RegistryObject<Block> ACACIA_COMPOSTER = register("acacia");
    public static final RegistryObject<Block> BAMBOO_COMPOSTER = register("bamboo");
    public static final RegistryObject<Block> BIRCH_COMPOSTER = register("birch");
    public static final RegistryObject<Block> CHERRY_COMPOSTER = register("cherry");
    public static final RegistryObject<Block> CRIMSON_COMPOSTER = register("crimson");
    public static final RegistryObject<Block> DARK_OAK_COMPOSTER = register("dark_oak");
    public static final RegistryObject<Block> JUNGLE_COMPOSTER = register("jungle");
    public static final RegistryObject<Block> MANGROVE_COMPOSTER = register("mangrove");
    public static final RegistryObject<Block> OAK_COMPOSTER = register("oak");
    // Vanilla Composter is made from Spruce
    public static final RegistryObject<Block> WARPED_COMPOSTER = register("warped");

    private Composters() {
    }

    private static RegistryObject<Block> register(String wood) {
        return BlockRegistration.register(VARIANTS, wood, "composter", 300,
                () -> new ComposterBlock(BlockRegistration.properties(Blocks.COMPOSTER, wood)));
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }
}
