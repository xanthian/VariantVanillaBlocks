package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.xanthian.variantvanillablocks.Initialise;
import net.xanthian.variantvanillablocks.entity.EntityInitialise;
import net.xanthian.variantvanillablocks.entity.VariantChestBlockEntity;

public final class Chests {
    private Chests() { }

    public static final Block ACACIA_CHEST = new VariantChestBlock(AbstractBlock.Settings.copy(Blocks.CHEST), Wood.ACACIA);
    public static final Block BAMBOO_CHEST = new VariantChestBlock(AbstractBlock.Settings.copy(Blocks.CHEST), Wood.BAMBOO);
    public static final Block BIRCH_CHEST = new VariantChestBlock(AbstractBlock.Settings.copy(Blocks.CHEST), Wood.BIRCH);
    public static final Block CHERRY_CHEST = new VariantChestBlock(AbstractBlock.Settings.copy(Blocks.CHEST), Wood.CHERRY);
    public static final Block CRIMSON_CHEST = new VariantChestBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.CHEST).mapColor(MapColor.DARK_CRIMSON)), Wood.CRIMSON);
    public static final Block DARK_OAK_CHEST = new VariantChestBlock(AbstractBlock.Settings.copy(Blocks.CHEST), Wood.DARK_OAK);
    public static final Block JUNGLE_CHEST = new VariantChestBlock(AbstractBlock.Settings.copy(Blocks.CHEST), Wood.JUNGLE);
    public static final Block MANGROVE_CHEST = new VariantChestBlock(AbstractBlock.Settings.copy(Blocks.CHEST), Wood.MANGROVE);
    public static final Block OAK_CHEST = new VariantChestBlock(AbstractBlock.Settings.copy(Blocks.CHEST), Wood.OAK);
    public static final Block SPRUCE_CHEST = new VariantChestBlock(AbstractBlock.Settings.copy(Blocks.CHEST), Wood.SPRUCE);
    public static final Block WARPED_CHEST = new VariantChestBlock(BlockRegistration.nonFlammable(AbstractBlock.Settings.copy(Blocks.CHEST).mapColor(MapColor.CYAN)), Wood.WARPED);
    public static final Map<Identifier, Block> MOD_CHESTS = new LinkedHashMap<>();

    public static void registerVanillaChests() {
        registerBlock(Wood.ACACIA.getId().getPath(), ACACIA_CHEST);
        registerBlock(Wood.BAMBOO.getId().getPath(), BAMBOO_CHEST);
        registerBlock(Wood.BIRCH.getId().getPath(), BIRCH_CHEST);
        registerBlock(Wood.CHERRY.getId().getPath(), CHERRY_CHEST);
        registerBlock(Wood.CRIMSON.getId().getPath(), CRIMSON_CHEST);
        registerBlock(Wood.DARK_OAK.getId().getPath(), DARK_OAK_CHEST);
        registerBlock(Wood.JUNGLE.getId().getPath(), JUNGLE_CHEST);
        registerBlock(Wood.MANGROVE.getId().getPath(), MANGROVE_CHEST);
        registerBlock(Wood.OAK.getId().getPath(), OAK_CHEST);
        registerBlock(Wood.SPRUCE.getId().getPath(), SPRUCE_CHEST);
        registerBlock(Wood.WARPED.getId().getPath(), WARPED_CHEST);
    }

    private static void registerBlock(String name, Block block) {
        BlockRegistration.register(name, block, MOD_CHESTS);
    }
    /** Wood metadata shared by chest registration, entities and rendering. */
    public enum Wood {

        ACACIA,
        BAMBOO,
        BIRCH,
        CHERRY,
        CRIMSON,
        DARK_OAK,
        JUNGLE,
        MANGROVE,
        OAK,
        SPRUCE,
        WARPED,
        ;

        private final Identifier id = Identifier.of(Initialise.MOD_ID, name().toLowerCase(Locale.ROOT) + "_chest");
        private final String containerName = "container." + Initialise.MOD_ID + "." + id.getPath();
        private final String doubleContainerName = "container." + Initialise.MOD_ID + ".large_" + id.getPath();

        public String containerName() { return containerName; }

        public String doubleContainerName() { return doubleContainerName; }

        public BlockEntityType<? extends VariantChestBlockEntity> getBlockEntityType() {
            return EntityInitialise.chestType(this);
        }

        public VariantChestBlockEntity getBlockEntity(BlockPos pos, BlockState state) {
            return new VariantChestBlockEntity(this, pos, state);
        }

        public Identifier getId() {
            return id;
        }
    }

}
