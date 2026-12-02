package net.xanthian.variantvanillablocks.block;

import java.util.*;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BedItem;
import net.minecraft.item.Item;
import net.minecraft.registry.*;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.xanthian.variantvanillablocks.Initialise;

/** Oak uses vanilla beds; every other frame has all sixteen wool colors. */
public final class Beds {
    public record Variant(String wood, DyeColor color, BedBlock block) { }
    public static final Map<Identifier, Block> MOD_BEDS = new LinkedHashMap<>();
    public static final TagKey<Block> BLOCK_TAG = TagKey.of(RegistryKeys.BLOCK, Identifier.of(Initialise.MOD_ID, "beds"));
    public static final TagKey<Item> ITEM_TAG = TagKey.of(RegistryKeys.ITEM, Identifier.of(Initialise.MOD_ID, "beds"));
    private static final Map<Block, Variant> VARIANTS = new IdentityHashMap<>();

    private Beds() { }

    public static void registerVanillaBeds() {
        for (String wood : ExtraVariants.WOODS) {
            if (wood.equals("oak")) continue;
            for (DyeColor color : DyeColor.values()) {
                Identifier id = Identifier.of(Initialise.MOD_ID, wood + "_" + color.getName() + "_bed");
                BedBlock block = new BedBlock(color, BlockRegistration.forWood(AbstractBlock.Settings.copy(vanilla(color)), wood));
                Registry.register(Registries.BLOCK, id, block);
                Registry.register(Registries.ITEM, id, new BedItem(block, new Item.Settings().maxCount(1)));
                MOD_BEDS.put(id, block);
                VARIANTS.put(block, new Variant(wood, color, block));
                BlockEntityType.BED.addSupportedBlock(block);
            }
        }
    }

    public static BedBlock vanilla(DyeColor color) {
        return (BedBlock) Registries.BLOCK.get(Identifier.ofVanilla(color.getName() + "_bed"));
    }

    public static BedBlock forWood(String wood, DyeColor color) {
        if (wood.equals("oak")) return vanilla(color);
        Block block = MOD_BEDS.get(Identifier.of(Initialise.MOD_ID, wood + "_" + color.getName() + "_bed"));
        if (block == null) throw new IllegalArgumentException("Unknown bed wood: " + wood);
        return (BedBlock) block;
    }

    public static Variant variant(Block block) {
        return VARIANTS.get(block);
    }

    public static TagKey<Item> woodTag(String wood) {
        return TagKey.of(RegistryKeys.ITEM, Identifier.of(Initialise.MOD_ID, wood + "_beds"));
    }
}
