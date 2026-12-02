package net.xanthian.variantvanillablocks.datagen;

import java.util.*;
import java.util.List;
import net.minecraft.item.*;
import net.minecraft.recipe.*;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.xanthian.variantvanillablocks.block.ExtraVariants;
import net.xanthian.variantvanillablocks.command.ShowcaseCommand;
import net.xanthian.variantvanillablocks.Initialise;

/** Run under Fabric datagen so the actual recipe mixin is exercised. */
final class RecipeChecks {
    static void run() {
        checkShowcase();
        for (String kind : List.of("crafting_table", "loom", "piston", "composter")) {
            boolean slabs = kind.equals("composter");
            Item vanilla = Registries.ITEM.get(Identifier.ofVanilla(kind));
            ShapedRecipe recipe = new ShapedRecipe("", CraftingRecipeCategory.MISC,
                    RawShapedRecipe.create(Map.of('#', Ingredient.ofItems(Arrays.stream(ExtraVariants.WOODS)
                            .map(wood -> Registries.ITEM.get(Identifier.ofVanilla(wood + (slabs ? "_slab" : "_planks"))))
                            .toArray(Item[]::new))), "##", "##"), new ItemStack(vanilla));
            for (String wood : ExtraVariants.WOODS) {
                Item material = Registries.ITEM.get(Identifier.ofVanilla(wood + (slabs ? "_slab" : "_planks")));
                Identifier variant = Identifier.of(Initialise.MOD_ID, wood + "_" + kind);
                Item expected = Registries.ITEM.containsId(variant) ? Registries.ITEM.get(variant) : vanilla;
                check(recipe, List.of(new ItemStack(material), new ItemStack(material), new ItemStack(material), new ItemStack(material)), expected);
                for (String other : ExtraVariants.WOODS) {
                    if (other.equals(wood)) continue;
                    Item mixed = Registries.ITEM.get(Identifier.ofVanilla(other + (slabs ? "_slab" : "_planks")));
                    check(recipe, List.of(new ItemStack(mixed), new ItemStack(material), new ItemStack(material), new ItemStack(material)), vanilla);
                }
            }
        }
    }
    private static void checkShowcase() {

        var origin = new BlockPos(100, 64, -100);
        var types = ShowcaseCommand.TYPES;
        var woods = ShowcaseCommand.WOODS;
        var plan = ShowcaseCommand.plan(origin, types);
        if (plan.size() != types.size() * woods.size()) throw new IllegalStateException("Incomplete showcase");
        for (int row = 0; row < types.size(); row++) {
            var line = ShowcaseCommand.plan(origin, List.of(types.get(row)));
            for (int column = 0; column < woods.size(); column++) {
                var state = plan.get(origin.add(column, row, row));
                if (!Objects.equals(state, line.get(origin.add(column, 0, 0)))) throw new IllegalStateException("Showcase row mismatch");
                var id = Registries.BLOCK.getId(state.getBlock());
                if (id.getNamespace().equals(Initialise.MOD_ID) && !id.getPath().equals(woods.get(column) + "_" + types.get(row))) {
                    throw new IllegalStateException("Showcase wood order mismatch: " + id);
                }
            }
        }
    }
    private static void check(ShapedRecipe recipe, List<ItemStack> stacks, Item expected) {
        CraftingRecipeInput input = CraftingRecipeInput.create(2, 2, stacks);
        if (!recipe.matches(input, null) || !recipe.craft(input, null).isOf(expected)) {
            throw new IllegalStateException("Wood recipe failed for " + stacks + "; expected " + expected);
        }
    }
}
