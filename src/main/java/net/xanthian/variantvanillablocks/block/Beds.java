package net.xanthian.variantvanillablocks.block;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BedItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.xanthian.variantvanillablocks.renderer.BedRenderers;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Vanilla beds represent oak; every other wood has all sixteen wool colours. */
public final class Beds {

    /** Registered variants, keyed by wood name and then colour. */
    public static final Map<String, Map<DyeColor, RegistryObject<Block>>> VARIANTS = new LinkedHashMap<>();

    static {
        for (String wood : Woods.ALL) {
            if (wood.equals("oak")) continue;
            Map<DyeColor, RegistryObject<Block>> colours = new LinkedHashMap<>();
            for (DyeColor colour : DyeColor.values()) {
                String name = wood + "_" + colour.getName() + "_bed";
                RegistryObject<Block> bed = BlockRegistration.BLOCKS.register(name, () -> new VariantBed(wood, colour));
                BlockRegistration.ITEMS.register(name, () -> new VariantBedItem(bed.get()));
                colours.put(colour, bed);
            }
            VARIANTS.put(wood, colours);
        }
    }

    private Beds() {
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }

    public static Block vanilla(DyeColor colour) {
        return ForgeRegistries.BLOCKS.getValue(ResourceLocation.withDefaultNamespace(colour.getName() + "_bed"));
    }

    public static Block forWood(String wood, DyeColor colour) {
        return wood.equals("oak") ? vanilla(colour) : VARIANTS.get(wood).get(colour).get();
    }

    /** The bed's wood, or null for beds which are not ours. */
    @Nullable
    public static String woodOf(Block block) {
        return block instanceof VariantBed bed ? bed.wood : null;
    }

    private static final class VariantBed extends BedBlock {
        private final String wood;

        private VariantBed(String wood, DyeColor colour) {
            super(colour, BlockRegistration.properties(vanilla(colour), wood));
            this.wood = wood;
        }
    }

    private static final class VariantBedItem extends BedItem {
        private VariantBedItem(Block block) {
            super(block, new Item.Properties().stacksTo(1));
        }

        @Override
        public void initializeClient(Consumer<IClientItemExtensions> consumer) {
            consumer.accept(BedRenderers.itemExtensions());
        }
    }
}
