package net.xanthian.variantvanillablocks.utils;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.xanthian.variantvanillablocks.block.Beds;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.block.ExtraVariants;

/** Cached vanilla materials and eligible outputs, populated after VVB registration completes. */
public final class WoodRecipeResults {
    private static final Map<Item, String> MATERIAL_WOODS = new IdentityHashMap<>();
    private static final Map<Item, Map<String, Item>> OUTPUTS = new IdentityHashMap<>();

    public static void initialize() {
        for (String wood : ExtraVariants.WOODS) {
            for (String suffix : new String[] {"planks", "slab", "log", "wood", "stem", "hyphae", "block"}) {
                for (String prefix : new String[] {"", "stripped_"}) {
                    Identifier id = Identifier.ofVanilla(prefix + wood + "_" + suffix);
                    if (Registries.ITEM.containsId(id)) MATERIAL_WOODS.put(Registries.ITEM.get(id), wood);
                }
            }
        }
        for (BlockFamily family : BlockFamily.values()) {
            Map<String, Item> variants = new HashMap<>();
            for (String wood : ExtraVariants.WOODS) variants.put(wood, family.forWood(wood).asItem());
            OUTPUTS.put(family.vanilla.asItem(), Map.copyOf(variants));
        }
        for (DyeColor color : DyeColor.values()) {
            Map<String, Item> variants = new HashMap<>();
            for (String wood : ExtraVariants.WOODS) variants.put(wood, Beds.forWood(wood, color).asItem());
            OUTPUTS.put(Beds.vanilla(color).asItem(), Map.copyOf(variants));
        }
    }

    private WoodRecipeResults() {}

    public static ItemStack resolve(CraftingRecipeInput input, ItemStack result) {
        Map<String, Item> variants = OUTPUTS.get(result.getItem());
        if (variants == null) return result;
        String wood = null;
        for (ItemStack stack : input.getStacks()) {
            String current = MATERIAL_WOODS.get(stack.getItem());
            if (current == null) {
                // Unknown woods supplied by another mod must not select a vanilla-wood variant.
                if (stack.isIn(ItemTags.PLANKS) || stack.isIn(ItemTags.WOODEN_SLABS) || stack.isIn(ItemTags.LOGS)) return result;
                continue;
            }
            if (wood != null && !wood.equals(current)) return result;
            wood = current;
        }
        if (wood == null) return result;
        Item variant = variants.get(wood);
        return variant == null || variant == result.getItem() ? result
                : result.copyComponentsToNewStack(variant, result.getCount());
    }
}
