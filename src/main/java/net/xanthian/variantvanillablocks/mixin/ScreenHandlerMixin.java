package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.screen.ScreenHandler;
import net.xanthian.variantvanillablocks.utils.WorkstationBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Allows registered workstation variants in the shared screen usability check.
 * Only block identity is extended; vanilla context and interaction reach checks remain unchanged.
 *
 * @see ScreenHandler
 */
@Mixin(ScreenHandler.class)
public class ScreenHandlerMixin {
    // The context lambda inside ScreenHandler.canUse; leave native reach checks intact.
    @WrapOperation(method = "method_17696", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z"))
    private static boolean variantvanillablocks$workstation(BlockState state, Block expected, Operation<Boolean> original) {
        return original.call(state, expected) || WorkstationBlocks.isVariant(state, expected);
    }
}
