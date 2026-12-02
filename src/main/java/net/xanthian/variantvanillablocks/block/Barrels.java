package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.*;
import net.minecraft.util.Identifier;

public final class Barrels {
    private Barrels() { }

    public static final BarrelBlock ACACIA_BARREL = new BarrelBlock(AbstractBlock.Settings.copy(Blocks.BARREL));
    public static final BarrelBlock BAMBOO_BARREL = new BarrelBlock(AbstractBlock.Settings.copy(Blocks.BARREL));
    public static final BarrelBlock BIRCH_BARREL = new BarrelBlock(AbstractBlock.Settings.copy(Blocks.BARREL));
    public static final BarrelBlock CHERRY_BARREL = new BarrelBlock(AbstractBlock.Settings.copy(Blocks.BARREL));
    public static final BarrelBlock CRIMSON_BARREL = new BarrelBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.BARREL).mapColor(MapColor.DARK_CRIMSON)));
    public static final BarrelBlock DARK_OAK_BARREL = new BarrelBlock(AbstractBlock.Settings.copy(Blocks.BARREL));
    public static final BarrelBlock JUNGLE_BARREL = new BarrelBlock(AbstractBlock.Settings.copy(Blocks.BARREL));
    public static final BarrelBlock MANGROVE_BARREL = new BarrelBlock(AbstractBlock.Settings.copy(Blocks.BARREL));
    public static final BarrelBlock OAK_BARREL = new BarrelBlock(AbstractBlock.Settings.copy(Blocks.BARREL));
    // Vanilla Barrel block is made from Spruce
    public static final BarrelBlock WARPED_BARREL = new BarrelBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.BARREL).mapColor(MapColor.DARK_AQUA)));
    public static final Map<Identifier, Block> MOD_BARRELS = new LinkedHashMap<>();

    public static void registerVanillaBarrels() {
        registerBlock("acacia_barrel", ACACIA_BARREL);
        registerBlock("bamboo_barrel", BAMBOO_BARREL);
        registerBlock("birch_barrel", BIRCH_BARREL);
        registerBlock("cherry_barrel", CHERRY_BARREL);
        registerBlock("crimson_barrel", CRIMSON_BARREL);
        registerBlock("dark_oak_barrel", DARK_OAK_BARREL);
        registerBlock("jungle_barrel", JUNGLE_BARREL);
        registerBlock("mangrove_barrel", MANGROVE_BARREL);
        registerBlock("oak_barrel", OAK_BARREL);
        registerBlock("warped_barrel", WARPED_BARREL);
    }

    private static void registerBlock(String name, Block block) {
        BlockRegistration.register(name, block, MOD_BARRELS);
    }
}
