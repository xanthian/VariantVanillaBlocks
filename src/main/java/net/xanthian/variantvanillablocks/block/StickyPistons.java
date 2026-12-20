package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class StickyPistons {

    /** Registered variants, keyed by wood name. */
    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();

    public static final RegistryObject<Block> ACACIA_STICKY_PISTON = register("acacia");
    public static final RegistryObject<Block> BAMBOO_STICKY_PISTON = register("bamboo");
    public static final RegistryObject<Block> BIRCH_STICKY_PISTON = register("birch");
    public static final RegistryObject<Block> CHERRY_STICKY_PISTON = register("cherry");
    public static final RegistryObject<Block> CRIMSON_STICKY_PISTON = register("crimson");
    public static final RegistryObject<Block> DARK_OAK_STICKY_PISTON = register("dark_oak");
    public static final RegistryObject<Block> JUNGLE_STICKY_PISTON = register("jungle");
    public static final RegistryObject<Block> MANGROVE_STICKY_PISTON = register("mangrove");
    // Vanilla Sticky Piston is made from Oak
    public static final RegistryObject<Block> SPRUCE_STICKY_PISTON = register("spruce");
    public static final RegistryObject<Block> WARPED_STICKY_PISTON = register("warped");

    private StickyPistons() {
    }

    private static RegistryObject<Block> register(String wood) {
        return BlockRegistration.register(VARIANTS, wood, "sticky_piston", -1,
                () -> new PistonBaseBlock(true, BlockRegistration.pistonProperties(Blocks.STICKY_PISTON, wood)));
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }
}
