package net.xanthian.variantvanillablocks.renderer;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.xanthian.variantvanillablocks.Initialise;
import net.xanthian.variantvanillablocks.block.custom.VariantChests;
import net.xanthian.variantvanillablocks.entity.VariantChestBlockEntity;
import org.jetbrains.annotations.NotNull;

import java.util.EnumMap;
import java.util.Map;

/** Vanilla's chest renderer with a texture per wood. */
public class VariantChestRenderer extends ChestRenderer<VariantChestBlockEntity> {

    private static final Map<VariantChests, Map<ChestType, Material>> TEXTURES = new EnumMap<>(VariantChests.class);

    static {
        for (VariantChests type : VariantChests.values()) {
            Map<ChestType, Material> halves = new EnumMap<>(ChestType.class);
            halves.put(ChestType.SINGLE, material(type.wood() + "_chest"));
            halves.put(ChestType.LEFT, material(type.wood() + "_chest_left"));
            halves.put(ChestType.RIGHT, material(type.wood() + "_chest_right"));
            TEXTURES.put(type, halves);
        }
    }

    public VariantChestRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    private static Material material(String name) {
        return new Material(Sheets.CHEST_SHEET, ResourceLocation.fromNamespaceAndPath(Initialise.MOD_ID, "entity/chest/" + name));
    }

    @Override
    protected @NotNull Material getMaterial(VariantChestBlockEntity chest, @NotNull ChestType half) {
        return TEXTURES.get(chest.getChestType()).get(half);
    }
}
