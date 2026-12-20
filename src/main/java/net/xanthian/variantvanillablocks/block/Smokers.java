package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SmokerBlock;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Smokers {

    /** Registered variants, keyed by wood name. */
    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();

    public static final RegistryObject<Block> ACACIA_SMOKER = register("acacia");
    public static final RegistryObject<Block> BAMBOO_SMOKER = register("bamboo");
    public static final RegistryObject<Block> BIRCH_SMOKER = register("birch");
    public static final RegistryObject<Block> CHERRY_SMOKER = register("cherry");
    public static final RegistryObject<Block> CRIMSON_SMOKER = register("crimson");
    public static final RegistryObject<Block> DARK_OAK_SMOKER = register("dark_oak");
    public static final RegistryObject<Block> JUNGLE_SMOKER = register("jungle");
    public static final RegistryObject<Block> MANGROVE_SMOKER = register("mangrove");
    // Vanilla Smoker is made from Oak
    public static final RegistryObject<Block> SPRUCE_SMOKER = register("spruce");
    public static final RegistryObject<Block> WARPED_SMOKER = register("warped");

    private Smokers() {
    }

    private static RegistryObject<Block> register(String wood) {
        return BlockRegistration.register(VARIANTS, wood, "smoker", -1,
                () -> new SmokerBlock(BlockRegistration.properties(Blocks.SMOKER, wood)));
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }
}
