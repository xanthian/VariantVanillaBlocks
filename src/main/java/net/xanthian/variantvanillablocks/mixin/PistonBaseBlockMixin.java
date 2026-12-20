package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.block.PistonHeads;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Variant pistons extend their own heads and are recognised as pistons when pushed or pulled. */
@Mixin(PistonBaseBlock.class)
public class PistonBaseBlockMixin {

    @ModifyExpressionValue(method = "moveBlocks", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/Blocks;PISTON_HEAD:Lnet/minecraft/world/level/block/Block;"))
    private Block variantvanillablocks$head(Block original) {
        return PistonHeads.forBlock((Block) (Object) this, original);
    }

    @WrapOperation(method = "isPushable", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private static boolean variantvanillablocks$pushable(BlockState state, Block block, Operation<Boolean> original) {
        return original.call(state, block) || BlockFamily.isVariant(state, block);
    }

    @WrapOperation(method = "triggerEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private boolean variantvanillablocks$pullable(BlockState state, Block block, Operation<Boolean> original) {
        return original.call(state, block) || BlockFamily.isVariant(state, block);
    }
}
