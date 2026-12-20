package net.xanthian.variantvanillablocks.utils;

import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.xanthian.variantvanillablocks.block.Beds;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import org.jetbrains.annotations.Nullable;

/**
 * Points of interest for variants are looked up through their vanilla block. PoiType is a record, so adding
 * states to one changes its hash and corrupts Forge's registry; replacing one breaks other mods doing the same.
 */
public final class ModPOITypes {

    private ModPOITypes() {
    }

    /** The vanilla state whose point of interest this variant shares, or null if it is not a variant. */
    @Nullable
    public static BlockState vanillaState(BlockState state) {
        Block block = state.getBlock();
        if (Beds.woodOf(block) != null) {
            return Beds.vanilla(((BedBlock) block).getColor()).defaultBlockState()
                    .setValue(BedBlock.PART, state.getValue(BedBlock.PART));
        }
        // Vanilla's other types cover every state of their block, so the default one is enough.
        BlockFamily family = BlockFamily.of(block);
        return family == null ? null : family.vanilla.defaultBlockState();
    }
}
