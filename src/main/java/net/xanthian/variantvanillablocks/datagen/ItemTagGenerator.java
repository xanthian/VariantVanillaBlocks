package net.xanthian.variantvanillablocks.datagen;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.DyeColor;
import net.xanthian.variantvanillablocks.block.Beds;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.block.ExtraVariants;
import net.xanthian.variantvanillablocks.Initialise;

public class ItemTagGenerator extends FabricTagProvider.ItemTagProvider {
    public ItemTagGenerator(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registries) {
        super(output, registries);
    }

    @Override
    protected void configure(RegistryWrapper.WrapperLookup registries) {
        for (String wood : ExtraVariants.WOODS) {
            for (DyeColor color : DyeColor.values()) {
                Item bed = Beds.forWood(wood, color).asItem();
                getOrCreateTagBuilder(Beds.ITEM_TAG).add(bed);
                getOrCreateTagBuilder(Beds.woodTag(wood)).add(bed);
                if (!wood.equals("oak")) getOrCreateTagBuilder(ItemTags.BEDS).add(bed);
            }
        }
        for (BlockFamily family : BlockFamily.values()) {
            getOrCreateTagBuilder(family.itemTag).add(family.vanilla.asItem());
            family.variants().forEach((id, block) -> {
                getOrCreateTagBuilder(family.itemTag).add(block.asItem());
            });
        }
        include(ConventionalItemTags.VILLAGER_JOB_SITES, BlockFamily.BARRELS, BlockFamily.CARTOGRAPHY_TABLES,
                BlockFamily.COMPOSTERS, BlockFamily.FLETCHING_TABLES, BlockFamily.GRINDSTONES,
                BlockFamily.LECTERNS, BlockFamily.LOOMS, BlockFamily.SMITHING_TABLES, BlockFamily.SMOKERS);
        include(ConventionalItemTags.PLAYER_WORKSTATIONS_CRAFTING_TABLES, BlockFamily.CRAFTING_TABLES);
        include(ConventionalItemTags.BOOKSHELVES, BlockFamily.BOOKSHELVES);
        include(ConventionalItemTags.WOODEN_BARRELS, BlockFamily.BARRELS);
        include(ConventionalItemTags.BARRELS, BlockFamily.BARRELS);
        include(ConventionalItemTags.CHESTS, BlockFamily.CHESTS);
        include(ConventionalItemTags.WOODEN_CHESTS, BlockFamily.CHESTS);
        getOrCreateTagBuilder(ExtraVariants.BAMBOO_LOGS).add(Items.BAMBOO_BLOCK).add(Items.STRIPPED_BAMBOO_BLOCK);
        Registries.ITEM.stream()
                .filter(item -> Registries.ITEM.getId(item).getNamespace().equals(Initialise.MOD_ID))
                .filter(item -> ExtraVariants.isNetherWood(Registries.ITEM.getId(item)))
                .forEach(item -> getOrCreateTagBuilder(ItemTags.NON_FLAMMABLE_WOOD).add(item));
    }

    private void include(TagKey<Item> target, BlockFamily... families) {
        for (BlockFamily family : families) getOrCreateTagBuilder(target).addTag(family.itemTag);
    }

}
