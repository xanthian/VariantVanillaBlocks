package net.xanthian.variantvanillablocks.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.xanthian.variantvanillablocks.block.Chests.Wood;

public class VariantChestBlockEntity extends ChestBlockEntity {

    private final Wood chestType;

    public VariantChestBlockEntity(Wood chestType, BlockPos blockPos, BlockState blockState) {
        super(chestType.getBlockEntityType(), blockPos, blockState);
        this.chestType = chestType;
    }

    public Wood getChestType() {
        return chestType;
    }

    @Override
    protected Text getContainerName() {
        return Text.translatable(chestType.containerName());
    }
}
