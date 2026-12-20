package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Allays keep dancing beside variant jukeboxes. */
@Mixin(Allay.class)
public class AllayMixin {

    @WrapOperation(method = "shouldStopDancing", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private boolean variantvanillablocks$jukebox(BlockState state, Block block, Operation<Boolean> original) {
        return original.call(state, block) || BlockFamily.isVariant(state, block);
    }
}
