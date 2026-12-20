package net.xanthian.variantvanillablocks.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.xanthian.variantvanillablocks.Initialise;
import net.xanthian.variantvanillablocks.block.Beds;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

/** Wood-specific bed textures for vanilla's renderer, in the world and as items. Client only. */
public final class BedRenderers {

    private BedRenderers() {
    }

    public static Material[] textures(BedBlockEntity bed, Material[] original) {
        String wood = Beds.woodOf(bed.getBlockState().getBlock());
        return wood == null ? original : Textures.BY_WOOD.get(wood);
    }

    public static IClientItemExtensions itemExtensions() {
        return new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return ItemRenderer.instance();
            }
        };
    }

    /** Separate so that registering bed items does not load Sheets before Forge allows it. */
    private static final class Textures {
        private static final Map<String, Material[]> BY_WOOD = new HashMap<>();

        static {
            for (String wood : Beds.VARIANTS.keySet()) {
                Material[] colours = new Material[DyeColor.values().length];
                for (DyeColor colour : DyeColor.values()) {
                    colours[colour.getId()] = new Material(Sheets.BED_SHEET,
                            ResourceLocation.fromNamespaceAndPath(Initialise.MOD_ID, "entity/bed/" + wood + "_" + colour.getName()));
                }
                BY_WOOD.put(wood, colours);
            }
        }
    }

    private static final class ItemRenderer extends BlockEntityWithoutLevelRenderer {
        private static ItemRenderer instance;
        private final Map<Block, BedBlockEntity> previews = new IdentityHashMap<>();

        private ItemRenderer(Minecraft minecraft) {
            super(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
        }

        /** Created on first use, once Minecraft's renderers exist. */
        private static ItemRenderer instance() {
            if (instance == null) instance = new ItemRenderer(Minecraft.getInstance());
            return instance;
        }

        @Override
        public void renderByItem(ItemStack stack, @NotNull ItemDisplayContext context, @NotNull PoseStack pose,
                                 @NotNull MultiBufferSource buffer, int light, int overlay) {
            Block block = ((BlockItem) stack.getItem()).getBlock();
            BedBlockEntity preview = previews.computeIfAbsent(block, key ->
                    new BedBlockEntity(BlockPos.ZERO, key.defaultBlockState(), ((BedBlock) key).getColor()));
            Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(preview, pose, buffer, light, overlay);
        }
    }
}
