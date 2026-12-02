package net.xanthian.variantvanillablocks.renderer;

import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.block.entity.ChestBlockEntityRenderer;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.util.Identifier;
import net.xanthian.variantvanillablocks.block.Chests.Wood;
import net.xanthian.variantvanillablocks.entity.VariantChestBlockEntity;
import net.xanthian.variantvanillablocks.Initialise;

/** Vanilla handles the model, double-chest lighting, animation and item rendering. */
@Environment(EnvType.CLIENT)
public final class VariantChestRenderer extends ChestBlockEntityRenderer<VariantChestBlockEntity> {
    /** Registers the vanilla-derived renderer for each preserved chest block-entity type. */
    public static void register() {
        for (Wood wood : Wood.values()) {
            BlockEntityRendererFactories.register(wood.getBlockEntityType(), VariantChestRenderer::new);
        }
    }

    private static final Map<Wood, Map<ChestType, SpriteIdentifier>> TEXTURES = new EnumMap<>(Wood.class);

    static {
        for (Wood wood : Wood.values()) {
            Map<ChestType, SpriteIdentifier> halves = new EnumMap<>(ChestType.class);
            for (ChestType half : ChestType.values()) {
                String suffix = switch (half) {
                    case LEFT -> "_left";
                    case RIGHT -> "_right";
                    default -> "";
                };
                halves.put(half, new SpriteIdentifier(TexturedRenderLayers.CHEST_ATLAS_TEXTURE,
                        Identifier.of(Initialise.MOD_ID, "entity/chest/" + wood.getId().getPath() + suffix)));
            }
            TEXTURES.put(wood, halves);
        }
    }
    public VariantChestRenderer(BlockEntityRendererFactory.Context context) {
        super(context);
    }

    public static SpriteIdentifier texture(VariantChestBlockEntity entity, ChestType half) {
        return TEXTURES.get(entity.getChestType()).get(half);
    }
}
