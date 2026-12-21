package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.xanthian.variantvanillablocks.Initialise;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Names our large chests after their wood, Every Compat's included, where vanilla says "Large Chest". */
@Mixin(ChestBlock.class)
public abstract class ChestBlockMixin {

    @ModifyReturnValue(method = "getMenuProvider", at = @At("RETURN"))
    private MenuProvider variantvanillablocks$nameLargeChest(MenuProvider original) {
        Block block = (Block) (Object) this;
        // Only vanilla's default title is replaced, so custom names still win.
        if (original != null && BlockFamily.of(block) == BlockFamily.CHESTS
                && original.getDisplayName().getContents() instanceof TranslatableContents title
                && title.getKey().equals("container.chestDouble")) {
            return new SimpleMenuProvider(original,
                    Component.translatable("container." + Initialise.MOD_ID + ".large_chest", block.getName()));
        }
        return original;
    }
}