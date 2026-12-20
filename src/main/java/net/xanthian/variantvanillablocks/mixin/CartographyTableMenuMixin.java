package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.Block;
import net.xanthian.variantvanillablocks.utils.WorkstationBlocks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CartographyTableMenu.class)
public abstract class CartographyTableMenuMixin {

    @Shadow
    @Final
    private ContainerLevelAccess access;

    @ModifyExpressionValue(method = "stillValid", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/Blocks;CARTOGRAPHY_TABLE:Lnet/minecraft/world/level/block/Block;"))
    private Block variantvanillablocks$expected(Block original) {
        return WorkstationBlocks.expected(access, original);
    }
}
