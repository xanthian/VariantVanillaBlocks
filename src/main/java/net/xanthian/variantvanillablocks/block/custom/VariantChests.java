package net.xanthian.variantvanillablocks.block.custom;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.xanthian.variantvanillablocks.entity.EntityInitialise;
import net.xanthian.variantvanillablocks.entity.VariantChestBlockEntity;

import java.util.Locale;

public enum VariantChests {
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
    WARPED;

    private final String wood = name().toLowerCase(Locale.ROOT);

    public String wood() {
        return wood;
    }

    public BlockEntityType<VariantChestBlockEntity> getBlockEntityType() {
        return EntityInitialise.CHESTS.get(this).get();
    }
}
