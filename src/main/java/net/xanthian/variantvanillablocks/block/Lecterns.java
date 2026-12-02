package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.*;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LecternBlock;
import net.minecraft.block.MapColor;
import net.minecraft.util.Identifier;

public final class Lecterns {
    private Lecterns() { }

    public static final LecternBlock ACACIA_LECTERN = new LecternBlock(AbstractBlock.Settings.copy(Blocks.LECTERN));
    public static final LecternBlock BAMBOO_LECTERN = new LecternBlock(AbstractBlock.Settings.copy(Blocks.LECTERN));
    public static final LecternBlock BIRCH_LECTERN = new LecternBlock(AbstractBlock.Settings.copy(Blocks.LECTERN));
    public static final LecternBlock CHERRY_LECTERN = new LecternBlock(AbstractBlock.Settings.copy(Blocks.LECTERN));
    public static final LecternBlock CRIMSON_LECTERN = new LecternBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.LECTERN).mapColor(MapColor.DARK_CRIMSON)));
    public static final LecternBlock DARK_OAK_LECTERN = new LecternBlock(AbstractBlock.Settings.copy(Blocks.LECTERN));
    public static final LecternBlock JUNGLE_LECTERN = new LecternBlock(AbstractBlock.Settings.copy(Blocks.LECTERN));
    public static final LecternBlock MANGROVE_LECTERN = new LecternBlock(AbstractBlock.Settings.copy(Blocks.LECTERN));
    // Vanilla Lectern block is made from Oak
    public static final LecternBlock SPRUCE_LECTERN = new LecternBlock(AbstractBlock.Settings.copy(Blocks.LECTERN));
    public static final LecternBlock WARPED_LECTERN = new LecternBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.LECTERN).mapColor(MapColor.DARK_AQUA)));
    public static final Map<Identifier, Block> MOD_LECTERNS = new LinkedHashMap<>();

    public static void registerVanillaLecterns() {
        registerBlock("acacia_lectern", ACACIA_LECTERN);
        registerBlock("bamboo_lectern", BAMBOO_LECTERN);
        registerBlock("birch_lectern", BIRCH_LECTERN);
        registerBlock("cherry_lectern", CHERRY_LECTERN);
        registerBlock("crimson_lectern", CRIMSON_LECTERN);
        registerBlock("dark_oak_lectern", DARK_OAK_LECTERN);
        registerBlock("jungle_lectern", JUNGLE_LECTERN);
        registerBlock("mangrove_lectern", MANGROVE_LECTERN);
        registerBlock("spruce_lectern", SPRUCE_LECTERN);
        registerBlock("warped_lectern", WARPED_LECTERN);
    }

    private static void registerBlock(String name, Block block) {
        BlockRegistration.register(name, block, MOD_LECTERNS);
    }
}
