package net.xanthian.variantvanillablocks;

import java.util.*;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.state.property.Property;
import net.minecraft.test.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import net.xanthian.variantvanillablocks.block.*;

/** Checks the survival mining path, including wrong tools and every vanilla material tier. */
public class MiningGameTests implements FabricGameTest {
    private record Tool(String name, ItemStack stack, boolean pickaxe, boolean stoneOrBetter) { }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void everyToolTierMatchesVanillaHarvestSpeedAndBreaking(TestContext context) {
        List<Tool> tools = tools();
        PlayerEntity player = context.createMockPlayer(GameMode.SURVIVAL);
        int states = 0;
        for (BlockFamily family : BlockFamily.values()) {
            boolean pickaxe = switch (family) {
                case CRAFTERS, GRINDSTONES, PISTONS, SMOKERS, STICKY_PISTONS -> true;
                default -> false;
            };
            // Vanilla 1.21.1 crafters have stone-tier tags but do not set requiresTool().
            boolean required = family == BlockFamily.GRINDSTONES || family == BlockFamily.SMOKERS;
            for (Block block : family.variants().values()) states += verify(context, player, tools, block, family.vanilla,
                    pickaxe ? "pickaxe" : "axe", required, family == BlockFamily.CRAFTERS);
        }
        for (Block block : Beds.MOD_BEDS.values()) states += verify(context, player, tools, block,
                Beds.vanilla(Beds.variant(block).color()), "none", false, false);
        for (Block block : PistonHeads.MOD_PISTON_HEADS.values()) states += verify(context, player, tools, block,
                Blocks.PISTON_HEAD, "pickaxe", false, false);
        System.out.println("Mining parity: " + states + " states x " + tools.size() + " tools = "
                + states * tools.size() + " harvest, mining-speed and breaking-speed cases passed.");
        context.complete();
    }

    private static List<Tool> tools() {
        List<Tool> tools = new ArrayList<>();
        tools.add(new Tool("hand", ItemStack.EMPTY, false, false));
        tools.add(new Tool("shears", new ItemStack(Items.SHEARS), false, false));
        for (String material : List.of("wooden", "stone", "iron", "golden", "diamond", "netherite")) {
            for (String type : List.of("pickaxe", "axe", "shovel", "hoe", "sword")) {
                String name = material + "_" + type;
                Identifier id = Identifier.ofVanilla(name);
                if (!Registries.ITEM.containsId(id)) throw new IllegalStateException("Missing test tool: " + id);
                tools.add(new Tool(name, new ItemStack(Registries.ITEM.get(id)), type.equals("pickaxe"),
                        !material.equals("wooden") && !material.equals("golden")));
            }
        }
        return tools;
    }

    private static int verify(TestContext context, PlayerEntity player, List<Tool> tools, Block block, Block vanilla,
            String efficientTool, boolean required, boolean stoneRequired) {
        BlockPos pos = context.getAbsolutePos(new BlockPos(3, 2, 3));
        for (BlockState state : block.getStateManager().getStates()) {
            BlockState expected = vanilla.getDefaultState();
            for (Property<?> property : state.getProperties()) expected = copy(expected, state, property);
            if (state.isIn(BlockTags.AXE_MINEABLE) != efficientTool.equals("axe")
                    || state.isIn(BlockTags.PICKAXE_MINEABLE) != efficientTool.equals("pickaxe")
                    || state.isIn(BlockTags.SHOVEL_MINEABLE) || state.isIn(BlockTags.HOE_MINEABLE)
                    || state.isToolRequired() != required || state.isIn(BlockTags.NEEDS_STONE_TOOL) != stoneRequired)
                fail(context, state, "tags", "wrong efficient tool, required tool or minimum tier");
            for (Tool tool : tools) {
                // Direct inventory assignment avoids equipment events; this is the actual held stack.
                player.getInventory().setStack(player.getInventory().selectedSlot, tool.stack);
                boolean harvest = !required || tool.pickaxe && (!stoneRequired || tool.stoneOrBetter);
                if (player.canHarvest(state) != harvest || player.canHarvest(state) != player.canHarvest(expected))
                    fail(context, state, tool.name, "harvest permission differs");
                if (tool.stack.isSuitableFor(state) != tool.stack.isSuitableFor(expected))
                    fail(context, state, tool.name, "drop suitability differs");
                if (Float.compare(tool.stack.getMiningSpeedMultiplier(state), tool.stack.getMiningSpeedMultiplier(expected)) != 0)
                    fail(context, state, tool.name, "tool mining speed differs");
                if (Float.compare(state.calcBlockBreakingDelta(player, context.getWorld(), pos),
                        expected.calcBlockBreakingDelta(player, context.getWorld(), pos)) != 0)
                    fail(context, state, tool.name, "survival breaking speed differs");
            }
        }
        return block.getStateManager().getStates().size();
    }

    private static <T extends Comparable<T>> BlockState copy(BlockState target, BlockState source, Property<T> property) {
        return target.with(property, source.get(property));
    }

    private static void fail(TestContext context, BlockState state, String tool, String reason) {
        context.assertTrue(false, "Mining mismatch: " + state + " using " + tool + ": " + reason);
    }
}
