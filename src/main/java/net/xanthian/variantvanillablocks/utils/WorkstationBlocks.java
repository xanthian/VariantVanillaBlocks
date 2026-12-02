package net.xanthian.variantvanillablocks.utils;

import java.util.List;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.xanthian.variantvanillablocks.block.BlockFamily;

/** Extends vanilla workstation checks only to registered VVB variants. */
public final class WorkstationBlocks {
    private static final Map<Block, Block> VANILLA_BASES = new IdentityHashMap<>();

    public static void initialize() {
        for (BlockFamily family : List.of(BlockFamily.CRAFTING_TABLES, BlockFamily.CARTOGRAPHY_TABLES,
                BlockFamily.GRINDSTONES, BlockFamily.LOOMS, BlockFamily.SMITHING_TABLES)) {
            family.variants().values().forEach(block -> VANILLA_BASES.put(block, family.vanilla));
        }
    }

    private WorkstationBlocks() {}

    public static boolean isVariant(BlockState state, Block expected) {
        return VANILLA_BASES.get(state.getBlock()) == expected;
    }
}
