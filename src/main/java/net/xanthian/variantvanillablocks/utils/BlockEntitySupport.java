package net.xanthian.variantvanillablocks.utils;

import java.util.Collection;
import java.util.HashSet;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.xanthian.variantvanillablocks.mixin.BlockEntityTypeAccessor;

/** Registers variants in one copy per type, tolerating immutable sets installed by other mods. */
public final class BlockEntitySupport {
    private BlockEntitySupport() {}

    public static void addBlocks(BlockEntityType<?> type, Collection<? extends Block> blocks) {
        var access = (BlockEntityTypeAccessor) (Object) type;
        var supported = new HashSet<>(access.variantvanillablocks$getBlocks());
        supported.addAll(blocks);
        access.variantvanillablocks$setBlocks(supported);
    }
}
