package net.xanthian.variantvanillablocks.mixin.client;

import net.mehvahdjukaar.moonlight.api.resources.textures.Palette;
import net.mehvahdjukaar.moonlight.core.misc.McMetaFile;
import net.xanthian.variantvanillablocks.compat.EveryCompatSupport;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

/**
 * Gives our Every Compat chests one steady frame and speck-free colours, as our other blocks get. Only our chests
 * are changed; this is skipped when Every Compat is missing or changes.
 */
@Pseudo
@Mixin(targets = "net.mehvahdjukaar.every_compat.common_classes.CompatChestTexture", remap = false)
public abstract class CompatChestTextureMixin {

    @ModifyVariable(method = "createChestTextures", at = @At("HEAD"), argsOnly = true, require = 0)
    private static McMetaFile variantvanillablocks$noAnimation(McMetaFile animation) {
        return EveryCompatSupport.STEADY_CHESTS.get() ? null : animation;
    }

    /** The planks colours, without specks that would become pale streaks. */
    @ModifyVariable(method = "createChestTextures", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private static List<Palette> variantvanillablocks$withoutSpecks(List<Palette> planks) {
        return EveryCompatSupport.STEADY_CHESTS.get() ? EveryCompatSupport.withoutSpecks(planks) : planks;
    }
}