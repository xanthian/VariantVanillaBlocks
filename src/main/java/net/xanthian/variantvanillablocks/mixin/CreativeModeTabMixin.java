package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.Util;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.xanthian.variantvanillablocks.utils.CreativeTabIcons;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Animates our tab icons; vanilla caches the builder's icon, so a changing supplier is not enough. */
@Mixin(CreativeModeTab.class)
public class CreativeModeTabMixin {

    @ModifyReturnValue(method = "getIconItem", at = @At("RETURN"))
    private ItemStack variantvanillablocks$animatedIcon(ItemStack original) {
        return CreativeTabIcons.getIcon((CreativeModeTab) (Object) this, original, Util.getMillis());
    }
}
