package net.xanthian.variantvanillablocks.mixin;

import net.minecraft.block.*;
import net.minecraft.block.entity.PistonBlockEntity;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.xanthian.variantvanillablocks.block.ExtraVariants;
import net.xanthian.variantvanillablocks.block.PistonHeads;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Uses matching variant heads for moving piston states and collision shapes.
 * Vanilla piston block entities and their movement lifecycle remain in use.
 *
 * @see PistonBlockEntity
 */
@Mixin(PistonBlockEntity.class)
public class PistonBlockEntityMixin {
    @ModifyExpressionValue(method = {"getHeadBlockState", "getCollisionShape"}, at = @At(value = "FIELD", target = "Lnet/minecraft/block/Blocks;PISTON_HEAD:Lnet/minecraft/block/Block;"))
    private Block variantExtension(Block original) {
        return PistonHeads.forBlock(((PistonBlockEntity)(Object)this).getPushedBlock().getBlock(), original);
    }
    @WrapOperation(method = "getHeadBlockState", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z"))
    private boolean variantHead(BlockState state, Block expected, Operation<Boolean> original) {
        return original.call(state, expected) || state.getBlock() != expected && ExtraVariants.isPiston(state.getBlock(), expected);
    }
}
