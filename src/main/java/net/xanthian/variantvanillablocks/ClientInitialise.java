package net.xanthian.variantvanillablocks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.render.RenderLayer;
import net.xanthian.variantvanillablocks.block.Grindstones;
import net.xanthian.variantvanillablocks.renderer.BedRenderers;
import net.xanthian.variantvanillablocks.renderer.VariantChestRenderer;

@Environment(EnvType.CLIENT)
public class ClientInitialise implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        VariantChestRenderer.register();
        BedRenderers.register();
        Grindstones.MOD_GRINDSTONES.values().forEach(block ->
                BlockRenderLayerMap.INSTANCE.putBlock(block, RenderLayer.getCutout()));
    }
}
