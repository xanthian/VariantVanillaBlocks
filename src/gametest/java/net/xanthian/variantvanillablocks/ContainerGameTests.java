package net.xanthian.variantvanillablocks;

import java.util.LinkedHashSet;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.SmokerBlock;
import net.minecraft.block.enums.ChestType;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LockableContainerBlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.block.ExtraVariants;
import net.xanthian.variantvanillablocks.block.VariantChestBlock;

/** Exercises native container placement, command updates, lock enforcement and smoker lighting. */
public class ContainerGameTests implements FabricGameTest {
    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void placedAndCommandNamesKeepContainerLocks(TestContext context) {
        var world = context.getWorld();
        var player = context.createMockPlayer(GameMode.SURVIVAL);
        var source = world.getServer().getCommandSource().withWorld(world).withSilent();
        var commands = world.getServer().getCommandManager();
        BlockPos relative = new BlockPos(3, 2, 3);
        BlockPos pos = context.getAbsolutePos(relative);
        context.setBlockState(relative.down(), Blocks.STONE);
        String coordinates = pos.getX() + " " + pos.getY() + " " + pos.getZ();
        for (var family : List.of(BlockFamily.BARRELS, BlockFamily.CHESTS, BlockFamily.SMOKERS, BlockFamily.CRAFTERS)) {
            var blocks = new LinkedHashSet<Block>(family.variants().values());
            blocks.add(family.vanilla);
            for (var block : blocks) {
                var named = new ItemStack(block);
                named.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Placed supplies"));
                player.setStackInHand(Hand.MAIN_HAND, named);
                var hit = new BlockHitResult(Vec3d.ofBottomCenter(pos), Direction.UP, pos.down(), false);
                var placement = new ItemPlacementContext(player, Hand.MAIN_HAND, named, hit);
                context.assertTrue(((BlockItem) block.asItem()).place(placement).isAccepted(), "Named container placement failed");
                context.expectBlock(block, relative);
                var entity = (LockableContainerBlockEntity) context.getBlockEntity(relative);
                context.assertTrue(entity.getDisplayName().equals(Text.literal("Placed supplies")), "Placement lost custom name: " + block);
                commands.executeWithPrefix(source, "data merge block " + coordinates
                        + " {CustomName:'{\"text\":\"Command supplies\"}',Lock:\"Smoker Key\"}");
                context.assertTrue(entity.getDisplayName().equals(Text.literal("Command supplies")), "Command name lost: " + block);
                var factory = context.getBlockState(relative).createScreenHandlerFactory(world, pos);
                player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
                context.assertTrue(factory.createMenu(1, player.getInventory(), player) == null, "Empty hand bypassed lock: " + block);
                var key = new ItemStack(Items.STICK);
                key.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Wrong Key"));
                player.setStackInHand(Hand.MAIN_HAND, key);
                context.assertTrue(factory.createMenu(2, player.getInventory(), player) == null, "Wrong key bypassed lock: " + block);
                var saved = entity.createNbtWithIdentifyingData(world.getRegistryManager());
                var restored = (LockableContainerBlockEntity) BlockEntity.createFromNbt(pos, entity.getCachedState(), saved, world.getRegistryManager());
                context.assertTrue(restored != null, "Container restore failed");
                restored.setWorld(world);
                context.assertTrue(restored.getDisplayName().equals(entity.getDisplayName()) && !restored.checkUnlocked(player),
                        "Saved container lost its name or lock: " + block);
                key.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Smoker Key"));
                player.setStackInHand(Hand.OFF_HAND, key.copy());
                player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
                context.assertTrue(factory.createMenu(3, player.getInventory(), player) == null, "Off-hand key bypassed native lock: " + block);
                player.setStackInHand(Hand.MAIN_HAND, key);
                var menu = factory.createMenu(4, player.getInventory(), player);
                context.assertTrue(menu != null && restored.checkUnlocked(player), "Correct key rejected: " + block);
                context.assertTrue(factory.getDisplayName().equals(Text.literal("Command supplies")), "Wood title overrides command name");
                menu.onClosed(player);
                commands.executeWithPrefix(source, "data merge block " + coordinates + " {Lock:\"\"}");
                player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
                var unlocked = factory.createMenu(5, player.getInventory(), player);
                context.assertTrue(unlocked != null && entity.getDisplayName().equals(Text.literal("Command supplies")),
                        "Clearing the lock failed or changed the name: " + block);
                entity.readComponents(new ItemStack(block));
                Text defaultTitle = block instanceof VariantChestBlock chest ? Text.translatable(chest.getType().containerName())
                        : block == Blocks.CHEST ? Text.translatable("container.chest") : block.getName();
                context.assertTrue(factory.getDisplayName().equals(defaultTitle),
                        "Clearing custom name lost default title: " + block);
                unlocked.onClosed(player);
                context.removeBlock(relative);
            }
        }
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void doubleChestChecksBothLocks(TestContext context) {
        var world = context.getWorld();
        var player = context.createMockPlayer(GameMode.SURVIVAL);
        var blocks = new LinkedHashSet<Block>(BlockFamily.CHESTS.variants().values());
        blocks.add(Blocks.CHEST);
        BlockPos left = new BlockPos(3, 2, 3);
        for (var block : blocks) {
            var state = block.getDefaultState().with(ChestBlock.FACING, Direction.NORTH).with(ChestBlock.CHEST_TYPE, ChestType.LEFT);
            BlockPos right = left.offset(ChestBlock.getFacing(state));
            context.setBlockState(left, state);
            context.setBlockState(right, state.with(ChestBlock.CHEST_TYPE, ChestType.RIGHT));
            var first = (LockableContainerBlockEntity) context.getBlockEntity(left);
            var second = (LockableContainerBlockEntity) context.getBlockEntity(right);
            var nbt = second.createNbt(world.getRegistryManager());
            nbt.putString("Lock", "Chest Key");
            second.read(nbt, world.getRegistryManager());
            var key = new ItemStack(Items.STICK);
            key.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Chest Key"));
            for (var clicked : List.of(left, right)) {
                var factory = context.getBlockState(clicked).createScreenHandlerFactory(world, context.getAbsolutePos(clicked));
                player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
                context.assertTrue(factory.createMenu(1, player.getInventory(), player) == null, "Double chest bypassed locked half");
                player.setStackInHand(Hand.MAIN_HAND, key);
                var menu = factory.createMenu(2, player.getInventory(), player);
                context.assertTrue(menu instanceof net.minecraft.screen.GenericContainerScreenHandler container && container.getRows() == 6,
                        "Double chest rejects matching key or loses slots");
                menu.onClosed(player);
            }
            nbt = first.createNbt(world.getRegistryManager());
            nbt.putString("Lock", "Other Key");
            first.read(nbt, world.getRegistryManager());
            var factory = context.getBlockState(right).createScreenHandlerFactory(world, context.getAbsolutePos(right));
            context.assertTrue(factory.createMenu(3, player.getInventory(), player) == null, "Double chest ignored the other lock");
            context.removeBlock(left);
            context.removeBlock(right);
        }
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void smokerLightFollowsNativeBurningState(TestContext context) {
        var world = context.getWorld();
        for (int i = 0; i < ExtraVariants.WOODS.length; i++) {
            BlockPos pos = new BlockPos(2 + i % 4 * 3, 2, 2 + i / 4 * 3);
            var block = BlockFamily.SMOKERS.forWood(ExtraVariants.WOODS[i]);
            for (var state : block.getStateManager().getStates()) {
                context.assertTrue(state.getLuminance() == (state.get(SmokerBlock.LIT) ? 13 : 0), "Wrong smoker light: " + state);
            }
            context.setBlockState(pos, block);
            var entity = (LockableContainerBlockEntity) context.getBlockEntity(pos);
            entity.setStack(0, new ItemStack(Items.BEEF));
            entity.setStack(1, new ItemStack(Items.COAL));
        }
        context.runAtTick(5, () -> {
            for (int i = 0; i < ExtraVariants.WOODS.length; i++) {
                BlockPos pos = new BlockPos(2 + i % 4 * 3, 2, 2 + i / 4 * 3);
                var state = context.getBlockState(pos);
                context.assertTrue(state.get(SmokerBlock.LIT) && state.getLuminance() == 13, "Burning smoker does not emit 13 light");
                var entity = (LockableContainerBlockEntity) context.getBlockEntity(pos);
                entity.clear();
                var nbt = entity.createNbt(world.getRegistryManager());
                // Allow the native ticker to consume the final fuel tick and turn LIT off itself.
                nbt.putShort("BurnTime", (short) 1);
                entity.read(nbt, world.getRegistryManager());
            }
        });
        context.runAtTick(10, () -> {
            for (int i = 0; i < ExtraVariants.WOODS.length; i++) {
                BlockPos pos = new BlockPos(2 + i % 4 * 3, 2, 2 + i / 4 * 3);
                var state = context.getBlockState(pos);
                context.assertTrue(!state.get(SmokerBlock.LIT) && state.getLuminance() == 0, "Extinguished smoker still emits light");
            }
            context.complete();
        });
    }
}
