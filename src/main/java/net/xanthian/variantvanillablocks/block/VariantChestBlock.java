package net.xanthian.variantvanillablocks.block;

import net.xanthian.variantvanillablocks.block.Chests.Wood;

import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

/** Keeps wood styles separate and names double inventories while delegating chest behaviour to vanilla. */
public class VariantChestBlock extends ChestBlock {

    private final Wood chestType;

    public VariantChestBlock(Settings settings, Wood type) {
        super(settings, type::getBlockEntityType);
        this.chestType = type;
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return this.chestType.getBlockEntity(pos, state);
    }

    public Wood getType() {
        return chestType;
    }

    @Override
    protected NamedScreenHandlerFactory createScreenHandlerFactory(BlockState state, World world, BlockPos pos) {
        var delegate = super.createScreenHandlerFactory(state, world, pos);
        if (delegate == null || state.get(CHEST_TYPE) == ChestType.SINGLE
                || !(world.getBlockEntity(pos) instanceof ChestBlockEntity first)
                || !(world.getBlockEntity(pos.offset(ChestBlock.getFacing(state))) instanceof ChestBlockEntity second)) return delegate;
        return new NamedScreenHandlerFactory() {
            @Override
            public ScreenHandler createMenu(int syncId, PlayerInventory inventory, PlayerEntity player) {
                return delegate.createMenu(syncId, inventory, player);
            }

            @Override
            public Text getDisplayName() {
                Text name = delegate.getDisplayName();
                if (!first.hasCustomName() && !second.hasCustomName()
                        && name.getContent() instanceof TranslatableTextContent content && content.getKey().equals("container.chestDouble"))
                    return Text.translatable(chestType.doubleContainerName());
                return name;
            }
        };
    }
}
