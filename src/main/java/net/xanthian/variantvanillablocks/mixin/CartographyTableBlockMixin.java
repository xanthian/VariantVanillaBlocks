package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CartographyTableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.xanthian.variantvanillablocks.utils.InventoryTitles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CartographyTableBlock.class)
public class CartographyTableBlockMixin {

    @ModifyReturnValue(method = "getMenuProvider", at = @At("RETURN"))
    private MenuProvider variantvanillablocks$woodTitle(MenuProvider original, BlockState state, Level level, BlockPos pos) {
        return InventoryTitles.workstation(state.getBlock(), Blocks.CARTOGRAPHY_TABLE, original);
    }
}
