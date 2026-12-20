package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.xanthian.variantvanillablocks.block.PistonHeads;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A variant head only fits the piston of the same wood. */
@Mixin(PistonHeadBlock.class)
public class PistonHeadBlockMixin {

    @WrapOperation(method = "isFittingBase", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private boolean variantvanillablocks$base(BlockState state, Block block, Operation<Boolean> original) {
        return (Object) this instanceof PistonHeads.VariantHead head
                ? original.call(state, head.base(block == Blocks.STICKY_PISTON)) : original.call(state, block);
    }
}
