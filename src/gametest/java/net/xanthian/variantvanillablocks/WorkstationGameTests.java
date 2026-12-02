package net.xanthian.variantvanillablocks;

import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.block.ExtraVariants;

public class WorkstationGameTests implements FabricGameTest {
    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void workstationScreensRetainVanillaReachAndBlockChecks(TestContext context) {
        var world = context.getWorld();
        var player = context.createMockPlayer(GameMode.SURVIVAL);
        BlockPos relative = new BlockPos(3, 2, 3);
        BlockPos pos = context.getAbsolutePos(relative);
        context.setBlockState(relative.down(), Blocks.STONE);
        for (var family : List.of(BlockFamily.CRAFTING_TABLES, BlockFamily.CARTOGRAPHY_TABLES,
                BlockFamily.GRINDSTONES, BlockFamily.LOOMS, BlockFamily.SMITHING_TABLES)) {
            for (String wood : ExtraVariants.WOODS) {
                var block = family.forWood(wood);
                context.setBlockState(relative, block);
                var factory = world.getBlockState(pos).createScreenHandlerFactory(world, pos);
                context.assertTrue(factory != null, "Missing screen: " + wood + " " + family);
                var menu = factory.createMenu(1, player.getInventory(), player);
                context.setBlockState(relative, family.vanilla);
                var vanilla = world.getBlockState(pos).createScreenHandlerFactory(world, pos)
                        .createMenu(2, player.getInventory(), player);
                for (double distance : new double[] {0, 4, 6, 7, 8, 12}) {
                    player.refreshPositionAndAngles(pos.getX() + 0.5 + distance, pos.getY(), pos.getZ() + 0.5, 0, 0);
                    context.setBlockState(relative, family.vanilla);
                    boolean expected = vanilla.canUse(player);
                    context.setBlockState(relative, block);
                    context.assertTrue(menu.canUse(player) == expected,
                            "Screen reach differs at " + distance + ": " + wood + " " + family);
                }
                player.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
                context.assertTrue(menu.canUse(player), "Screen rejects nearby player: " + wood + " " + family);
                context.setBlockState(relative, family == BlockFamily.LOOMS ? Blocks.CRAFTING_TABLE : Blocks.LOOM);
                context.assertTrue(!menu.canUse(player), "Screen accepts a different workstation: " + family);
                context.setBlockState(relative, Blocks.AIR);
                context.assertTrue(!menu.canUse(player), "Screen remains usable after removal: " + family);
                menu.onClosed(player);
                vanilla.onClosed(player);
            }
        }
        context.complete();
    }
}
