package net.xanthian.variantvanillablocks.utils;

import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.Block;
import net.xanthian.variantvanillablocks.block.BlockFamily;

public final class WorkstationBlocks {

    private WorkstationBlocks() {
    }

    /** The block a menu should expect: our variant if it stands there, else vanilla's. Vanilla still checks reach. */
    public static Block expected(ContainerLevelAccess access, Block vanilla) {
        return access.evaluate((level, pos) -> level.getBlockState(pos).getBlock())
                .filter(block -> BlockFamily.isVariant(block, vanilla)).orElse(vanilla);
    }
}
