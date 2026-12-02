package net.xanthian.variantvanillablocks.utils;

import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DyeColor;
import net.xanthian.variantvanillablocks.block.Beds;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.block.ExtraVariants;

/** Cached icon frames, selected by elapsed time so animation does not depend on frame rate. */
public final class CreativeTabIcons {
    private CreativeTabIcons() { }

    public static ItemStack getIcon(ItemGroup group, ItemStack original, long elapsedMillis) {
        ItemStack[] frames;
        if (group == ModCreativeTab.ITEM_GROUP) frames = Frames.BLOCKS;
        else if (group == ModCreativeTab.BED_ITEM_GROUP) frames = Frames.BEDS;
        else return original;
        return frames[(int) Math.floorMod(elapsedMillis / 1000, frames.length)];
    }

    /** Initialized on first display, after block and item registration has completed. */
    private static final class Frames {
        private static final ItemStack[] BLOCKS = blocks();
        private static final ItemStack[] BEDS = beds();

        private static ItemStack[] blocks() {
            var families = BlockFamily.values();
            var woods = ExtraVariants.WOODS;
            var frames = new ItemStack[families.length * woods.length];
            // The coprime cycle lengths visit every combination while changing both each frame.
            for (int i = 0; i < frames.length; i++) {
                frames[i] = new ItemStack(families[i % families.length].forWood(woods[i % woods.length]));
            }
            return frames;
        }

        private static ItemStack[] beds() {
            var colors = DyeColor.values();
            var woods = ExtraVariants.WOODS;
            var frames = new ItemStack[colors.length * woods.length];
            for (int i = 0; i < frames.length; i++) {
                frames[i] = new ItemStack(Beds.forWood(woods[i % woods.length], colors[i % colors.length]));
            }
            return frames;
        }
    }
}
