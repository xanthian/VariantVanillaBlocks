package net.xanthian.variantvanillablocks.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.mehvahdjukaar.moonlight.api.resources.pack.ResourceSink;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.xanthian.variantvanillablocks.Initialise;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Every Compat's own module recolours our acacia chest through masks made for Quark's chests, which leaves acacia
 * coloured lines on every wood. This gives it the masks made for ours. Skipped when Every Compat is missing or changes.
 */
@Pseudo
@Mixin(targets = "net.mehvahdjukaar.every_compat.common_classes.CompatChestTexture", remap = false)
public abstract class CompatChestTextureMixin {

    @WrapMethod(method = "generateChestTexture(Lnet/mehvahdjukaar/moonlight/api/resources/pack/ResourceSink;Lnet/minecraft/server/packs/resources/ResourceManager;Ljava/lang/String;Lnet/mehvahdjukaar/moonlight/api/set/wood/WoodType;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/resources/ResourceLocation;)V", require = 0)
    private static void variantvanillablocks$useOurMasks(ResourceSink sink, ResourceManager manager, String shortId, WoodType wood,
                                                         ResourceLocation chest, ResourceLocation mask, ResourceLocation overlay,
                                                         ResourceLocation trappedOverlay, Operation<Void> original) {
        if (chest.getNamespace().equals(Initialise.MOD_ID)) {
            String part = chest.getPath().substring(chest.getPath().indexOf("chest", chest.getPath().lastIndexOf('/')));
            mask = new ResourceLocation(Initialise.MOD_ID, "everycomp_masks/" + part);
            overlay = mask.withSuffix("_overlay");
        }
        original.call(sink, manager, shortId, wood, chest, mask, overlay, trappedOverlay);
    }
}