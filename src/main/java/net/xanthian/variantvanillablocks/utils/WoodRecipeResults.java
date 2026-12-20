package net.xanthian.variantvanillablocks.utils;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import net.xanthian.variantvanillablocks.block.Beds;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.block.Woods;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Vanilla's any-wood recipes and the per-wood recipes both match uniform wood, so the result is settled here:
 * a single known wood gives its variant, anything else keeps the vanilla block.
 */
public final class WoodRecipeResults {

    private static final Map<Item, String> MATERIALS = new IdentityHashMap<>();
    private static final Map<Item, Map<String, Item>> OUTPUTS = new IdentityHashMap<>();

    private WoodRecipeResults() {
    }

    public static void initialise() {
        for (String wood : Woods.ALL) {
            for (String suffix : List.of("planks", "slab", "log", "wood", "stem", "hyphae", "block")) {
                for (String prefix : List.of("", "stripped_")) {
                    ResourceLocation id = ResourceLocation.withDefaultNamespace(prefix + wood + "_" + suffix);
                    if (ForgeRegistries.ITEMS.containsKey(id)) MATERIALS.put(ForgeRegistries.ITEMS.getValue(id), wood);
                }
            }
        }
        for (BlockFamily family : BlockFamily.values()) {
            // Variant Sticks and Stuff crafts its own grindstones, so ours must not replace its results.
            if (family == BlockFamily.GRINDSTONES && ModList.get().isLoaded("vsas")) continue;
            Map<String, Item> variants = new HashMap<>();
            for (String wood : Woods.ALL) variants.put(wood, family.forWood(wood).asItem());
            OUTPUTS.put(family.vanilla.asItem(), variants);
        }
        for (DyeColor colour : DyeColor.values()) {
            Map<String, Item> variants = new HashMap<>();
            for (String wood : Woods.ALL) variants.put(wood, Beds.forWood(wood, colour).asItem());
            OUTPUTS.put(Beds.vanilla(colour).asItem(), variants);
        }
    }

    /** Adds another mod's wood, so that its blocks win over vanilla's any-wood recipes too. */
    public static void addMaterial(String wood, Item material) {
        MATERIALS.putIfAbsent(material, wood);
    }

    public static void addVariant(String wood, BlockFamily family, Item variant) {
        Map<String, Item> variants = OUTPUTS.get(family.vanilla.asItem());
        if (variants != null) variants.put(wood, variant);
    }

    public static ItemStack resolve(CraftingContainer container, ItemStack result) {
        Map<String, Item> variants = OUTPUTS.get(result.getItem());
        if (variants == null) return result;
        String wood = null;
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            String current = MATERIALS.get(stack.getItem());
            if (current == null) {
                // Another mod's wood must not select a vanilla wood variant.
                if (stack.is(ItemTags.PLANKS) || stack.is(ItemTags.WOODEN_SLABS) || stack.is(ItemTags.LOGS)) return result;
                continue;
            }
            if (wood != null && !wood.equals(current)) return result;
            wood = current;
        }
        Item variant = wood == null ? result.getItem() : variants.getOrDefault(wood, result.getItem());
        if (variant == result.getItem()) return result;
        ItemStack replacement = new ItemStack(variant, result.getCount());
        replacement.setTag(result.getTag());
        return replacement;
    }
}
