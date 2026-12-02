package net.xanthian.variantvanillablocks.datagen;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.data.server.recipe.*;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.Items;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.xanthian.variantvanillablocks.block.*;
import net.xanthian.variantvanillablocks.block.ExtraVariants;
import net.xanthian.variantvanillablocks.Initialise;

public class RecipeGenerator extends FabricRecipeProvider {
    public RecipeGenerator(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    public static void offerBarrelRecipe(RecipeExporter exporter, ItemConvertible barrel, ItemConvertible plank, ItemConvertible slab) {
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, barrel, 1)
                .input('P', plank).input('S', slab)
                .pattern("PSP").pattern("P P").pattern("PSP")
                .criterion("has_planks", VanillaRecipeProvider.conditionsFromItem(plank)).criterion("has_wood_slab", VanillaRecipeProvider.conditionsFromItem(slab))
                .offerTo(exporter, Identifier.of(FabricRecipeProvider.getRecipeName(barrel)));
    }

    public static void offerBeehiveRecipe(RecipeExporter exporter, ItemConvertible beehive, ItemConvertible plank) {
        ShapedRecipeJsonBuilder.create(RecipeCategory.MISC, beehive)
                .input('H', Items.HONEYCOMB).input('P', plank)
                .pattern("PPP").pattern("HHH").pattern("PPP")
                .criterion(FabricRecipeProvider.hasItem(Items.HONEYCOMB), FabricRecipeProvider.conditionsFromItem(Items.HONEYCOMB))
                .offerTo(exporter, Identifier.of(FabricRecipeProvider.getRecipeName(beehive)));
    }

    public static void offerBookshelfRecipe(RecipeExporter exporter, ItemConvertible bookshelf, ItemConvertible planks) {
        ShapedRecipeJsonBuilder.create(RecipeCategory.BUILDING_BLOCKS, bookshelf)
                .input('#', planks)
                .input('X', Items.BOOK)
                .pattern("###").pattern("XXX").pattern("###")
                .criterion("has_book", VanillaRecipeProvider.conditionsFromItem(Items.BOOK)).offerTo(exporter);
    }

    public static void offerCartographyTableRecipe(RecipeExporter exporter, ItemConvertible cartographytable, ItemConvertible plank) {
        ShapedRecipeJsonBuilder.create(RecipeCategory.MISC, cartographytable)
                .input('@', Items.PAPER).input('#', plank)
                .pattern("@@").pattern("##").pattern("##")
                .criterion(FabricRecipeProvider.hasItem(Items.PAPER), FabricRecipeProvider.conditionsFromItem(Items.PAPER))
                .offerTo(exporter, Identifier.of(FabricRecipeProvider.getRecipeName(cartographytable)));
    }

    public static void offerChestRecipe(RecipeExporter exporter, ItemConvertible chest, ItemConvertible plank) {
        ShapedRecipeJsonBuilder.create(RecipeCategory.MISC, chest, 1)
                .input('P', plank)
                .pattern("PPP").pattern("P P").pattern("PPP")
                .criterion("has_planks", VanillaRecipeProvider.conditionsFromItem(plank))
                .offerTo(exporter, Identifier.of(FabricRecipeProvider.getRecipeName(chest)));
    }

    public static void offerCustomChestBoatRecipe(RecipeExporter exporter, ItemConvertible chestboat, ItemConvertible boat, TagKey<Item> chest) {
        ShapelessRecipeJsonBuilder.create(RecipeCategory.TRANSPORTATION, chestboat)
                .input(chest).input(boat).group("chest_boat")
                .criterion("has_boat", RecipeProvider.conditionsFromTag(ItemTags.BOATS))
                .offerTo(exporter, Identifier.of(FabricRecipeProvider.getRecipeName(chestboat)));
    }

    public static void offerChiseledBookshelfRecipe(RecipeExporter exporter, ItemConvertible bookshelf, ItemConvertible plank, ItemConvertible slab) {
        ShapedRecipeJsonBuilder.create(RecipeCategory.BUILDING_BLOCKS, bookshelf)
                .input('#', plank).input('X', slab)
                .pattern("###").pattern("XXX").pattern("###")
                .criterion(FabricRecipeProvider.hasItem(Items.BOOK), FabricRecipeProvider.conditionsFromItem(Items.BOOK))
                .offerTo(exporter, Identifier.of(FabricRecipeProvider.getRecipeName(bookshelf)));
    }

    public static void offerComposterRecipe(RecipeExporter exporter, ItemConvertible composter, ItemConvertible slab) {
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, composter)
                .input('#', slab)
                .pattern("# #").pattern("# #").pattern("###")
                .criterion(FabricRecipeProvider.hasItem(slab), FabricRecipeProvider.conditionsFromItem(slab))
                .offerTo(exporter, Identifier.of(FabricRecipeProvider.getRecipeName(composter)));
    }

    public static void offerFletchingTableRecipe(RecipeExporter exporter, ItemConvertible fletchingtable, ItemConvertible plank) {
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, fletchingtable)
                .input('@', Items.FLINT).input('#', plank)
                .pattern("@@").pattern("##").pattern("##")
                .criterion(FabricRecipeProvider.hasItem(Items.FLINT), FabricRecipeProvider.conditionsFromItem(Items.FLINT))
                .offerTo(exporter, Identifier.of(FabricRecipeProvider.getRecipeName(fletchingtable)));
    }

    public static void offerGrindstoneRecipe(RecipeExporter exporter, ItemConvertible grindstone, ItemConvertible plank, ItemConvertible stoneSlab) {
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, grindstone)
                .input('I', Items.STICK).input('-', stoneSlab).input('#', plank)
                .pattern("I-I").pattern("# #")
                .criterion(FabricRecipeProvider.hasItem(stoneSlab), FabricRecipeProvider.conditionsFromItem(stoneSlab))
                .offerTo(exporter, Identifier.of(FabricRecipeProvider.getRecipeName(grindstone)));
    }

    public static void offerLecternRecipe(RecipeExporter exporter, ItemConvertible lectern, ItemConvertible slab, ItemConvertible bookshelf) {
        ShapedRecipeJsonBuilder.create(RecipeCategory.REDSTONE, lectern)
                .input('B', bookshelf).input('S', slab)
                .pattern("SSS").pattern(" B ").pattern(" S ")
                .criterion(FabricRecipeProvider.hasItem(Items.BOOK), FabricRecipeProvider.conditionsFromItem(Items.BOOK))
                .offerTo(exporter, Identifier.of(FabricRecipeProvider.getRecipeName(lectern)));
    }

    public static void offerSmithingTableRecipe(RecipeExporter exporter, ItemConvertible smithingtable, ItemConvertible plank) {
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, smithingtable)
                .input('#', plank).input('@', Items.IRON_INGOT)
                .pattern("@@").pattern("##").pattern("##")
                .criterion("has_iron_ingot", VanillaRecipeProvider.conditionsFromItem(Items.IRON_INGOT))
                .offerTo(exporter, Identifier.of(FabricRecipeProvider.getRecipeName(smithingtable)));
    }

    public static void offerSmokerRecipe(RecipeExporter exporter, ItemConvertible smoker, TagKey<Item> log) {
        ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, smoker)
                .input('#', log).input('X', Blocks.FURNACE)
                .pattern(" # ").pattern("#X#").pattern(" # ")
                .criterion("has_furnace", VanillaRecipeProvider.conditionsFromItem(Blocks.FURNACE))
                .offerTo(exporter);
    }

    private static void offerUncraftingRecipe(RecipeExporter exporter, BlockFamily family) {
        RecipeCategory category = switch (family) {
            case BOOKSHELVES, CHISELED_BOOKSHELVES -> RecipeCategory.BUILDING_BLOCKS;
            case LECTERNS, CRAFTERS, PISTONS, STICKY_PISTONS, NOTE_BLOCKS -> RecipeCategory.REDSTONE;
            default -> RecipeCategory.DECORATIONS;
        };
        ShapelessRecipeJsonBuilder.create(category, family.vanilla)
                .input(Ingredient.ofItems(family.variants().values().stream().map(Block::asItem).toArray(Item[]::new)))
                .criterion("has_variant_item", conditionsFromTag(family.itemTag))
                .offerTo(exporter, Identifier.of(Initialise.MOD_ID, family.path));
    }
    @Override
    public void generate(RecipeExporter exporter) {
        RecipeChecks.run();
        offerBedRecipes(exporter);
        offerVariantRecipes(exporter);

        // Chest Minecart
        ShapelessRecipeJsonBuilder.create(RecipeCategory.MISC, Items.CHEST_MINECART, 1)
                .input(BlockFamily.CHESTS.itemTag).input(Items.MINECART)
                .criterion("has_minecart", VanillaRecipeProvider.conditionsFromItem(Items.MINECART))
                .offerTo(exporter, Identifier.of(Initialise.MOD_ID, "chest_minecart"));
        // Hopper
        ShapedRecipeJsonBuilder.create(RecipeCategory.REDSTONE, Items.HOPPER, 1)
                .input('I', Items.IRON_INGOT).input('C', BlockFamily.CHESTS.itemTag)
                .pattern("I I").pattern("ICI").pattern(" I ")
                .criterion("has_iron_ingot", VanillaRecipeProvider.conditionsFromItem(Items.IRON_INGOT))
                .offerTo(exporter, Identifier.of(Initialise.MOD_ID, "hopper"));

        // Shulker Box
        ShapedRecipeJsonBuilder.create(RecipeCategory.MISC, Items.SHULKER_BOX, 1)
                .input('-', Items.SHULKER_SHELL).input('#', BlockFamily.CHESTS.itemTag)
                .pattern(" - ").pattern(" # ").pattern(" - ")
                .criterion("has_shulker_shell", VanillaRecipeProvider.conditionsFromItem(Items.SHULKER_SHELL))
                .offerTo(exporter, Identifier.of(Initialise.MOD_ID, "shulker_box"));

        for (BlockFamily family : BlockFamily.values()) offerUncraftingRecipe(exporter, family);
    }

    private static void offerBedRecipes(RecipeExporter exporter) {
        Beds.MOD_BEDS.forEach((id, block) -> {
            var bed = Beds.variant(block);
            String color = bed.color().getName();
            Item planks = Registries.ITEM.get(Identifier.ofVanilla(bed.wood() + "_planks"));
            Item wool = Registries.ITEM.get(Identifier.ofVanilla(color + "_wool"));
            Item dye = Registries.ITEM.get(Identifier.ofVanilla(color + "_dye"));
            ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, block)
                    .pattern("WWW").pattern("PPP").input('W', wool).input('P', planks).group(bed.wood() + "_bed")
                    .criterion("has_wool", conditionsFromItem(wool)).offerTo(exporter, id);
            Item[] otherColors = Arrays.stream(DyeColor.values()).filter(other -> other != bed.color())
                    .map(other -> Beds.forWood(bed.wood(), other).asItem()).toArray(Item[]::new);
            ShapelessRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, block)
                    .input(Ingredient.ofItems(otherColors)).input(dye).group(bed.wood() + "_bed")
                    .criterion("has_bed", conditionsFromTag(Beds.woodTag(bed.wood())))
                    .offerTo(exporter, id.withSuffixedPath("_from_dye"));
        });
        for (DyeColor color : DyeColor.values()) {
            Item[] variants = Arrays.stream(ExtraVariants.WOODS).filter(wood -> !wood.equals("oak"))
                    .map(wood -> Beds.forWood(wood, color).asItem()).toArray(Item[]::new);
            ShapelessRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, Beds.vanilla(color))
                    .input(Ingredient.ofItems(variants))
                    .criterion("has_bed", conditionsFromTag(Beds.ITEM_TAG))
                    .offerTo(exporter, Identifier.of(Initialise.MOD_ID, color.getName() + "_bed"));
        }
    }

    private static void offerVariantRecipes(RecipeExporter exporter) {
        for (BlockFamily family : BlockFamily.values()) {
            family.variants().forEach((id, block) -> {
                String wood = id.getPath().substring(0, id.getPath().length() - family.path.length() - 1);
                Item planks = Registries.ITEM.get(Identifier.ofVanilla(wood + "_planks"));
                Item slab = Registries.ITEM.get(Identifier.ofVanilla(wood + "_slab"));
                switch (family) {
                    case BARRELS -> offerBarrelRecipe(exporter, block, planks, slab);
                    case NOTE_BLOCKS -> ShapedRecipeJsonBuilder.create(RecipeCategory.REDSTONE, block)
                            .pattern("PPP").pattern("PRP").pattern("PPP").input('P', planks).input('R', Items.REDSTONE)
                            .criterion("has_redstone", conditionsFromItem(Items.REDSTONE)).offerTo(exporter);
                    case JUKEBOXES -> ShapedRecipeJsonBuilder.create(RecipeCategory.REDSTONE, block)
                            .pattern("PPP").pattern("PDP").pattern("PPP").input('P', planks).input('D', Items.DIAMOND)
                            .criterion("has_diamond", conditionsFromItem(Items.DIAMOND)).offerTo(exporter);
                    case BEEHIVES -> offerBeehiveRecipe(exporter, block, planks);
                    case BOOKSHELVES -> offerBookshelfRecipe(exporter, block, planks);
                    case CARTOGRAPHY_TABLES -> offerCartographyTableRecipe(exporter, block, planks);
                    case CHESTS -> offerChestRecipe(exporter, block, planks);
                    case CHISELED_BOOKSHELVES -> offerChiseledBookshelfRecipe(exporter, block, planks, slab);
                    case COMPOSTERS -> offerComposterRecipe(exporter, block, slab);
                    case CRAFTING_TABLES -> offer2x2CompactingRecipe(exporter, RecipeCategory.MISC, block, planks);
                    case FLETCHING_TABLES -> offerFletchingTableRecipe(exporter, block, planks);
                    case GRINDSTONES -> offerGrindstoneRecipe(exporter, block, planks,
                            wood.equals("crimson") || wood.equals("warped") ? Blocks.BLACKSTONE_SLAB : Blocks.STONE_SLAB);
                    case LECTERNS -> offerLecternRecipe(exporter, block, slab, BlockFamily.BOOKSHELVES.forWood(wood));
                    case SMITHING_TABLES -> offerSmithingTableRecipe(exporter, block, planks);
                    case SMOKERS -> offerSmokerRecipe(exporter, block, wood.equals("bamboo") ? ExtraVariants.BAMBOO_LOGS
                            : TagKey.of(RegistryKeys.ITEM, Identifier.ofVanilla(wood + (wood.equals("crimson") || wood.equals("warped") ? "_stems" : "_logs"))));
                    case LOOMS -> ShapedRecipeJsonBuilder.create(RecipeCategory.DECORATIONS, block)
                            .pattern("SS").pattern("PP").input('S', Items.STRING).input('P', planks)
                            .criterion("has_string", conditionsFromItem(Items.STRING)).offerTo(exporter);
                    case CRAFTERS -> ShapedRecipeJsonBuilder.create(RecipeCategory.REDSTONE, block)
                            .pattern("III").pattern("ITI").pattern("RDR")
                            .input('I', Items.IRON_INGOT).input('T', BlockFamily.CRAFTING_TABLES.forWood(wood))
                            .input('R', Items.REDSTONE).input('D', Items.DROPPER)
                            .criterion("has_crafting_table", conditionsFromItem(BlockFamily.CRAFTING_TABLES.forWood(wood))).offerTo(exporter);
                    case PISTONS -> ShapedRecipeJsonBuilder.create(RecipeCategory.REDSTONE, block)
                            .pattern("PPP").pattern("CIC").pattern("CRC")
                            .input('P', planks).input('C', Items.COBBLESTONE).input('I', Items.IRON_INGOT).input('R', Items.REDSTONE)
                            .criterion("has_redstone", conditionsFromItem(Items.REDSTONE)).offerTo(exporter);
                    case STICKY_PISTONS -> ShapelessRecipeJsonBuilder.create(RecipeCategory.REDSTONE, block)
                            .input(BlockFamily.PISTONS.forWood(wood)).input(Items.SLIME_BALL)
                            .criterion("has_piston", conditionsFromItem(BlockFamily.PISTONS.forWood(wood))).offerTo(exporter);
                }
            });
        }
        for (String wood : ExtraVariants.WOODS) {
            if (wood.equals("crimson") || wood.equals("warped")) continue;
            boolean bamboo = wood.equals("bamboo");
            Item boat = Registries.ITEM.get(Identifier.ofVanilla(wood + (bamboo ? "_raft" : "_boat")));
            Item chestBoat = Registries.ITEM.get(Identifier.ofVanilla(wood + (bamboo ? "_chest_raft" : "_chest_boat")));
            offerCustomChestBoatRecipe(exporter, chestBoat, boat, BlockFamily.CHESTS.itemTag);
        }
    }
}
