package net.xanthian.variantvanillablocks.mixin;

import net.minecraft.block.*;
import net.minecraft.block.enums.PistonType;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.xanthian.variantvanillablocks.block.ExtraVariants;
import net.xanthian.variantvanillablocks.block.PistonHeads;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Checks variant piston head attachment against the corresponding wood and piston type.
 *
 * @see PistonHeadBlock
 */
@Mixin(PistonHeadBlock.class)
public class PistonHeadBlockMixin {
    @WrapOperation(method = "isAttached", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z"))
    private boolean variantPiston(BlockState state, Block expected, Operation<Boolean> original) {
        if ((Object)this instanceof PistonHeads.VariantHead head) {
            return original.call(state, head.base(expected == Blocks.STICKY_PISTON ? PistonType.STICKY : PistonType.DEFAULT));
        }
        return original.call(state, expected) || state.getBlock() != expected && ExtraVariants.isPiston(state.getBlock(), expected);
    }
}
