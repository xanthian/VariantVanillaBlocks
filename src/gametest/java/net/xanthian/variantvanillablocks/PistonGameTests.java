package net.xanthian.variantvanillablocks;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.*;
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.block.enums.PistonType;
import net.minecraft.registry.Registries;
import net.minecraft.test.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import net.xanthian.variantvanillablocks.block.*;

public class PistonGameTests implements FabricGameTest {
    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, tickLimit = 1100)
    public void normal(TestContext context) { cycle(context, false); }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, tickLimit = 1100)
    public void sticky(TestContext context) { cycle(context, true); }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, tickLimit = 30)
    public void oldStickyHead(TestContext context) {
        Block piston = StickyPistons.WARPED_STICKY_PISTON;
        BlockPos base = new BlockPos(3, 3, 3);
        BlockPos head = base.east();
        BlockPos power = base.west();
        // Recreate a save from before variant heads existed without dispatching placement events.
        context.getWorld().setBlockState(context.getAbsolutePos(base), piston.getDefaultState().with(PistonBlock.FACING, Direction.EAST).with(PistonBlock.EXTENDED, true), Block.NOTIFY_LISTENERS);
        context.getWorld().setBlockState(context.getAbsolutePos(head), Blocks.PISTON_HEAD.getDefaultState().with(PistonHeadBlock.FACING, Direction.EAST).with(PistonHeadBlock.TYPE, PistonType.STICKY), Block.NOTIFY_LISTENERS);
        context.setBlockState(base.east(2), Blocks.STONE);
        context.setBlockState(power, Blocks.REDSTONE_BLOCK);
        context.runAtTick(4, () -> context.removeBlock(power));
        context.runAtTick(9, () -> {
            context.expectBlock(piston, base);
            context.expectBlockProperty(base, PistonBlock.EXTENDED, false);
            context.expectBlock(Blocks.STONE, head);
            context.setBlockState(power, Blocks.REDSTONE_BLOCK);
        });
        context.runAtTick(14, () -> {
            context.expectBlock(PistonHeads.forBlock(piston), head);
            context.complete();
        });
    }

    private void cycle(TestContext context, boolean sticky) {
        int index = 0;
        BlockPos base = new BlockPos(3, 3, 3);
        for (String wood : ExtraVariants.WOODS) {
            if (wood.equals("oak")) continue;
            for (Direction facing : Direction.values()) {
                Block piston = Registries.BLOCK.get(Identifier.of(Initialise.MOD_ID, wood + (sticky ? "_sticky_piston" : "_piston")));
                Block head = PistonHeads.forBlock(piston);
                BlockPos front = base.offset(facing);
                BlockPos pushed = front.offset(facing);
                BlockPos power = base.offset(facing.getOpposite());
                int start = index++ * 16 + 1;
                context.runAtTick(start, () -> {
                    context.setBlockState(base, piston.getDefaultState().with(PistonBlock.FACING, facing));
                    context.setBlockState(front, Blocks.STONE);
                    context.setBlockState(power, Blocks.REDSTONE_BLOCK);
                });
                context.runAtTick(start + 1, () -> {
                    context.checkBlockEntity(front, entity -> entity instanceof PistonBlockEntity moving && moving.getPushedBlock().isOf(head), () -> "Moving head must retain its wood");
                });
                context.runAtTick(start + 4, () -> {
                    context.expectBlock(head, front);
                    context.expectBlockProperty(front, PistonHeadBlock.TYPE, sticky ? PistonType.STICKY : PistonType.DEFAULT);
                    context.expectBlock(Blocks.STONE, pushed);
                    context.expectBlockProperty(base, PistonBlock.EXTENDED, true);
                    context.assertTrue(head.getPickStack(context.getWorld(), context.getAbsolutePos(front), context.getBlockState(front)).isOf(piston.asItem()), "Pick block must return matching piston");
                    context.removeBlock(power);
                });
                context.runAtTick(start + 8, () -> {
                    context.expectBlock(piston, base);
                    context.expectBlockProperty(base, PistonBlock.EXTENDED, false);
                    context.expectBlock(sticky ? Blocks.STONE : Blocks.AIR, front);
                    context.expectBlock(sticky ? Blocks.AIR : Blocks.STONE, pushed);
                    context.removeBlock(front);
                    context.removeBlock(pushed);
                    context.setBlockState(power, Blocks.REDSTONE_BLOCK);
                });
                context.runAtTick(start + 13, () -> {
                    context.expectBlock(head, front);
                    context.getWorld().breakBlock(context.getAbsolutePos(front), false);
                    context.expectBlock(Blocks.AIR, base);
                    context.removeBlock(power);
                });
            }
        }
        context.runAtTick(index * 16, context::complete);
    }
}
