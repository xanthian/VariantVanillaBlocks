package net.xanthian.variantvanillablocks.mixin;

import net.minecraft.block.*;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.xanthian.variantvanillablocks.block.ExtraVariants;
import net.xanthian.variantvanillablocks.block.PistonHeads;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;
import org.objectweb.asm.Opcodes;

/**
 * Creates matching variant heads and recognizes variant pistons during movement and block events.
 * Retraction also accepts vanilla heads saved by older mod releases.
 *
 * @see PistonBlock
 */
@Mixin(PistonBlock.class)
public class PistonBlockMixin {
    @WrapOperation(method = "move", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z"))
    private boolean existingHead(BlockState state, Block expected, Operation<Boolean> original) {
        // Heads saved by older releases were vanilla; allow their first retraction too.
        return original.call(state, expected) || (expected instanceof PistonHeads.VariantHead
                && state.isOf(Blocks.PISTON_HEAD));
    }
    @ModifyExpressionValue(method = "move", at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
            target = "Lnet/minecraft/block/Blocks;PISTON_HEAD:Lnet/minecraft/block/Block;"))
    private Block variantExtension(Block original) {
        return PistonHeads.forBlock((Block)(Object)this, original);
    }
    @WrapOperation(method = "isMovable", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z"))
    private static boolean variantPiston(BlockState state, Block expected, Operation<Boolean> original) {
        return original.call(state, expected) || state.getBlock() != expected && ExtraVariants.isPiston(state.getBlock(), expected);
    }
    @WrapOperation(method = "onSyncedBlockEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z"))
    private boolean variantEvent(BlockState state, Block expected, Operation<Boolean> original) {
        return original.call(state, expected) || state.getBlock() != expected && ExtraVariants.isPiston(state.getBlock(), expected);
    }
}
