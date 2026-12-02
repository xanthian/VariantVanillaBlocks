package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.*;
import net.minecraft.util.Identifier;

public final class StickyPistons {
    private StickyPistons() { }

    public static final PistonBlock ACACIA_STICKY_PISTON = new PistonBlock(true, AbstractBlock.Settings.copy(Blocks.STICKY_PISTON));
    public static final PistonBlock BAMBOO_STICKY_PISTON = new PistonBlock(true, AbstractBlock.Settings.copy(Blocks.STICKY_PISTON));
    public static final PistonBlock BIRCH_STICKY_PISTON = new PistonBlock(true, AbstractBlock.Settings.copy(Blocks.STICKY_PISTON));
    public static final PistonBlock CHERRY_STICKY_PISTON = new PistonBlock(true, AbstractBlock.Settings.copy(Blocks.STICKY_PISTON));
    public static final PistonBlock CRIMSON_STICKY_PISTON = new PistonBlock(true, BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.STICKY_PISTON)));
    public static final PistonBlock DARK_OAK_STICKY_PISTON = new PistonBlock(true, AbstractBlock.Settings.copy(Blocks.STICKY_PISTON));
    public static final PistonBlock JUNGLE_STICKY_PISTON = new PistonBlock(true, AbstractBlock.Settings.copy(Blocks.STICKY_PISTON));
    public static final PistonBlock MANGROVE_STICKY_PISTON = new PistonBlock(true, AbstractBlock.Settings.copy(Blocks.STICKY_PISTON));
    // Vanilla Sticky Piston is made from Oak
    public static final PistonBlock SPRUCE_STICKY_PISTON = new PistonBlock(true, AbstractBlock.Settings.copy(Blocks.STICKY_PISTON));
    public static final PistonBlock WARPED_STICKY_PISTON = new PistonBlock(true, BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.STICKY_PISTON)));
    public static final Map<Identifier, Block> MOD_STICKY_PISTONS = new LinkedHashMap<>();

    public static void registerVanillaStickyPistons() {
        registerBlock("acacia_sticky_piston", ACACIA_STICKY_PISTON);
        registerBlock("bamboo_sticky_piston", BAMBOO_STICKY_PISTON);
        registerBlock("birch_sticky_piston", BIRCH_STICKY_PISTON);
        registerBlock("cherry_sticky_piston", CHERRY_STICKY_PISTON);
        registerBlock("crimson_sticky_piston", CRIMSON_STICKY_PISTON);
        registerBlock("dark_oak_sticky_piston", DARK_OAK_STICKY_PISTON);
        registerBlock("jungle_sticky_piston", JUNGLE_STICKY_PISTON);
        registerBlock("mangrove_sticky_piston", MANGROVE_STICKY_PISTON);
        registerBlock("spruce_sticky_piston", SPRUCE_STICKY_PISTON);
        registerBlock("warped_sticky_piston", WARPED_STICKY_PISTON);
    }

    private static void registerBlock(String name, Block block) {
        BlockRegistration.register(name, block, MOD_STICKY_PISTONS);
    }
}
