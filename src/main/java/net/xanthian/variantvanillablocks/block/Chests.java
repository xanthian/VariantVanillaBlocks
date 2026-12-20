package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.RegistryObject;
import net.xanthian.variantvanillablocks.block.custom.VariantChestBlock;
import net.xanthian.variantvanillablocks.block.custom.VariantChests;

import java.util.LinkedHashMap;
import java.util.Map;

/** Every wood has its own chest; the vanilla chest is left untouched. */
public final class Chests {

    /** Registered variants, keyed by wood name. */
    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();

    public static final RegistryObject<Block> ACACIA_CHEST = register(VariantChests.ACACIA);
    public static final RegistryObject<Block> BAMBOO_CHEST = register(VariantChests.BAMBOO);
    public static final RegistryObject<Block> BIRCH_CHEST = register(VariantChests.BIRCH);
    public static final RegistryObject<Block> CHERRY_CHEST = register(VariantChests.CHERRY);
    public static final RegistryObject<Block> CRIMSON_CHEST = register(VariantChests.CRIMSON);
    public static final RegistryObject<Block> DARK_OAK_CHEST = register(VariantChests.DARK_OAK);
    public static final RegistryObject<Block> JUNGLE_CHEST = register(VariantChests.JUNGLE);
    public static final RegistryObject<Block> MANGROVE_CHEST = register(VariantChests.MANGROVE);
    public static final RegistryObject<Block> OAK_CHEST = register(VariantChests.OAK);
    public static final RegistryObject<Block> SPRUCE_CHEST = register(VariantChests.SPRUCE);
    public static final RegistryObject<Block> WARPED_CHEST = register(VariantChests.WARPED);

    private Chests() {
    }

    private static RegistryObject<Block> register(VariantChests type) {
        return BlockRegistration.register(VARIANTS, type.wood(), "chest", 300,
                () -> new VariantChestBlock(BlockRegistration.properties(Blocks.CHEST, type.wood()), type));
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }
}
