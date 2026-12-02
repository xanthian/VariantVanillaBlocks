package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.text.Text;
import net.xanthian.variantvanillablocks.block.Barrels;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Uses the translated block name for barrel inventory titles, including vanilla spruce.
 * Custom names retain precedence through vanilla's container naming logic.
 *
 * @see BarrelBlockEntity
 */
@Mixin(BarrelBlockEntity.class)
public class BarrelBlockEntityMixin {
    @ModifyReturnValue(method = "getContainerName", at = @At("RETURN"))
    private Text variantvanillablocks$woodTitle(Text original) {
        var block = ((BarrelBlockEntity) (Object) this).getCachedState().getBlock();
        return block == Blocks.BARREL || Barrels.MOD_BARRELS.containsValue(block) ? block.getName() : original;
    }
}
