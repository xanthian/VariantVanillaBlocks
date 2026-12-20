package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Pistons {

    /** Registered variants, keyed by wood name. */
    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();

    public static final RegistryObject<Block> ACACIA_PISTON = register("acacia");
    public static final RegistryObject<Block> BAMBOO_PISTON = register("bamboo");
    public static final RegistryObject<Block> BIRCH_PISTON = register("birch");
    public static final RegistryObject<Block> CHERRY_PISTON = register("cherry");
    public static final RegistryObject<Block> CRIMSON_PISTON = register("crimson");
    public static final RegistryObject<Block> DARK_OAK_PISTON = register("dark_oak");
    public static final RegistryObject<Block> JUNGLE_PISTON = register("jungle");
    public static final RegistryObject<Block> MANGROVE_PISTON = register("mangrove");
    // Vanilla Piston is made from Oak
    public static final RegistryObject<Block> SPRUCE_PISTON = register("spruce");
    public static final RegistryObject<Block> WARPED_PISTON = register("warped");

    private Pistons() {
    }

    private static RegistryObject<Block> register(String wood) {
        return BlockRegistration.register(VARIANTS, wood, "piston", -1,
                () -> new PistonBaseBlock(false, BlockRegistration.pistonProperties(Blocks.PISTON, wood)));
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }
}
