package net.xanthian.variantvanillablocks.utils;

import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.level.block.Block;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import org.jetbrains.annotations.Nullable;

/** Uses block names as inventory titles, including on the vanilla blocks. */
public final class InventoryTitles {

    private InventoryTitles() {
    }

    public static Component blockName(Block block, Block vanilla, Component original) {
        return block == vanilla || BlockFamily.isVariant(block, vanilla) ? block.getName() : original;
    }

    @Nullable
    public static MenuProvider workstation(Block block, Block vanilla, @Nullable MenuProvider original) {
        if (original == null || block != vanilla && !BlockFamily.isVariant(block, vanilla)) return original;
        return new SimpleMenuProvider(original, block.getName());
    }
}
