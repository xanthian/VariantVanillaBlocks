package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.xanthian.variantvanillablocks.block.Composters;
import net.minecraft.entity.ai.brain.task.FarmerWorkTask;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Allows farmers to compost at variant composters through their existing vanilla work task.
 *
 * @see FarmerWorkTask
 */
@Mixin(FarmerWorkTask.class)
public class FarmerWorkTaskMixin {

    @WrapOperation(method = "performAdditionalWork", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z"))
    boolean variantvanillablocks$customComposter(BlockState state, Block block, Operation<Boolean> original) {
        return original.call(state, block) || block == Blocks.COMPOSTER
                && Composters.MOD_COMPOSTERS.containsValue(state.getBlock());
    }
}
