package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Beehives {

    /** Registered variants, keyed by wood name. */
    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();

    public static final RegistryObject<Block> ACACIA_BEEHIVE = register("acacia");
    public static final RegistryObject<Block> BAMBOO_BEEHIVE = register("bamboo");
    public static final RegistryObject<Block> BIRCH_BEEHIVE = register("birch");
    public static final RegistryObject<Block> CHERRY_BEEHIVE = register("cherry");
    public static final RegistryObject<Block> CRIMSON_BEEHIVE = register("crimson");
    public static final RegistryObject<Block> DARK_OAK_BEEHIVE = register("dark_oak");
    public static final RegistryObject<Block> JUNGLE_BEEHIVE = register("jungle");
    public static final RegistryObject<Block> MANGROVE_BEEHIVE = register("mangrove");
    // Vanilla Beehive is made from Oak
    public static final RegistryObject<Block> SPRUCE_BEEHIVE = register("spruce");
    public static final RegistryObject<Block> WARPED_BEEHIVE = register("warped");

    private Beehives() {
    }

    private static RegistryObject<Block> register(String wood) {
        return BlockRegistration.register(VARIANTS, wood, "beehive", -1,
                () -> new BeehiveBlock(BlockRegistration.properties(Blocks.BEEHIVE, wood)));
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }
}
