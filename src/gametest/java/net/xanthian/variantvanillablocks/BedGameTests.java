package net.xanthian.variantvanillablocks;

import java.util.*;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.*;
import net.minecraft.block.entity.*;
import net.minecraft.block.enums.BedPart;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.*;
import net.minecraft.recipe.*;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.test.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.GameMode;
import net.minecraft.world.poi.PointOfInterestTypes;
import net.xanthian.variantvanillablocks.block.*;
import net.xanthian.variantvanillablocks.command.ShowcaseCommand;

public class BedGameTests implements FabricGameTest {
    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void halvesDropsSavedColorsAndHomes(TestContext context) {
        var world = context.getWorld();
        BlockPos foot = new BlockPos(3, 2, 3);
        var player = context.createMockPlayer(GameMode.SURVIVAL);
        context.assertTrue(Beds.MOD_BEDS.size() == 160, "Expected ten woods and sixteen wool colors");
        for (Block block : Beds.MOD_BEDS.values()) {
            var bed = Beds.variant(block);
            context.assertTrue(block.asItem().getMaxCount() == 1 && block.asItem() instanceof BedItem, "Bed needs vanilla item placement and stack size");
            context.assertTrue(block.getDefaultState().isIn(BlockTags.BEDS) && new ItemStack(block).isIn(ItemTags.BEDS), "Missing vanilla bed tags");
            for (Direction facing : Direction.Type.HORIZONTAL) {
                BlockPos head = foot.offset(facing);
                var state = block.getDefaultState().with(BedBlock.FACING, facing);
                context.setBlockState(foot, state);
                block.onPlaced(world, context.getAbsolutePos(foot), state, player, new ItemStack(block));
                context.expectBlock(block, head);
                context.expectBlockProperty(foot, BedBlock.PART, BedPart.FOOT);
                context.expectBlockProperty(head, BedBlock.PART, BedPart.HEAD);
                var entity = (BedBlockEntity) context.getBlockEntity(head);
                context.assertTrue(entity.getColor() == bed.color() && BlockEntityType.BED.supports(context.getBlockState(head)), "Unsupported bed entity or wrong color");
                context.assertTrue(PointOfInterestTypes.getTypeForState(context.getBlockState(head)).orElseThrow().matchesKey(PointOfInterestTypes.HOME), "Head must be a villager home");
                context.assertTrue(PointOfInterestTypes.getTypeForState(context.getBlockState(foot)).isEmpty(), "Foot must not be a second home");
                var saved = entity.createNbtWithIdentifyingData(world.getRegistryManager());
                var loaded = (BedBlockEntity) BlockEntity.createFromNbt(context.getAbsolutePos(head), context.getBlockState(head), saved, world.getRegistryManager());
                context.assertTrue(loaded != null && loaded.getColor() == bed.color() && loaded.getCachedState().isOf(block), "Bed color/wood lost after loading");
                world.breakBlock(context.getAbsolutePos(foot), true);
                context.expectBlock(Blocks.AIR, head);
                int drops = context.getEntities(EntityType.ITEM).stream().filter(item -> item.getStack().isOf(block.asItem())).mapToInt(item -> item.getStack().getCount()).sum();
                context.assertTrue(drops == 1, "A whole bed must drop exactly once: " + bed + " " + facing + " got " + drops);
                context.killAllEntities();
            }
        }
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void craftingMixedPlanksDyeAndVanillaConversions(TestContext context) {
        var world = context.getWorld();
        for (String wood : ExtraVariants.WOODS) {
            Item planks = Registries.ITEM.get(Identifier.ofVanilla(wood + "_planks"));
            for (DyeColor color : DyeColor.values()) {
                Item wool = Registries.ITEM.get(Identifier.ofVanilla(color.getName() + "_wool"));
                var input = CraftingRecipeInput.create(3, 2, List.of(new ItemStack(wool), new ItemStack(wool), new ItemStack(wool), new ItemStack(planks), new ItemStack(planks), new ItemStack(planks)));
                expectCraft(context, input, Beds.forWood(wood, color).asItem());
                Item mixed = wood.equals("oak") ? Items.BIRCH_PLANKS : Items.OAK_PLANKS;
                var mixedInput = CraftingRecipeInput.create(3, 2, List.of(new ItemStack(wool), new ItemStack(wool), new ItemStack(wool), new ItemStack(planks), new ItemStack(mixed), new ItemStack(planks)));
                expectCraft(context, mixedInput, Beds.vanilla(color).asItem());
                DyeColor otherColor = DyeColor.byId((color.getId() + 1) % DyeColor.values().length);
                Item otherWool = Registries.ITEM.get(Identifier.ofVanilla(otherColor.getName() + "_wool"));
                var mixedWool = CraftingRecipeInput.create(3, 2, List.of(new ItemStack(wool), new ItemStack(otherWool), new ItemStack(wool),
                        new ItemStack(planks), new ItemStack(planks), new ItemStack(planks)));
                context.assertTrue(world.getRecipeManager().getFirstMatch(RecipeType.CRAFTING, mixedWool, world).isEmpty(), "Mixed wool colors must not craft a bed");
                if (wood.equals("oak")) continue;
                var convert = CraftingRecipeInput.create(1, 1, List.of(new ItemStack(Beds.forWood(wood, color))));
                expectCraft(context, convert, Beds.vanilla(color).asItem());
                for (DyeColor target : DyeColor.values()) {
                    Item dye = Registries.ITEM.get(Identifier.ofVanilla(target.getName() + "_dye"));
                    var dyeInput = CraftingRecipeInput.create(2, 1, List.of(new ItemStack(Beds.forWood(wood, color)), new ItemStack(dye)));
                    if (target == color) context.assertTrue(world.getRecipeManager().getFirstMatch(RecipeType.CRAFTING, dyeInput, world).isEmpty(), "Same-color dye should not be wasted");
                    else expectCraft(context, dyeInput, Beds.forWood(wood, target).asItem());
                }
            }
        }
        var plan = ShowcaseCommand.bedPlan(BlockPos.ORIGIN);
        context.assertTrue(plan.size() == 352, "Showcase must contain 176 whole beds");
        plan.forEach((pos, state) -> {
            if (state.get(BedBlock.PART) == BedPart.FOOT) {
                context.assertTrue(pos.getY() == pos.getZ(), "Bed rows must step one block back and up");
                var other = plan.get(pos.south());
                context.assertTrue(other.isOf(state.getBlock()) && other.get(BedBlock.PART) == BedPart.HEAD, "Showcase halves mismatch");
            }
        });
        context.assertTrue(plan.keySet().stream().mapToInt(BlockPos::getX).max().orElseThrow() == 20
                && plan.keySet().stream().mapToInt(BlockPos::getZ).max().orElseThrow() == 16
                && plan.keySet().stream().mapToInt(BlockPos::getY).max().orElseThrow() == 15, "Showcase must check the full 21 wide x 16 high x 17 deep area");
        var blockPlan = ShowcaseCommand.plan(BlockPos.ORIGIN, ShowcaseCommand.TYPES);
        context.assertTrue(blockPlan.size() == ShowcaseCommand.TYPES.size() * ShowcaseCommand.WOODS.size(), "Showcase must retain all block and wood combinations");
        blockPlan.keySet().forEach(pos -> context.assertTrue(pos.getY() == pos.getZ(), "Block rows must step one block back and up"));
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void sleepingAndSpawnPoint(TestContext context) {
        var world = context.getWorld();
        var player = context.createMockCreativeServerPlayerInWorld();
        BlockPos foot = new BlockPos(3, 2, 3);
        BlockPos head = foot.north();
        for (int x = 1; x <= 5; x++) for (int z = 1; z <= 5; z++) context.setBlockState(new BlockPos(x, 1, z), Blocks.STONE);
        for (Block block : Beds.MOD_BEDS.values()) {
            context.useNightTime();
            world.calculateAmbientDarkness();
            context.assertTrue(!world.isDay(), "Sleep test must be running at night");
            var state = block.getDefaultState().with(BedBlock.FACING, Direction.NORTH);
            context.setBlockState(foot, state);
            block.onPlaced(world, context.getAbsolutePos(foot), state, player, new ItemStack(block));
            var position = context.getAbsolutePos(head);
            player.refreshPositionAndAngles(position.getX() + 0.5, position.getY() + 1, position.getZ() + 0.5, 0, 0);
            var result = player.trySleep(position);
            context.assertTrue(result.right().isPresent() && player.isSleeping(), "Could not sleep in variant bed: " + result);
            context.assertTrue(position.equals(player.getSpawnPointPosition()), "Variant did not set spawn point");
            context.expectBlockProperty(head, BedBlock.OCCUPIED, true);
            player.wakeUp(false, true);
            context.expectBlockProperty(head, BedBlock.OCCUPIED, false);
            context.removeBlock(foot);
            context.killAllEntities(ItemEntity.class);
        }
        context.complete();
    }

    private static void expectCraft(TestContext context, CraftingRecipeInput input, Item expected) {
        var world = context.getWorld();
        var recipe = world.getRecipeManager().getFirstMatch(RecipeType.CRAFTING, input, world).orElseThrow();
        var output = recipe.value().craft(input, world.getRegistryManager());
        context.assertTrue(output.isOf(expected) && output.getCount() == 1, "Unexpected bed crafting result: " + output + " expected " + expected);
    }
}
