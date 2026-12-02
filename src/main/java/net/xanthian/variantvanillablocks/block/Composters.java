package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.*;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ComposterBlock;
import net.minecraft.block.MapColor;
import net.minecraft.util.Identifier;

public final class Composters {
    private Composters() { }

    public static final ComposterBlock ACACIA_COMPOSTER = new ComposterBlock(AbstractBlock.Settings.copy(Blocks.COMPOSTER));
    public static final ComposterBlock BAMBOO_COMPOSTER = new ComposterBlock(AbstractBlock.Settings.copy(Blocks.COMPOSTER));
    public static final ComposterBlock BIRCH_COMPOSTER = new ComposterBlock(AbstractBlock.Settings.copy(Blocks.COMPOSTER));
    public static final ComposterBlock CHERRY_COMPOSTER = new ComposterBlock(AbstractBlock.Settings.copy(Blocks.COMPOSTER));
    public static final ComposterBlock CRIMSON_COMPOSTER = new ComposterBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.COMPOSTER).mapColor(MapColor.DARK_CRIMSON)));
    public static final ComposterBlock DARK_OAK_COMPOSTER = new ComposterBlock(AbstractBlock.Settings.copy(Blocks.COMPOSTER));
    public static final ComposterBlock JUNGLE_COMPOSTER = new ComposterBlock(AbstractBlock.Settings.copy(Blocks.COMPOSTER));
    public static final ComposterBlock MANGROVE_COMPOSTER = new ComposterBlock(AbstractBlock.Settings.copy(Blocks.COMPOSTER));
    public static final ComposterBlock OAK_COMPOSTER = new ComposterBlock(AbstractBlock.Settings.copy(Blocks.COMPOSTER));
    // Vanilla Composter is made from Spruce
    public static final ComposterBlock WARPED_COMPOSTER = new ComposterBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.COMPOSTER).mapColor(MapColor.DARK_AQUA)));
    public static final Map<Identifier, Block> MOD_COMPOSTERS = new LinkedHashMap<>();

    public static void registerVanillaComposters() {
        registerBlock("acacia_composter", ACACIA_COMPOSTER);
        registerBlock("bamboo_composter", BAMBOO_COMPOSTER);
        registerBlock("birch_composter", BIRCH_COMPOSTER);
        registerBlock("cherry_composter", CHERRY_COMPOSTER);
        registerBlock("crimson_composter", CRIMSON_COMPOSTER);
        registerBlock("dark_oak_composter", DARK_OAK_COMPOSTER);
        registerBlock("jungle_composter", JUNGLE_COMPOSTER);
        registerBlock("mangrove_composter", MANGROVE_COMPOSTER);
        registerBlock("oak_composter", OAK_COMPOSTER);
        registerBlock("warped_composter", WARPED_COMPOSTER);
    }

    private static void registerBlock(String name, Block block) {
        BlockRegistration.register(name, block, MOD_COMPOSTERS);
    }
}
