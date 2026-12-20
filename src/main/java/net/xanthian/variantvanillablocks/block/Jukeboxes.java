package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Jukeboxes {

    /** Registered variants, keyed by wood name. */
    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();

    public static final RegistryObject<Block> ACACIA_JUKEBOX = register("acacia");
    public static final RegistryObject<Block> BAMBOO_JUKEBOX = register("bamboo");
    public static final RegistryObject<Block> BIRCH_JUKEBOX = register("birch");
    public static final RegistryObject<Block> CHERRY_JUKEBOX = register("cherry");
    public static final RegistryObject<Block> CRIMSON_JUKEBOX = register("crimson");
    public static final RegistryObject<Block> DARK_OAK_JUKEBOX = register("dark_oak");
    public static final RegistryObject<Block> JUNGLE_JUKEBOX = register("jungle");
    public static final RegistryObject<Block> MANGROVE_JUKEBOX = register("mangrove");
    public static final RegistryObject<Block> OAK_JUKEBOX = register("oak");
    public static final RegistryObject<Block> SPRUCE_JUKEBOX = register("spruce");
    public static final RegistryObject<Block> WARPED_JUKEBOX = register("warped");

    private Jukeboxes() {
    }

    private static RegistryObject<Block> register(String wood) {
        return BlockRegistration.register(VARIANTS, wood, "jukebox", 300,
                () -> new JukeboxBlock(BlockRegistration.properties(Blocks.JUKEBOX, wood)));
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }
}
