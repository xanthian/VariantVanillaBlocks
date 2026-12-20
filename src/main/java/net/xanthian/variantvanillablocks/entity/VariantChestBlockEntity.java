package net.xanthian.variantvanillablocks.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.xanthian.variantvanillablocks.Initialise;
import net.xanthian.variantvanillablocks.block.custom.VariantChests;
import org.jetbrains.annotations.NotNull;

public class VariantChestBlockEntity extends ChestBlockEntity {

    private final VariantChests type;

    public VariantChestBlockEntity(BlockPos pos, BlockState state, VariantChests type) {
        super(type.getBlockEntityType(), pos, state);
        this.type = type;
    }

    public VariantChests getChestType() {
        return type;
    }

    @Override
    public @NotNull Component getDefaultName() {
        return Component.translatable("container." + Initialise.MOD_ID + "." + type.wood() + "_chest");
    }
}
