package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.Identifier;

public final class Crafters {
    private Crafters() { }

    public static final CrafterBlock ACACIA_CRAFTER = new CrafterBlock(AbstractBlock.Settings.copy(Blocks.CRAFTER));
    public static final CrafterBlock BAMBOO_CRAFTER = new CrafterBlock(AbstractBlock.Settings.copy(Blocks.CRAFTER));
    public static final CrafterBlock BIRCH_CRAFTER = new CrafterBlock(AbstractBlock.Settings.copy(Blocks.CRAFTER));
    public static final CrafterBlock CHERRY_CRAFTER = new CrafterBlock(AbstractBlock.Settings.copy(Blocks.CRAFTER));
    public static final CrafterBlock CRIMSON_CRAFTER = new CrafterBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.CRAFTER)));
    public static final CrafterBlock DARK_OAK_CRAFTER = new CrafterBlock(AbstractBlock.Settings.copy(Blocks.CRAFTER));
    public static final CrafterBlock JUNGLE_CRAFTER = new CrafterBlock(AbstractBlock.Settings.copy(Blocks.CRAFTER));
    // Vanilla Crafter is made from Oak
    public static final CrafterBlock MANGROVE_CRAFTER = new CrafterBlock(AbstractBlock.Settings.copy(Blocks.CRAFTER));
    public static final CrafterBlock SPRUCE_CRAFTER = new CrafterBlock(AbstractBlock.Settings.copy(Blocks.CRAFTER));
    public static final CrafterBlock WARPED_CRAFTER = new CrafterBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.CRAFTER)));
    public static final Map<Identifier, Block> MOD_CRAFTERS = new LinkedHashMap<>();

    public static void registerVanillaCrafters() {
        registerBlock("acacia_crafter", ACACIA_CRAFTER);
        registerBlock("bamboo_crafter", BAMBOO_CRAFTER);
        registerBlock("birch_crafter", BIRCH_CRAFTER);
        registerBlock("cherry_crafter", CHERRY_CRAFTER);
        registerBlock("crimson_crafter", CRIMSON_CRAFTER);
        registerBlock("dark_oak_crafter", DARK_OAK_CRAFTER);
        registerBlock("jungle_crafter", JUNGLE_CRAFTER);
        registerBlock("mangrove_crafter", MANGROVE_CRAFTER);
        registerBlock("spruce_crafter", SPRUCE_CRAFTER);
        registerBlock("warped_crafter", WARPED_CRAFTER);
    }

    private static void registerBlock(String name, Block block) {
        BlockRegistration.register(name, block, MOD_CRAFTERS);
        BlockEntityType.CRAFTER.addSupportedBlock(block);
    }
}
