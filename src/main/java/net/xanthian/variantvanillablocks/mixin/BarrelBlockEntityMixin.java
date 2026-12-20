package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.xanthian.variantvanillablocks.utils.InventoryTitles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BarrelBlockEntity.class)
public class BarrelBlockEntityMixin {

    @ModifyReturnValue(method = "getDefaultName", at = @At("RETURN"))
    private Component variantvanillablocks$woodTitle(Component original) {
        return InventoryTitles.blockName(((BlockEntity) (Object) this).getBlockState().getBlock(), Blocks.BARREL, original);
    }
}
