package net.xanthian.variantvanillablocks.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.xanthian.variantvanillablocks.entity.VariantChestBlockEntity;
import org.jetbrains.annotations.NotNull;

/** Keeps wood styles separate; all other behaviour is vanilla's. */
public class VariantChestBlock extends ChestBlock {

    private final VariantChests chestType;

    public VariantChestBlock(BlockBehaviour.Properties properties, VariantChests type) {
        super(properties, type::getBlockEntityType);
        this.chestType = type;
    }

    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new VariantChestBlockEntity(pos, state, chestType);
    }
}
