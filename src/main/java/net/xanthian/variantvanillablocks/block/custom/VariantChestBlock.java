package net.xanthian.variantvanillablocks.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.xanthian.variantvanillablocks.Initialise;
import net.xanthian.variantvanillablocks.entity.VariantChestBlockEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Keeps wood styles separate and names double chests; all other behaviour is vanilla's. */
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

    @Nullable
    @Override
    public MenuProvider getMenuProvider(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos) {
        MenuProvider original = super.getMenuProvider(state, level, pos);
        // Only vanilla's default double chest title is replaced, so custom names still win.
        if (original != null && original.getDisplayName().getContents() instanceof TranslatableContents title
                && title.getKey().equals("container.chestDouble")) {
            return new SimpleMenuProvider(original,
                    Component.translatable("container." + Initialise.MOD_ID + ".large_" + chestType.wood() + "_chest"));
        }
        return original;
    }
}
