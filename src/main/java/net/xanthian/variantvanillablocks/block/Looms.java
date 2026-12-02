package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.*;
import net.minecraft.util.Identifier;

public final class Looms {
    private Looms() { }

    // The vanilla block represents oak.
    public static final LoomBlock ACACIA_LOOM = new LoomBlock(AbstractBlock.Settings.copy(Blocks.LOOM));
    public static final LoomBlock BAMBOO_LOOM = new LoomBlock(AbstractBlock.Settings.copy(Blocks.LOOM));
    public static final LoomBlock BIRCH_LOOM = new LoomBlock(AbstractBlock.Settings.copy(Blocks.LOOM));
    public static final LoomBlock CHERRY_LOOM = new LoomBlock(AbstractBlock.Settings.copy(Blocks.LOOM));
    public static final LoomBlock CRIMSON_LOOM = new LoomBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.LOOM)));
    public static final LoomBlock DARK_OAK_LOOM = new LoomBlock(AbstractBlock.Settings.copy(Blocks.LOOM));
    public static final LoomBlock JUNGLE_LOOM = new LoomBlock(AbstractBlock.Settings.copy(Blocks.LOOM));
    public static final LoomBlock MANGROVE_LOOM = new LoomBlock(AbstractBlock.Settings.copy(Blocks.LOOM));
    public static final LoomBlock SPRUCE_LOOM = new LoomBlock(AbstractBlock.Settings.copy(Blocks.LOOM));
    public static final LoomBlock WARPED_LOOM = new LoomBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.LOOM)));
    public static final Map<Identifier, Block> MOD_LOOMS = new LinkedHashMap<>();

    public static void registerVanillaLooms() {
        registerBlock("acacia_loom", ACACIA_LOOM);
        registerBlock("bamboo_loom", BAMBOO_LOOM);
        registerBlock("birch_loom", BIRCH_LOOM);
        registerBlock("cherry_loom", CHERRY_LOOM);
        registerBlock("crimson_loom", CRIMSON_LOOM);
        registerBlock("dark_oak_loom", DARK_OAK_LOOM);
        registerBlock("jungle_loom", JUNGLE_LOOM);
        registerBlock("mangrove_loom", MANGROVE_LOOM);
        registerBlock("spruce_loom", SPRUCE_LOOM);
        registerBlock("warped_loom", WARPED_LOOM);
    }

    private static void registerBlock(String name, Block block) {
        BlockRegistration.register(name, block, MOD_LOOMS);
    }
}
