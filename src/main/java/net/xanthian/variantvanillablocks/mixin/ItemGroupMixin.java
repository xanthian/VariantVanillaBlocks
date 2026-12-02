package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Util;
import net.xanthian.variantvanillablocks.utils.CreativeTabIcons;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Animates VVB's two tab icons on the client while retaining their builder icons as fallbacks.
 * Vanilla caches the builder icon, so a changing supplier alone cannot animate it.
 *
 * @see ItemGroup
 */
@Mixin(ItemGroup.class)
public class ItemGroupMixin {
    @ModifyReturnValue(method = "getIcon", at = @At("RETURN"))
    private ItemStack variantvanillablocks$animatedIcon(ItemStack original) {
        return CreativeTabIcons.getIcon((ItemGroup) (Object) this, original, Util.getMeasuringTimeMs());
    }
}
