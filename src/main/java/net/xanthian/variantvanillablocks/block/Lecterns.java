package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Lecterns {

    /** Registered variants, keyed by wood name. */
    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();

    public static final RegistryObject<Block> ACACIA_LECTERN = register("acacia");
    public static final RegistryObject<Block> BAMBOO_LECTERN = register("bamboo");
    public static final RegistryObject<Block> BIRCH_LECTERN = register("birch");
    public static final RegistryObject<Block> CHERRY_LECTERN = register("cherry");
    public static final RegistryObject<Block> CRIMSON_LECTERN = register("crimson");
    public static final RegistryObject<Block> DARK_OAK_LECTERN = register("dark_oak");
    public static final RegistryObject<Block> JUNGLE_LECTERN = register("jungle");
    public static final RegistryObject<Block> MANGROVE_LECTERN = register("mangrove");
    // Vanilla Lectern is made from Oak
    public static final RegistryObject<Block> SPRUCE_LECTERN = register("spruce");
    public static final RegistryObject<Block> WARPED_LECTERN = register("warped");

    private Lecterns() {
    }

    private static RegistryObject<Block> register(String wood) {
        return BlockRegistration.register(VARIANTS, wood, "lectern", 300,
                () -> new LecternBlock(BlockRegistration.properties(Blocks.LECTERN, wood)));
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }
}
