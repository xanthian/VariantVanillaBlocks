package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.*;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.SmokerBlock;
import net.minecraft.util.Identifier;

public final class Smokers {
    private Smokers() { }

    public static final SmokerBlock ACACIA_SMOKER = new SmokerBlock(AbstractBlock.Settings.copy(Blocks.SMOKER));
    public static final SmokerBlock BAMBOO_SMOKER = new SmokerBlock(AbstractBlock.Settings.copy(Blocks.SMOKER));
    public static final SmokerBlock BIRCH_SMOKER = new SmokerBlock(AbstractBlock.Settings.copy(Blocks.SMOKER));
    public static final SmokerBlock CHERRY_SMOKER = new SmokerBlock(AbstractBlock.Settings.copy(Blocks.SMOKER));
    public static final SmokerBlock CRIMSON_SMOKER = new SmokerBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.SMOKER)));
    public static final SmokerBlock DARK_OAK_SMOKER = new SmokerBlock(AbstractBlock.Settings.copy(Blocks.SMOKER));
    public static final SmokerBlock JUNGLE_SMOKER = new SmokerBlock(AbstractBlock.Settings.copy(Blocks.SMOKER));
    public static final SmokerBlock MANGROVE_SMOKER = new SmokerBlock(AbstractBlock.Settings.copy(Blocks.SMOKER));
    // Vanilla Smoker block is made from Oak
    public static final SmokerBlock SPRUCE_SMOKER = new SmokerBlock(AbstractBlock.Settings.copy(Blocks.SMOKER));
    public static final SmokerBlock WARPED_SMOKER = new SmokerBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.SMOKER)));
    public static final Map<Identifier, Block> MOD_SMOKERS = new LinkedHashMap<>();

    public static void registerVanillaSmokers() {
        registerBlock("acacia_smoker", ACACIA_SMOKER);
        registerBlock("bamboo_smoker", BAMBOO_SMOKER);
        registerBlock("birch_smoker", BIRCH_SMOKER);
        registerBlock("cherry_smoker", CHERRY_SMOKER);
        registerBlock("crimson_smoker", CRIMSON_SMOKER);
        registerBlock("dark_oak_smoker", DARK_OAK_SMOKER);
        registerBlock("jungle_smoker", JUNGLE_SMOKER);
        registerBlock("mangrove_smoker", MANGROVE_SMOKER);
        registerBlock("spruce_smoker", SPRUCE_SMOKER);
        registerBlock("warped_smoker", WARPED_SMOKER);
    }

    private static void registerBlock(String name, Block block) {
        BlockRegistration.register(name, block, MOD_SMOKERS);
    }
}
