package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.block.CartographyTableBlock;
import net.minecraft.block.BlockState;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.utils.InventoryTitles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Uses the translated wood-specific block name while retaining the original menu and context.
 *
 * @see CartographyTableBlock
 */
@Mixin(CartographyTableBlock.class)
public class CartographyTableBlockMixin {
    @ModifyReturnValue(method = "createScreenHandlerFactory", at = @At("RETURN"))
    private NamedScreenHandlerFactory variantvanillablocks$woodTitle(NamedScreenHandlerFactory original,
                                                                    BlockState state, World world, BlockPos pos) {
        return InventoryTitles.workstation(BlockFamily.CARTOGRAPHY_TABLES, state, original);
    }
}
