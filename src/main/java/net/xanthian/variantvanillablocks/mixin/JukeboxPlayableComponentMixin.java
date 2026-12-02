package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.component.type.JukeboxPlayableComponent;
import net.xanthian.variantvanillablocks.block.Jukeboxes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Includes registered jukebox variants in vanilla's disc insertion check.
 * All other native conditions and operation wrappers remain in use.
 *
 * @see JukeboxPlayableComponent
 */
@Mixin(JukeboxPlayableComponent.class)
public class JukeboxPlayableComponentMixin {
    @WrapOperation(method = "tryPlayStack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z"))
    private static boolean variantvanillablocks$jukebox(BlockState state, Block expected, Operation<Boolean> original) {
        return original.call(state, expected) || expected == Blocks.JUKEBOX
                && Jukeboxes.MOD_JUKEBOXES.containsValue(state.getBlock());
    }
}
