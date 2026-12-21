package net.xanthian.variantvanillablocks.utils;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.xanthian.variantvanillablocks.block.Beds;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.block.Woods;

import java.util.Arrays;
import java.util.List;

/** Cycles the tab icons through every block and wood, one per second. */
public final class CreativeTabIcons {

    private CreativeTabIcons() {
    }

    public static ItemStack getIcon(CreativeModeTab tab, ItemStack original, long millis) {
        ItemStack[] frames;
        if (tab == ModCreativeModTabs.VVB_TAB.get()) frames = Frames.BLOCKS;
        else if (tab == ModCreativeModTabs.BEDS_TAB.get()) frames = Frames.BEDS;
        else return original;
        return frames[(int) Math.floorMod(millis / 1000, (long) frames.length)];
    }

    /** Built on first display, after registration. The coprime cycle lengths visit every combination. */
    private static final class Frames {
        private static final List<BlockFamily> FAMILIES = Arrays.stream(BlockFamily.values()).filter(family -> !family.isReplaced()).toList();
        private static final ItemStack[] BLOCKS = new ItemStack[FAMILIES.size() * Woods.ALL.size()];
        private static final ItemStack[] BEDS = new ItemStack[DyeColor.values().length * Woods.ALL.size()];

        static {
            for (int i = 0; i < BLOCKS.length; i++) {
                BLOCKS[i] = new ItemStack(FAMILIES.get(i % FAMILIES.size()).forWood(wood(i)));
            }
            for (int i = 0; i < BEDS.length; i++) {
                BEDS[i] = new ItemStack(Beds.forWood(wood(i), DyeColor.values()[i % DyeColor.values().length]));
            }
        }

        private static String wood(int frame) {
            return Woods.ALL.get(frame % Woods.ALL.size());
        }
    }
}
