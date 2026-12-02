package net.xanthian.variantvanillablocks.mixin;

import net.minecraft.block.*;
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.client.render.block.entity.PistonBlockEntityRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.xanthian.variantvanillablocks.block.ExtraVariants;
import net.xanthian.variantvanillablocks.block.PistonHeads;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Renders moving piston heads with their matching wood while retaining vanilla movement rendering.
 *
 * @see PistonBlockEntityRenderer
 */
@Mixin(PistonBlockEntityRenderer.class)
public class PistonBlockEntityRendererMixin {
    @ModifyExpressionValue(method = "render(Lnet/minecraft/block/entity/PistonBlockEntity;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;II)V", at = @At(value = "FIELD", target = "Lnet/minecraft/block/Blocks;PISTON_HEAD:Lnet/minecraft/block/Block;"))
    private Block variantExtension(Block original, PistonBlockEntity entity, float tickDelta,
            MatrixStack matrices, VertexConsumerProvider vertices,
            int light, int overlay) {
        return PistonHeads.forBlock(entity.getPushedBlock().getBlock(), original);
    }
    @WrapOperation(method = "render(Lnet/minecraft/block/entity/PistonBlockEntity;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;II)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z"))
    private boolean variantHead(BlockState state, Block expected, Operation<Boolean> original) {
        return original.call(state, expected) || state.getBlock() != expected && ExtraVariants.isPiston(state.getBlock(), expected);
    }
}
