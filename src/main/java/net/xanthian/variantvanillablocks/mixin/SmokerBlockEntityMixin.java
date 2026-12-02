package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.block.entity.SmokerBlockEntity;
import net.minecraft.text.Text;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.utils.InventoryTitles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Names smoker inventories after their wood while preserving vanilla custom-name precedence.
 *
 * @see SmokerBlockEntity
 */
@Mixin(SmokerBlockEntity.class)
public class SmokerBlockEntityMixin {
    @ModifyReturnValue(method = "getContainerName", at = @At("RETURN"))
    private Text variantvanillablocks$woodTitle(Text original) {
        return InventoryTitles.blockName(BlockFamily.SMOKERS,
                ((SmokerBlockEntity) (Object) this).getCachedState().getBlock(), original);
    }
}
