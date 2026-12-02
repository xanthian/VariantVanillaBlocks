package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.block.entity.CrafterBlockEntity;
import net.minecraft.text.Text;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.utils.InventoryTitles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Names crafter inventories after their wood while preserving vanilla custom-name precedence.
 *
 * @see CrafterBlockEntity
 */
@Mixin(CrafterBlockEntity.class)
public class CrafterBlockEntityMixin {
    @ModifyReturnValue(method = "getContainerName", at = @At("RETURN"))
    private Text variantvanillablocks$woodTitle(Text original) {
        return InventoryTitles.blockName(BlockFamily.CRAFTERS,
                ((CrafterBlockEntity) (Object) this).getCachedState().getBlock(), original);
    }
}
