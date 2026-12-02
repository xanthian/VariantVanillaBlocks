package net.xanthian.variantvanillablocks.renderer;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.xanthian.variantvanillablocks.block.Beds;
import net.xanthian.variantvanillablocks.block.ExtraVariants;
import net.xanthian.variantvanillablocks.Initialise;

@Environment(EnvType.CLIENT)
public final class BedRenderers {
    private BedRenderers() { }
    private static final Map<String, SpriteIdentifier[]> TEXTURES = new HashMap<>();

    static {
        for (String wood : ExtraVariants.WOODS) {
            if (wood.equals("oak")) continue;
            SpriteIdentifier[] colors = new SpriteIdentifier[DyeColor.values().length];
            for (DyeColor color : DyeColor.values()) {
                colors[color.getId()] = new SpriteIdentifier(TexturedRenderLayers.BEDS_ATLAS_TEXTURE,
                        Identifier.of(Initialise.MOD_ID, "entity/bed/" + wood + "_" + color.getName()));
            }
            TEXTURES.put(wood, colors);
        }
    }

    public static SpriteIdentifier[] textures(BedBlockEntity entity, SpriteIdentifier[] original) {
        Beds.Variant bed = Beds.variant(entity.getCachedState().getBlock());
        return bed == null ? original : TEXTURES.get(bed.wood());
    }

    public static void register() {
        Beds.MOD_BEDS.values().forEach(block -> {
            var bed = Beds.variant(block);
            BedBlockEntity preview = new BedBlockEntity(BlockPos.ORIGIN, block.getDefaultState(), bed.color());
            BuiltinItemRendererRegistry.INSTANCE.register(block.asItem(), (stack, mode, matrices, vertices, light, overlay) ->
                    MinecraftClient.getInstance().getBlockEntityRenderDispatcher().renderEntity(preview, matrices, vertices, light, overlay));
        });
    }
}
