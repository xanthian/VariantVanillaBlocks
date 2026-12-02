package net.xanthian.variantvanillablocks;

import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.recipe.ShapedRecipe;
import net.minecraft.test.*;
import net.minecraft.util.Identifier;
import net.xanthian.variantvanillablocks.block.BlockFamily;

public class ConversionGameTests implements FabricGameTest {
    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void showcaseRequiresCreativePlayerAndOperatorPermission(TestContext context) {
        var node = context.getWorld().getServer().getCommandManager().getDispatcher().getRoot().getChild("vvb");
        context.assertTrue(node != null, "Showcase command missing");
        var player = context.createMockCreativeServerPlayerInWorld();
        for (var mode : net.minecraft.world.GameMode.values()) {
            player.changeGameMode(mode);
            context.assertTrue(node.canUse(player.getCommandSource().withLevel(2))
                    == (mode == net.minecraft.world.GameMode.CREATIVE), "Showcase game-mode restriction failed: " + mode);
            context.assertTrue(!node.canUse(player.getCommandSource().withLevel(0)), "Non-operator can use showcase");
        }
        context.assertTrue(!node.canUse(context.getWorld().getServer().getCommandSource().withLevel(4)), "Console can bypass Creative-only requirement");
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void shapedResultsPreserveComponentsAndUnrelatedRecipes(TestContext context) {
        var lookup = context.getWorld().getRegistryManager();
        record Case(net.minecraft.item.Item first, net.minecraft.item.Item second,
                    net.minecraft.item.Item output, net.minecraft.item.Item expected) {}
        for (var test : List.of(
                new Case(net.minecraft.item.Items.SPRUCE_PLANKS, net.minecraft.item.Items.SPRUCE_PLANKS,
                        net.minecraft.item.Items.CHEST, BlockFamily.CHESTS.forWood("spruce").asItem()),
                new Case(net.minecraft.item.Items.OAK_PLANKS, net.minecraft.item.Items.SPRUCE_PLANKS,
                        net.minecraft.item.Items.CHEST, net.minecraft.item.Items.CHEST),
                new Case(net.minecraft.item.Items.STONE, net.minecraft.item.Items.STONE,
                        net.minecraft.item.Items.CHEST, net.minecraft.item.Items.CHEST),
                new Case(net.minecraft.item.Items.SPRUCE_SLAB, net.minecraft.item.Items.BAMBOO_MOSAIC_SLAB,
                        net.minecraft.item.Items.COMPOSTER, net.minecraft.item.Items.COMPOSTER),
                new Case(net.minecraft.item.Items.STRIPPED_SPRUCE_LOG, net.minecraft.item.Items.SPRUCE_WOOD,
                        net.minecraft.item.Items.SMOKER, BlockFamily.SMOKERS.forWood("spruce").asItem()),
                new Case(net.minecraft.item.Items.SPRUCE_PLANKS, net.minecraft.item.Items.SPRUCE_PLANKS,
                        net.minecraft.item.Items.STICK, net.minecraft.item.Items.STICK),
                new Case(net.minecraft.item.Items.SPRUCE_PLANKS, net.minecraft.item.Items.SPRUCE_PLANKS,
                        BlockFamily.CHESTS.forWood("birch").asItem(), BlockFamily.CHESTS.forWood("birch").asItem()))) {
            var result = new ItemStack(test.output(), 3);
            result.set(net.minecraft.component.DataComponentTypes.CUSTOM_NAME, net.minecraft.text.Text.literal("Preserved components"));
            var raw = net.minecraft.recipe.RawShapedRecipe.create(java.util.Map.of('#',
                    net.minecraft.recipe.Ingredient.ofItems(test.first(), test.second())), "##");
            var recipe = new ShapedRecipe("", net.minecraft.recipe.book.CraftingRecipeCategory.MISC, raw, result);
            var input = CraftingRecipeInput.create(2, 1, List.of(new ItemStack(test.first()), new ItemStack(test.second())));
            context.assertTrue(recipe.matches(input, context.getWorld()), "Compatibility recipe fixture did not match");
            var actual = recipe.craft(input, lookup);
            context.assertTrue(actual.isOf(test.expected()) && actual.getCount() == 3
                    && actual.getComponentChanges().equals(result.getComponentChanges()), "Craft result/count/components changed incorrectly: " + test);
        }
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void allVariantRecipesCraftTheirRegisteredOutput(TestContext context) {
        for (BlockFamily family : BlockFamily.values()) {
            family.variants().forEach((id, block) -> {
                var entry = context.getWorld().getRecipeManager().get(id).orElseThrow();
                var recipe = (CraftingRecipe) entry.value();
                var ingredients = recipe.getIngredients();
                var stacks = ingredients.stream().map(ingredient -> ingredient.isEmpty() ? ItemStack.EMPTY : ingredient.getMatchingStacks()[0].copy()).toList();
                int width = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : ingredients.size();
                int height = recipe instanceof ShapedRecipe shaped ? shaped.getHeight() : 1;
                var input = CraftingRecipeInput.create(width, height, stacks);
                context.assertTrue(recipe.matches(input, context.getWorld()), "Variant recipe does not match its ingredients: " + id);
                context.assertTrue(recipe.craft(input, context.getWorld().getRegistryManager()).isOf(block.asItem()), "Wrong variant output: " + id);
            });
        }
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void everyVariantConvertsToItsVanillaBlock(TestContext context) {
        for (BlockFamily family : BlockFamily.values()) {
            var entry = context.getWorld().getRecipeManager().get(Identifier.of(Initialise.MOD_ID, family.path)).orElseThrow();
            var recipe = (CraftingRecipe) entry.value();
            for (var block : family.variants().values()) {
                var input = CraftingRecipeInput.create(1, 1, List.of(new ItemStack(block)));
                context.assertTrue(recipe.matches(input, context.getWorld()), "Missing conversion for " + block);
                var output = recipe.craft(input, context.getWorld().getRegistryManager());
                context.assertTrue(output.isOf(family.vanilla.asItem()) && output.getCount() == 1,
                        "Conversion must return the actual vanilla " + family.path);
            }
        }
        context.complete();
    }
}
