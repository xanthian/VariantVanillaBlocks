package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.*;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.GrindstoneBlock;
import net.minecraft.util.Identifier;

public final class Grindstones {
    private Grindstones() { }

    public static final GrindstoneBlock ACACIA_GRINDSTONE = new GrindstoneBlock(AbstractBlock.Settings.copy(Blocks.GRINDSTONE));
    public static final GrindstoneBlock BAMBOO_GRINDSTONE = new GrindstoneBlock(AbstractBlock.Settings.copy(Blocks.GRINDSTONE));
    public static final GrindstoneBlock BIRCH_GRINDSTONE = new GrindstoneBlock(AbstractBlock.Settings.copy(Blocks.GRINDSTONE));
    public static final GrindstoneBlock CHERRY_GRINDSTONE = new GrindstoneBlock(AbstractBlock.Settings.copy(Blocks.GRINDSTONE));
    public static final GrindstoneBlock CRIMSON_GRINDSTONE = new GrindstoneBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.GRINDSTONE)));
    // Vanilla Grindstone is made from Dark Oak
    public static final GrindstoneBlock JUNGLE_GRINDSTONE = new GrindstoneBlock(AbstractBlock.Settings.copy(Blocks.GRINDSTONE));
    public static final GrindstoneBlock MANGROVE_GRINDSTONE = new GrindstoneBlock(AbstractBlock.Settings.copy(Blocks.GRINDSTONE));
    public static final GrindstoneBlock OAK_GRINDSTONE = new GrindstoneBlock(AbstractBlock.Settings.copy(Blocks.GRINDSTONE));
    public static final GrindstoneBlock SPRUCE_GRINDSTONE = new GrindstoneBlock(AbstractBlock.Settings.copy(Blocks.GRINDSTONE));
    public static final GrindstoneBlock WARPED_GRINDSTONE = new GrindstoneBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.GRINDSTONE)));
    public static final Map<Identifier, Block> MOD_GRINDSTONES = new LinkedHashMap<>();

    public static void registerVanillaGrindstones() {
        registerBlock("acacia_grindstone", ACACIA_GRINDSTONE);
        registerBlock("bamboo_grindstone", BAMBOO_GRINDSTONE);
        registerBlock("birch_grindstone", BIRCH_GRINDSTONE);
        registerBlock("cherry_grindstone", CHERRY_GRINDSTONE);
        registerBlock("crimson_grindstone", CRIMSON_GRINDSTONE);
        registerBlock("jungle_grindstone", JUNGLE_GRINDSTONE);
        registerBlock("mangrove_grindstone", MANGROVE_GRINDSTONE);
        registerBlock("oak_grindstone", OAK_GRINDSTONE);
        registerBlock("spruce_grindstone", SPRUCE_GRINDSTONE);
        registerBlock("warped_grindstone", WARPED_GRINDSTONE);
    }

    private static void registerBlock(String name, Block block) {
        BlockRegistration.register(name, block, MOD_GRINDSTONES);
    }

}
