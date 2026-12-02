package net.xanthian.variantvanillablocks.mixin;

import net.minecraft.block.entity.BedBlockEntity;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.render.block.entity.BedBlockEntityRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.SpriteIdentifier;
import net.xanthian.variantvanillablocks.renderer.BedRenderers;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Selects bed textures for the registered wood and wool color while retaining vanilla rendering.
 *
 * @see BedBlockEntityRenderer
 */
@Mixin(BedBlockEntityRenderer.class)
public class BedBlockEntityRendererMixin {
    @ModifyExpressionValue(method = "render(Lnet/minecraft/block/entity/BedBlockEntity;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;II)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/TexturedRenderLayers;BED_TEXTURES:[Lnet/minecraft/client/util/SpriteIdentifier;"))
    private SpriteIdentifier[] frameTextures(SpriteIdentifier[] original, BedBlockEntity entity, float delta, MatrixStack matrices,
            VertexConsumerProvider vertices, int light, int overlay) {
        return BedRenderers.textures(entity, original);
    }
}
