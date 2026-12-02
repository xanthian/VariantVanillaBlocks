package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.xanthian.variantvanillablocks.block.VariantChestBlock;
import net.minecraft.entity.ai.goal.CatSitOnBlockGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Includes registered variant chests among cat sitting targets, retaining vanilla target checks.
 *
 * @see CatSitOnBlockGoal
 */
@Mixin(CatSitOnBlockGoal.class)
public class CatSitOnBlockGoalMixin {
    @WrapOperation(method = "isTargetPos", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z"))
    private boolean variantvanillablocks$chests(BlockState state, Block expected, Operation<Boolean> original) {
        return original.call(state, expected) || expected == Blocks.CHEST && state.getBlock() instanceof VariantChestBlock;
    }
}
