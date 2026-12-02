package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.*;
import net.minecraft.util.Identifier;

public final class Beehives {
    private Beehives() { }

    public static final BeehiveBlock ACACIA_BEEHIVE = new BeehiveBlock(AbstractBlock.Settings.copy(Blocks.BEEHIVE));
    public static final BeehiveBlock BAMBOO_BEEHIVE = new BeehiveBlock(AbstractBlock.Settings.copy(Blocks.BEEHIVE));
    public static final BeehiveBlock BIRCH_BEEHIVE = new BeehiveBlock(AbstractBlock.Settings.copy(Blocks.BEEHIVE));
    public static final BeehiveBlock CHERRY_BEEHIVE = new BeehiveBlock(AbstractBlock.Settings.copy(Blocks.BEEHIVE));
    public static final BeehiveBlock CRIMSON_BEEHIVE = new BeehiveBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.BEEHIVE).mapColor(MapColor.DARK_CRIMSON)));
    public static final BeehiveBlock DARK_OAK_BEEHIVE = new BeehiveBlock(AbstractBlock.Settings.copy(Blocks.BEEHIVE));
    public static final BeehiveBlock JUNGLE_BEEHIVE = new BeehiveBlock(AbstractBlock.Settings.copy(Blocks.BEEHIVE));
    public static final BeehiveBlock MANGROVE_BEEHIVE = new BeehiveBlock(AbstractBlock.Settings.copy(Blocks.BEEHIVE));
    // Vanilla Beehive is made from Oak
    public static final BeehiveBlock SPRUCE_BEEHIVE = new BeehiveBlock(AbstractBlock.Settings.copy(Blocks.BEEHIVE));
    public static final BeehiveBlock WARPED_BEEHIVE = new BeehiveBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.BEEHIVE).mapColor(MapColor.DARK_AQUA)));
    public static final Map<Identifier, Block> MOD_BEEHIVES = new LinkedHashMap<>();

    public static void registerVanillaHives() {
        registerBlock("acacia_beehive", ACACIA_BEEHIVE);
        registerBlock("bamboo_beehive", BAMBOO_BEEHIVE);
        registerBlock("cherry_beehive", CHERRY_BEEHIVE);
        registerBlock("crimson_beehive", CRIMSON_BEEHIVE);
        registerBlock("dark_oak_beehive", DARK_OAK_BEEHIVE);
        registerBlock("jungle_beehive", JUNGLE_BEEHIVE);
        registerBlock("mangrove_beehive", MANGROVE_BEEHIVE);
        registerBlock("birch_beehive", BIRCH_BEEHIVE);
        registerBlock("spruce_beehive", SPRUCE_BEEHIVE);
        registerBlock("warped_beehive", WARPED_BEEHIVE);
    }

    private static void registerBlock(String name, Block block) {
        BlockRegistration.register(name, block, MOD_BEEHIVES);
    }
}
