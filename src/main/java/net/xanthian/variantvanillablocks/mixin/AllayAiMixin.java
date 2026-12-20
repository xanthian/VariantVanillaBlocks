package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.animal.allay.AllayAi;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Allays deliver to variant note blocks. */
@Mixin(AllayAi.class)
public class AllayAiMixin {

    @WrapOperation(method = "shouldDepositItemsAtLikedNoteblock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private static boolean variantvanillablocks$noteBlock(BlockState state, Block block, Operation<Boolean> original) {
        return original.call(state, block) || BlockFamily.isVariant(state, block);
    }
}
