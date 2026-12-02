package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.passive.AllayBrain;
import net.xanthian.variantvanillablocks.block.NoteBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lets allays retain delivery targets at registered variant note blocks.
 * Vanilla dimension, memory and cooldown checks remain unchanged.
 *
 * @see AllayBrain
 */
@Mixin(AllayBrain.class)
public class AllayBrainMixin {
    @WrapOperation(method = "shouldGoTowardsNoteBlock", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z"))
    private static boolean variantvanillablocks$noteBlock(BlockState state, Block expected, Operation<Boolean> original) {
        return original.call(state, expected) || expected == Blocks.NOTE_BLOCK
                && NoteBlocks.MOD_NOTE_BLOCKS.containsValue(state.getBlock());
    }
}
