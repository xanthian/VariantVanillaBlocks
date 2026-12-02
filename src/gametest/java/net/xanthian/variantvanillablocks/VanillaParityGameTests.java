package net.xanthian.variantvanillablocks;

import java.util.*;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.block.*;
import net.minecraft.block.entity.*;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.task.FarmerWorkTask;
import net.minecraft.entity.ai.goal.CatSitOnBlockGoal;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.Property;
import net.minecraft.test.*;
import net.minecraft.util.math.*;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.world.WorldView;
import net.minecraft.world.poi.PointOfInterestTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.GameMode;
import net.xanthian.variantvanillablocks.block.*;

public class VanillaParityGameTests implements FabricGameTest {
    private static final List<Item> TOOLS = List.of(Items.AIR, Items.WOODEN_PICKAXE, Items.STONE_PICKAXE,
            Items.IRON_PICKAXE, Items.GOLDEN_PICKAXE, Items.DIAMOND_PICKAXE, Items.DIAMOND_AXE, Items.SHEARS);

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void everyStateMatchesVanillaPhysicsTagsToolsEntitiesAndPois(TestContext context) {
        for (BlockFamily family : BlockFamily.values()) {
            family.variants().forEach((id, block) -> compareBlock(context, block, family.vanilla, ExtraVariants.isNetherWood(id)));
        }
        Beds.MOD_BEDS.forEach((id, block) -> compareBlock(context, block, Beds.vanilla(Beds.variant(block).color()), ExtraVariants.isNetherWood(id)));
        PistonHeads.MOD_PISTON_HEADS.forEach((id, block) -> compareBlock(context, block, Blocks.PISTON_HEAD, ExtraVariants.isNetherWood(id)));
        context.complete();
    }

    private static void compareBlock(TestContext context, Block block, Block vanilla, boolean nether) {
        var world = context.getWorld();
        BlockPos pos = context.getAbsolutePos(new BlockPos(3, 2, 3));
        String id = Registries.BLOCK.getId(block).toString();
        check(context, block.getBlastResistance() == vanilla.getBlastResistance(), id, "blast resistance");
        check(context, block.getSlipperiness() == vanilla.getSlipperiness(), id, "slipperiness");
        check(context, block.getVelocityMultiplier() == vanilla.getVelocityMultiplier(), id, "movement speed");
        check(context, block.getJumpVelocityMultiplier() == vanilla.getJumpVelocityMultiplier(), id, "jump speed");
        var vanillaFire = FlammableBlockRegistry.getDefaultInstance().get(vanilla);
        var fire = FlammableBlockRegistry.getDefaultInstance().get(block);
        int burn = fire == null ? 0 : fire.getBurnChance(), spread = fire == null ? 0 : fire.getSpreadChance();
        check(context, burn == (nether || vanillaFire == null ? 0 : vanillaFire.getBurnChance())
                && spread == (nether || vanillaFire == null ? 0 : vanillaFire.getSpreadChance()), id, "fire burn/spread chances");
        Integer fuel = FuelRegistry.INSTANCE.get(block), vanillaFuel = FuelRegistry.INSTANCE.get(vanilla);
        check(context, Objects.equals(fuel == null ? 0 : fuel, nether || vanillaFuel == null ? 0 : vanillaFuel), id, "fuel duration");
        var item = new ItemStack(block);
        new ItemStack(vanilla).streamTags().filter(tag -> tag.id().getNamespace().equals("minecraft"))
                .forEach(tag -> check(context, item.isIn(tag), id, "item tag " + tag.id()));
        check(context, block.getStateManager().getStates().size() == vanilla.getStateManager().getStates().size(), id, "state count");
        for (BlockState state : block.getStateManager().getStates()) {
            BlockState expected = vanilla.getDefaultState();
            for (Property<?> property : state.getProperties()) expected = copyProperty(expected, state, property);
            check(context, state.getHardness(world, pos) == expected.getHardness(world, pos), id, "hardness");
            check(context, state.isToolRequired() == expected.isToolRequired(), id, "tool requirement");
            check(context, state.getLuminance() == expected.getLuminance(), id, "light emission");
            check(context, state.isBurnable() == (!nether && expected.isBurnable()), id, "lava ignition");
            check(context, state.isOpaque() == expected.isOpaque() && state.isSolid() == expected.isSolid(), id, "solid/opaque flags");
            check(context, state.getSoundGroup() == expected.getSoundGroup(), id, "sounds");
            check(context, state.getPistonBehavior() == expected.getPistonBehavior(), id, "piston movement");
            check(context, state.hasRandomTicks() == expected.hasRandomTicks(), id, "random ticks");
            check(context, state.hasComparatorOutput() == expected.hasComparatorOutput(), id, "comparator support");
            check(context, !VoxelShapes.matchesAnywhere(state.getOutlineShape(world, pos), expected.getOutlineShape(world, pos), BooleanBiFunction.NOT_SAME), id, "outline shape");
            check(context, !VoxelShapes.matchesAnywhere(state.getCollisionShape(world, pos), expected.getCollisionShape(world, pos), BooleanBiFunction.NOT_SAME), id, "collision shape");
            expected.streamTags().filter(tag -> tag.id().getNamespace().equals("minecraft"))
                    .forEach(tag -> check(context, state.isIn(tag), id, "block tag " + tag.id()));
            for (Item tool : TOOLS) check(context, new ItemStack(tool).isSuitableFor(state) == new ItemStack(tool).isSuitableFor(expected), id, "harvest tool " + tool);
            var poi = PointOfInterestTypes.getTypeForState(state);
            var vanillaPoi = PointOfInterestTypes.getTypeForState(expected);
            check(context, poi.map(entry -> entry.getKey().orElseThrow()).equals(vanillaPoi.map(entry -> entry.getKey().orElseThrow())), id, "villager/bee POI");
            poi.ifPresent(entry -> check(context, entry.value().blockStates().contains(state), id, "POI states"));
            if (state.hasBlockEntity()) {
                var entity = ((BlockEntityProvider) block).createBlockEntity(pos, state);
                var expectedEntity = ((BlockEntityProvider) vanilla).createBlockEntity(pos, expected);
                check(context, entity != null && entity.getType().supports(state), id, "block entity support");
                check(context, expectedEntity.getClass().isInstance(entity), id, "vanilla block entity inheritance");
            }
        }
    }

    private static <T extends Comparable<T>> BlockState copyProperty(BlockState target, BlockState source, Property<T> property) {
        return target.with(property, source.get(property));
    }

    private static void check(TestContext context, boolean condition, String id, String feature) {
        context.assertTrue(condition, id + " differs from vanilla: " + feature);
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void catsRecognizeChestsBedsAndStillRespectObstructions(TestContext context) {
        var world = context.getWorld();
        var cat = EntityType.CAT.create(world);
        var goal = new CatTargets(cat);
        BlockPos relative = new BlockPos(3, 2, 3), pos = context.getAbsolutePos(relative);
        for (Block block : Chests.MOD_CHESTS.values()) {
            context.setBlockState(relative, block);
            check(context, goal.accepts(world, pos), block.toString(), "cat chest target");
            var chest = (ChestBlockEntity) context.getBlockEntity(relative);
            var player = context.createMockPlayer(GameMode.SURVIVAL);
            chest.onOpen(player);
            check(context, !goal.accepts(world, pos), block.toString(), "cat avoids open chest");
            chest.onClose(player);
            context.setBlockState(relative.up(), Blocks.STONE);
            check(context, !goal.accepts(world, pos), block.toString(), "cat blocked target");
            context.removeBlock(relative.up());
            cat.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 0, 0);
            cat.setInSittingPose(true);
            world.spawnEntity(cat);
            check(context, ChestBlock.getInventory((ChestBlock) block, context.getBlockState(relative), world, pos, false) == null, block.toString(), "sitting cat blocks lid");
            cat.discard();
            cat = EntityType.CAT.create(world);
        }
        for (Block block : Beds.MOD_BEDS.values()) {
            var foot = block.getDefaultState().with(BedBlock.PART, net.minecraft.block.enums.BedPart.FOOT);
            context.setBlockState(relative, foot);
            check(context, goal.accepts(world, pos), block.toString(), "cat bed foot target");
            context.setBlockState(relative, foot.with(BedBlock.PART, net.minecraft.block.enums.BedPart.HEAD));
            check(context, !goal.accepts(world, pos), block.toString(), "cat excludes bed head");
        }
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, tickLimit = 320)
    public void tickingCatWithFireAndOpeningReloadedChests(TestContext context) {
        var world = context.getWorld();
        for (int x = 1; x <= 7; x++) for (int z = 1; z <= 7; z++)
            context.setBlockState(new BlockPos(x, 1, z), Blocks.STONE);
        BlockPos relative = new BlockPos(3, 2, 3), pos = context.getAbsolutePos(relative);
        BlockPos fire = new BlockPos(6, 2, 3), lit = new BlockPos(3, 2, 6), unlit = new BlockPos(5, 2, 6);
        context.setBlockState(fire.down(), Blocks.NETHERRACK);
        context.setBlockState(fire, Blocks.FIRE);
        context.setBlockState(lit, Blocks.FURNACE.getDefaultState().with(FurnaceBlock.LIT, true));
        context.setBlockState(unlit, Blocks.FURNACE);
        var cat = EntityType.CAT.create(world);
        cat.setTamed(true, false);
        cat.setPersistent();
        // Keep fire damage from ending the AI regression exercise prematurely.
        cat.setInvulnerable(true);
        var spawn = context.getAbsolutePos(new BlockPos(5, 2, 4));
        cat.refreshPositionAndAngles(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, 0, 0);
        world.spawnEntity(cat);
        var goal = new CatTargets(cat);
        var player = context.createMockPlayer(GameMode.SURVIVAL);
        player.refreshPositionAndAngles(pos.getX(), pos.getY(), pos.getZ(), 0, 0);
        var menu = new net.minecraft.screen.ScreenHandler[1];
        int[] exercised = new int[4]; // Scenarios, opens, NBT restores and target-check rounds.
        var chests = new ArrayList<Block>();
        chests.add(Blocks.CHEST);
        chests.addAll(Chests.MOD_CHESTS.values());
        int scenario = 0;
        for (Block block : chests) for (boolean doubled : new boolean[] {false, true}) {
            int start = scenario++ * 10 + 1;
            context.runAtTick(start, () -> {
                exercised[0]++;
                context.removeBlock(relative);
                context.removeBlock(relative.east());
                var state = block.getDefaultState().with(ChestBlock.FACING, Direction.NORTH);
                if (doubled) state = state.with(ChestBlock.CHEST_TYPE, net.minecraft.block.enums.ChestType.LEFT);
                context.setBlockState(relative, state);
                if (doubled) context.setBlockState(relative.offset(ChestBlock.getFacing(state)),
                        state.with(ChestBlock.CHEST_TYPE, net.minecraft.block.enums.ChestType.RIGHT));
                ((ChestBlockEntity) context.getBlockEntity(relative)).setStack(0, new ItemStack(Items.DIAMOND));
                context.assertTrue(goal.accepts(world, pos), "Cat rejected closed chest: " + block);
            });
            for (int offset : new int[] {1, 5}) context.runAtTick(start + offset, () -> {
                var factory = world.getBlockState(pos).createScreenHandlerFactory(world, pos);
                context.assertTrue(factory != null, "Missing chest screen: " + block);
                menu[0] = factory.createMenu(1, player.getInventory(), player);
                player.currentScreenHandler = menu[0];
                exercised[1]++;
                context.assertTrue(menu[0] != null && !goal.accepts(world, pos), "Cat accepted open chest: " + block);
            });
            for (int offset : new int[] {3, 7}) context.runAtTick(start + offset, () -> {
                menu[0].onClosed(player);
                player.currentScreenHandler = player.playerScreenHandler;
                menu[0] = null;
                context.assertTrue(goal.accepts(world, pos), "Cat rejected closed chest: " + block);
            });
            context.runAtTick(start + 4, () -> {
                // Exercise the load path without unloading the test world's active chunk.
                var state = world.getBlockState(pos);
                for (BlockPos part : doubled ? List.of(pos, pos.offset(ChestBlock.getFacing(state))) : List.of(pos)) {
                    var entity = world.getBlockEntity(part);
                    var saved = entity.createNbtWithIdentifyingData(world.getRegistryManager());
                    var restored = BlockEntity.createFromNbt(part, world.getBlockState(part), saved, world.getRegistryManager());
                    context.assertTrue(restored instanceof ChestBlockEntity, "Chest reload failed: " + block);
                    world.removeBlockEntity(part);
                    world.addBlockEntity(restored);
                }
                context.assertTrue(((ChestBlockEntity) world.getBlockEntity(pos)).getStack(0).isOf(Items.DIAMOND), "Reload lost contents");
                context.assertTrue(goal.accepts(world, pos), "Cat rejected reloaded chest: " + block);
                exercised[2]++;
            });
            for (int offset = 0; offset < 10; offset++) context.runAtTick(start + offset, () -> {
                // Force the reported target-selection path as well as normal server entity ticking.
                goal.accepts(world, pos);
                goal.canStart();
                exercised[3]++;
                context.assertTrue(goal.accepts(world, context.getAbsolutePos(lit)), "Cat rejected lit furnace");
                context.assertTrue(!goal.accepts(world, context.getAbsolutePos(unlit)), "Cat accepted unlit furnace");
                context.assertTrue(!goal.accepts(world, context.getAbsolutePos(fire)), "Cat accepted fire");
            });
        }
        context.runAtTick(scenario * 10 + 2, () -> {
            context.assertTrue(cat.isAlive() && !cat.isRemoved(), "Test cat stopped ticking");
            context.assertTrue(cat.age >= 200, "Cat did not receive normal entity ticks: " + cat.age);
            context.assertTrue(Arrays.equals(exercised, new int[] {24, 48, 24, 240}),
                    "Incomplete chest/fire regression: " + Arrays.toString(exercised));
            context.expectBlock(Blocks.FIRE, fire);
            org.slf4j.LoggerFactory.getLogger("VVB Cat Regression").info(
                    "Passed: 24 chest scenarios, 48 opens, 24 NBT restores, 240 target-check rounds; cat age {} ticks", cat.age);
            cat.discard();
            context.complete();
        });
    }

    private static final class CatTargets extends CatSitOnBlockGoal {
        CatTargets(CatEntity cat) { super(cat, 1); }
        boolean accepts(WorldView world, BlockPos pos) { return super.isTargetPos(world, pos); }
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void farmersActuallyUseEveryComposter(TestContext context) {
        var world = context.getWorld();
        BlockPos relative = new BlockPos(3, 2, 3), pos = context.getAbsolutePos(relative);
        var farmer = new FarmerWork();
        for (Block block : Composters.MOD_COMPOSTERS.values()) {
            var villager = EntityType.VILLAGER.create(world);
            villager.getBrain().remember(MemoryModuleType.JOB_SITE, GlobalPos.create(world.getRegistryKey(), pos));
            villager.getInventory().addStack(new ItemStack(Items.WHEAT, 9));
            context.setBlockState(relative, block.getDefaultState().with(ComposterBlock.LEVEL, 8));
            farmer.work(world, villager);
            check(context, villager.getInventory().count(Items.BREAD) == 3, block.toString(), "farmer makes bread at job site");
            context.expectBlockProperty(relative, ComposterBlock.LEVEL, 0);
        }
        context.complete();
    }

    private static final class FarmerWork extends FarmerWorkTask {
        void work(ServerWorld world, VillagerEntity villager) { super.performAdditionalWork(world, villager); }
    }
}
