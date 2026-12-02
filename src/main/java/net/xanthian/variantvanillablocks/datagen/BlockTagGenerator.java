package net.xanthian.variantvanillablocks.datagen;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.block.Block;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.xanthian.variantvanillablocks.block.*;

public class BlockTagGenerator extends FabricTagProvider.BlockTagProvider {
    public BlockTagGenerator(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registries) {
        super(output, registries);
    }

    @Override
    protected void configure(RegistryWrapper.WrapperLookup registries) {
        for (DyeColor color : DyeColor.values()) getOrCreateTagBuilder(Beds.BLOCK_TAG).add(Beds.vanilla(color));
        Beds.MOD_BEDS.values().forEach(block -> {
            getOrCreateTagBuilder(Beds.BLOCK_TAG).add(block);
            getOrCreateTagBuilder(BlockTags.BEDS).add(block);
        });
        for (BlockFamily family : BlockFamily.values()) {
            getOrCreateTagBuilder(family.blockTag).add(family.vanilla);
            family.variants().values().forEach(block -> getOrCreateTagBuilder(family.blockTag).add(block));
            switch (family) {
                case CRAFTERS, PISTONS, STICKY_PISTONS, GRINDSTONES, SMOKERS -> include(BlockTags.PICKAXE_MINEABLE, family);
                default -> include(BlockTags.AXE_MINEABLE, family);
            }
        }
        PistonHeads.MOD_PISTON_HEADS.values().forEach(block -> getOrCreateTagBuilder(BlockTags.PICKAXE_MINEABLE).add(block));
        include(BlockTags.NEEDS_STONE_TOOL, BlockFamily.CRAFTERS);
        include(BlockTags.INCORRECT_FOR_WOODEN_TOOL, BlockFamily.CRAFTERS);
        include(BlockTags.INCORRECT_FOR_GOLD_TOOL, BlockFamily.CRAFTERS);
        include(BlockTags.BEEHIVES, BlockFamily.BEEHIVES);
        include(BlockTags.DOES_NOT_BLOCK_HOPPERS, BlockFamily.BEEHIVES);
        include(BlockTags.GUARDED_BY_PIGLINS, BlockFamily.BARRELS, BlockFamily.CHESTS);
        include(BlockTags.ENCHANTMENT_POWER_PROVIDER, BlockFamily.BOOKSHELVES);
        include(tag("minecraft:features_cannot_replace"), BlockFamily.CHESTS);
        include(tag("minecraft:lava_pool_stone_cannot_replace"), BlockFamily.CHESTS);
        include(tag("minecraft:point_of_interest_type/bee_home"), BlockFamily.BEEHIVES);
        include(ConventionalBlockTags.VILLAGER_JOB_SITES, BlockFamily.BARRELS, BlockFamily.CARTOGRAPHY_TABLES,
                BlockFamily.COMPOSTERS, BlockFamily.FLETCHING_TABLES, BlockFamily.GRINDSTONES,
                BlockFamily.LECTERNS, BlockFamily.LOOMS, BlockFamily.SMITHING_TABLES, BlockFamily.SMOKERS);
        include(ConventionalBlockTags.PLAYER_WORKSTATIONS_CRAFTING_TABLES, BlockFamily.CRAFTING_TABLES);
        include(ConventionalBlockTags.BOOKSHELVES, BlockFamily.BOOKSHELVES);
        include(ConventionalBlockTags.WOODEN_BARRELS, BlockFamily.BARRELS);
        include(ConventionalBlockTags.BARRELS, BlockFamily.BARRELS);
        include(ConventionalBlockTags.CHESTS, BlockFamily.CHESTS);
        include(ConventionalBlockTags.WOODEN_CHESTS, BlockFamily.CHESTS);
    }

    private void include(TagKey<Block> target, BlockFamily... families) {
        for (BlockFamily family : families) getOrCreateTagBuilder(target).addTag(family.blockTag);
    }

    private static TagKey<Block> tag(String id) {
        return TagKey.of(RegistryKeys.BLOCK, Identifier.of(id));
    }
}
