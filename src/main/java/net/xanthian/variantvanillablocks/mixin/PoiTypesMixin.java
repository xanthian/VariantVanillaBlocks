package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.xanthian.variantvanillablocks.utils.ModPOITypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** Villagers and bees treat variants as the point of interest of their vanilla block. */
@Mixin(PoiTypes.class)
public class PoiTypesMixin {

    @ModifyReturnValue(method = "forState", at = @At("RETURN"))
    private static Optional<Holder<PoiType>> variantvanillablocks$forState(Optional<Holder<PoiType>> original, BlockState state) {
        if (original.isPresent()) return original;
        BlockState vanilla = ModPOITypes.vanillaState(state);
        return vanilla == null ? original : PoiTypes.forState(vanilla);
    }

    @ModifyReturnValue(method = "hasPoi", at = @At("RETURN"))
    private static boolean variantvanillablocks$hasPoi(boolean original, BlockState state) {
        if (original) return true;
        BlockState vanilla = ModPOITypes.vanillaState(state);
        return vanilla != null && PoiTypes.hasPoi(vanilla);
    }
}
