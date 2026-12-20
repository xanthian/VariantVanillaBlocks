package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.xanthian.variantvanillablocks.block.Beds;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Lets variants use the vanilla block entities of their family. */
@Mixin(BlockEntityType.class)
public class BlockEntityTypeMixin {

    @ModifyReturnValue(method = "isValid", at = @At("RETURN"))
    private boolean variantvanillablocks$variants(boolean original, BlockState state) {
        if (original) return true;
        Object type = this;
        Block vanilla;
        if (type == BlockEntityType.BED) return Beds.woodOf(state.getBlock()) != null;
        else if (type == BlockEntityType.BARREL) vanilla = Blocks.BARREL;
        else if (type == BlockEntityType.BEEHIVE) vanilla = Blocks.BEEHIVE;
        else if (type == BlockEntityType.CHISELED_BOOKSHELF) vanilla = Blocks.CHISELED_BOOKSHELF;
        else if (type == BlockEntityType.JUKEBOX) vanilla = Blocks.JUKEBOX;
        else if (type == BlockEntityType.LECTERN) vanilla = Blocks.LECTERN;
        else if (type == BlockEntityType.SMOKER) vanilla = Blocks.SMOKER;
        else return false;
        return BlockFamily.isVariant(state, vanilla);
    }
}
