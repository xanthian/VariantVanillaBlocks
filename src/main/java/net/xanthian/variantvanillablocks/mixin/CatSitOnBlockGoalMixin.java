package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.ai.goal.CatSitOnBlockGoal;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Cats sit on variant chests. Only the chest check is extended: matching a chest in the furnace check
 * makes vanilla read the furnace's lit property from it and crash.
 */
@Mixin(CatSitOnBlockGoal.class)
public class CatSitOnBlockGoalMixin {

    @WrapOperation(method = "isValidTarget", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private boolean variantvanillablocks$chest(BlockState state, Block block, Operation<Boolean> original) {
        return original.call(state, block) || BlockFamily.isVariant(state, block);
    }
}
