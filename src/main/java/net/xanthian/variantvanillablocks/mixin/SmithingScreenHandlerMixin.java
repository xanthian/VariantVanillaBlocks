package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.xanthian.variantvanillablocks.utils.WorkstationBlocks;
import net.minecraft.screen.SmithingScreenHandler;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Allows registered variant smithing tables in the smithing screen's block check.
 * Vanilla interaction reach and inventory handling remain unchanged.
 *
 * @see SmithingScreenHandler
 */
@Mixin(SmithingScreenHandler.class)
public class SmithingScreenHandlerMixin {

    @WrapOperation(method = "canUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z"))
    boolean variantvanillablocks$customSmithingTableScreenHandler(BlockState state, Block block, Operation<Boolean> original) {
        return original.call(state, block) || WorkstationBlocks.isVariant(state, block);
    }
}
