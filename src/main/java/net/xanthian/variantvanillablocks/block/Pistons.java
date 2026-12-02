package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.*;
import net.minecraft.util.Identifier;

public final class Pistons {
    private Pistons() { }

    public static final PistonBlock ACACIA_PISTON = new PistonBlock(false, AbstractBlock.Settings.copy(Blocks.PISTON));
    public static final PistonBlock BAMBOO_PISTON = new PistonBlock(false, AbstractBlock.Settings.copy(Blocks.PISTON));
    public static final PistonBlock BIRCH_PISTON = new PistonBlock(false, AbstractBlock.Settings.copy(Blocks.PISTON));
    public static final PistonBlock CHERRY_PISTON = new PistonBlock(false, AbstractBlock.Settings.copy(Blocks.PISTON));
    public static final PistonBlock CRIMSON_PISTON = new PistonBlock(false, BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.PISTON)));
    public static final PistonBlock DARK_OAK_PISTON = new PistonBlock(false, AbstractBlock.Settings.copy(Blocks.PISTON));
    public static final PistonBlock JUNGLE_PISTON = new PistonBlock(false, AbstractBlock.Settings.copy(Blocks.PISTON));
    public static final PistonBlock MANGROVE_PISTON = new PistonBlock(false, AbstractBlock.Settings.copy(Blocks.PISTON));
    // Vanilla Piston is made from Oak
    public static final PistonBlock SPRUCE_PISTON = new PistonBlock(false, AbstractBlock.Settings.copy(Blocks.PISTON));
    public static final PistonBlock WARPED_PISTON = new PistonBlock(false, BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.PISTON)));
    public static final Map<Identifier, Block> MOD_PISTONS = new LinkedHashMap<>();

    public static void registerVanillaPistons() {
        registerBlock("acacia_piston", ACACIA_PISTON);
        registerBlock("bamboo_piston", BAMBOO_PISTON);
        registerBlock("birch_piston", BIRCH_PISTON);
        registerBlock("cherry_piston", CHERRY_PISTON);
        registerBlock("crimson_piston", CRIMSON_PISTON);
        registerBlock("dark_oak_piston", DARK_OAK_PISTON);
        registerBlock("jungle_piston", JUNGLE_PISTON);
        registerBlock("mangrove_piston", MANGROVE_PISTON);
        registerBlock("spruce_piston", SPRUCE_PISTON);
        registerBlock("warped_piston", WARPED_PISTON);
    }

    private static void registerBlock(String name, Block block) {
        BlockRegistration.register(name, block, MOD_PISTONS);
    }
}
