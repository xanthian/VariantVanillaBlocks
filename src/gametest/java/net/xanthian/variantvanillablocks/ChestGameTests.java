package net.xanthian.variantvanillablocks;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.*;
import net.minecraft.block.entity.*;
import net.minecraft.block.enums.ChestType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.*;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.test.*;
import net.minecraft.text.Text;
import net.minecraft.util.math.*;
import net.xanthian.variantvanillablocks.block.*;
import net.xanthian.variantvanillablocks.block.Chests.Wood;
import net.xanthian.variantvanillablocks.entity.VariantChestBlockEntity;

public class ChestGameTests implements FabricGameTest {
    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void inventoryAndSaveCompatibility(TestContext context) {
        var world = context.getWorld();
        BlockPos left = new BlockPos(3, 2, 3);
        for (Wood wood : Wood.values()) {
            var block = (ChestBlock) Chests.MOD_CHESTS.get(wood.getId());
            var state = block.getDefaultState().with(ChestBlock.FACING, Direction.NORTH).with(ChestBlock.CHEST_TYPE, ChestType.LEFT);
            BlockPos right = left.offset(ChestBlock.getFacing(state));
            context.setBlockState(left, state);
            context.setBlockState(right, state.with(ChestBlock.CHEST_TYPE, ChestType.RIGHT));
            var entity = (VariantChestBlockEntity) context.getBlockEntity(left);
            var other = (VariantChestBlockEntity) context.getBlockEntity(right);
            context.assertTrue(entity.getType() == wood.getBlockEntityType(), "Chest entity type changed: " + wood);
            ItemStack named = new ItemStack(block);
            named.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Saved chest " + wood));
            entity.readComponents(named);
            entity.setStack(0, new ItemStack(Items.DIAMOND, 7));
            other.setStack(26, new ItemStack(Items.BOOK, 3));
            var inventory = ChestBlock.getInventory(block, context.getBlockState(left), world, context.getAbsolutePos(left), true);
            context.assertTrue(inventory != null && inventory.size() == 54, "Missing double inventory: " + wood);
            context.assertTrue(inventory.count(Items.DIAMOND) == 7 && inventory.count(Items.BOOK) == 3, "Combined inventory lost items");
            context.assertTrue(ScreenHandler.calculateComparatorOutput(inventory) > 0, "Chest comparator inventory missing");
            var nbt = entity.createNbtWithIdentifyingData(world.getRegistryManager());
            context.assertTrue(nbt.getString("id").equals(wood.getId().toString()), "Saved entity ID changed");
            var restored = (VariantChestBlockEntity) BlockEntity.createFromNbt(context.getAbsolutePos(left), context.getBlockState(left), nbt, world.getRegistryManager());
            context.assertTrue(restored != null && restored.getType() == entity.getType() && restored.getStack(0).getCount() == 7
                    && restored.getName().equals(entity.getName()), "Chest NBT, name or inventory changed");
            context.setBlockState(left.up(), Blocks.STONE);
            context.assertTrue(ChestBlock.getInventory(block, context.getBlockState(left), world, context.getAbsolutePos(left), false) == null, "Blocked chest can open");
            context.removeBlock(left.up());
            world.breakBlock(context.getAbsolutePos(left), true);
            context.expectBlock(block, right);
            context.expectBlockProperty(right, ChestBlock.CHEST_TYPE, ChestType.SINGLE);
            context.assertTrue(other.getStack(26).getCount() == 3, "Breaking one half lost the other inventory");
            context.expectItem(Items.DIAMOND);
            context.expectItem(block.asItem());
            context.removeBlock(right);
            context.killAllEntities();
        }
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void woodTitlesPreserveCustomNamesAndDoubleInventory(TestContext context) {
        var world = context.getWorld();
        var player = context.createMockPlayer(net.minecraft.world.GameMode.SURVIVAL);
        BlockPos left = new BlockPos(3, 2, 3);
        for (Wood wood : Wood.values()) {
            var block = (ChestBlock) Chests.MOD_CHESTS.get(wood.getId());
            var state = block.getDefaultState().with(ChestBlock.FACING, Direction.NORTH).with(ChestBlock.CHEST_TYPE, ChestType.LEFT);
            BlockPos right = left.offset(ChestBlock.getFacing(state));
            context.setBlockState(left, state);
            context.setBlockState(right, state.with(ChestBlock.CHEST_TYPE, ChestType.RIGHT));
            var first = (ChestBlockEntity) context.getBlockEntity(left);
            var second = (ChestBlockEntity) context.getBlockEntity(right);
            for (BlockPos pos : java.util.List.of(left, right)) {
                var factory = context.getBlockState(pos).createScreenHandlerFactory(world, context.getAbsolutePos(pos));
                context.assertTrue(factory.getDisplayName().equals(Text.translatable("container.variantvanillablocks.large_" + wood.getId().getPath())), "Wrong large chest title: " + wood);
                var menu = factory.createMenu(7, player.getInventory(), player);
                context.assertTrue(menu instanceof net.minecraft.screen.GenericContainerScreenHandler container && container.getRows() == 6, "Double chest menu changed");
                menu.onClosed(player);
            }
            for (ChestBlockEntity named : java.util.List.of(first, second)) {
                for (Text name : java.util.List.of(Text.literal("My supplies"), Text.translatable("container.chestDouble"))) {
                    var namedStack = new ItemStack(block);
                    namedStack.set(DataComponentTypes.CUSTOM_NAME, name);
                    named.readComponents(namedStack);
                    for (BlockPos pos : java.util.List.of(left, right)) {
                        var factory = context.getBlockState(pos).createScreenHandlerFactory(world, context.getAbsolutePos(pos));
                        context.assertTrue(factory.getDisplayName().equals(name), "Custom chest name overridden: " + wood);
                    }
                    named.readComponents(new ItemStack(block));
                }
            }
            context.setBlockState(left.up(), Blocks.STONE);
            context.assertTrue(context.getBlockState(left).createScreenHandlerFactory(world, context.getAbsolutePos(left)) == null, "Blocked chest gained a menu");
            context.removeBlock(left.up());
            context.removeBlock(right);
            var single = context.getBlockState(left).createScreenHandlerFactory(world, context.getAbsolutePos(left));
            context.assertTrue(single.getDisplayName().equals(Text.translatable("container.variantvanillablocks." + wood.getId().getPath())), "Split chest kept large title");
            context.removeBlock(left);
        }
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void differentWoodsStaySeparate(TestContext context) {
        BlockPos pos = new BlockPos(3, 2, 3);
        var first = (ChestBlock) Chests.ACACIA_CHEST;
        var second = Chests.BIRCH_CHEST;
        context.setBlockState(pos, first);
        context.setBlockState(pos.east(), second);
        context.expectBlockProperty(pos, ChestBlock.CHEST_TYPE, ChestType.SINGLE);
        var inventory = ChestBlock.getInventory(first, context.getBlockState(pos), context.getWorld(), context.getAbsolutePos(pos), true);
        context.assertTrue(inventory != null && inventory.size() == 27, "Different woods merged");
        context.complete();
    }
}
