package net.xanthian.variantvanillablocks.mixin;

import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Allows registration to replace an immutable supported-block set while preserving its members.
 * Does not alter vanilla's block-entity support predicate.
 *
 * @see BlockEntityType
 */
@Mixin(BlockEntityType.class)
public interface BlockEntityTypeAccessor {
    @Accessor("blocks")
    Set<Block> variantvanillablocks$getBlocks();

    @Mutable
    @Accessor("blocks")
    void variantvanillablocks$setBlocks(Set<Block> blocks);
}
