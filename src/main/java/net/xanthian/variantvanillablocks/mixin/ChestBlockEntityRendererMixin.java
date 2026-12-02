package net.xanthian.variantvanillablocks.mixin;

import net.minecraft.block.entity.BlockEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.render.block.entity.ChestBlockEntityRenderer;
import net.minecraft.client.util.SpriteIdentifier;
import net.xanthian.variantvanillablocks.entity.VariantChestBlockEntity;
import net.xanthian.variantvanillablocks.renderer.VariantChestRenderer;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Selects variant chest textures without replacing vanilla geometry, animation or lighting.
 * Vanilla chests retain their original texture selection, including Christmas textures.
 *
 * @see ChestBlockEntityRenderer
 */
@Mixin(ChestBlockEntityRenderer.class)
public class ChestBlockEntityRendererMixin {
    @WrapOperation(method = "render(Lnet/minecraft/block/entity/BlockEntity;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;II)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/TexturedRenderLayers;getChestTextureId(Lnet/minecraft/block/entity/BlockEntity;Lnet/minecraft/block/enums/ChestType;Z)Lnet/minecraft/client/util/SpriteIdentifier;"))
    private SpriteIdentifier variantTexture(BlockEntity entity, ChestType half, boolean christmas, Operation<SpriteIdentifier> original) {
        return entity instanceof VariantChestBlockEntity chest ? VariantChestRenderer.texture(chest, half)
                : original.call(entity, half, christmas);
    }
}
