package net.xanthian.variantvanillablocks.datagen;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.block.BedBlock;
import net.minecraft.block.ComposterBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.item.Items;
import net.minecraft.loot.condition.BlockStatePropertyLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.predicate.StatePredicate;
import net.minecraft.registry.RegistryWrapper;
import net.xanthian.variantvanillablocks.block.*;

public class LootTableGenerator extends FabricBlockLootTableProvider {
    public LootTableGenerator(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generate() {
        Beds.MOD_BEDS.values().forEach(block -> addDrop(block, dropsWithProperty(block, BedBlock.PART, BedPart.HEAD)));
        PistonHeads.MOD_PISTON_HEADS.values().forEach(block -> addDrop(block, dropsNothing()));
        for (BlockFamily family : BlockFamily.values()) {
            family.variants().values().forEach(block -> {
                switch (family) {
                    case BARRELS, CHESTS, SMOKERS -> addDrop(block, this::nameableContainerDrops);
                    case BEEHIVES -> addDrop(block, this::beehiveDrops);
                    case BOOKSHELVES -> addDrop(block, bookshelf -> drops(bookshelf, Items.BOOK, ConstantLootNumberProvider.create(3.0F)));
                    case CHISELED_BOOKSHELVES -> addDropWithSilkTouch(block);
                    case COMPOSTERS -> addDrop(block, composter -> LootTable.builder()
                            .pool(LootPool.builder().with(applyExplosionDecay(composter, ItemEntry.builder(composter))))
                            .pool(LootPool.builder().with(ItemEntry.builder(Items.BONE_MEAL))
                                    .conditionally(BlockStatePropertyLootCondition.builder(composter)
                                            .properties(StatePredicate.Builder.create().exactMatch(ComposterBlock.LEVEL, 8)))));
                    default -> addDrop(block);
                }
            });
        }
    }
}
