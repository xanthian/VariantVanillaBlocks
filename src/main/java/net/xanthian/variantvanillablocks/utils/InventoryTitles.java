package net.xanthian.variantvanillablocks.utils;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.Text;
import net.xanthian.variantvanillablocks.block.BlockFamily;

/** Shares translated block names with inventory screens without changing their menu factories. */
public final class InventoryTitles {
    private InventoryTitles() { }

    public static Text blockName(BlockFamily family, Block block, Text original) {
        return block == family.vanilla || family.variants().containsValue(block) ? block.getName() : original;
    }

    public static NamedScreenHandlerFactory workstation(BlockFamily family, BlockState state,
                                                         NamedScreenHandlerFactory original) {
        if (original == null) return null;
        String key = family == BlockFamily.CRAFTING_TABLES ? "container.crafting" : "container." + family.path;
        if (!original.getDisplayName().equals(Text.translatable(key))) return original;
        Text name = blockName(family, state.getBlock(), original.getDisplayName());
        return new SimpleNamedScreenHandlerFactory(original, name);
    }
}
