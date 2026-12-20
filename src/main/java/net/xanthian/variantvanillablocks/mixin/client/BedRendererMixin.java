package net.xanthian.variantvanillablocks.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BedRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.xanthian.variantvanillablocks.renderer.BedRenderers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BedRenderer.class)
public class BedRendererMixin {

    @ModifyExpressionValue(method = "render(Lnet/minecraft/world/level/block/entity/BedBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/Sheets;BED_TEXTURES:[Lnet/minecraft/client/resources/model/Material;"))
    private Material[] variantvanillablocks$woodTextures(Material[] original, BedBlockEntity bed, float partialTick,
                                                         PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        return BedRenderers.textures(bed, original);
    }
}
