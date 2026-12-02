package net.xanthian.variantvanillablocks;

import java.util.List;
import java.util.HashSet;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.LockableContainerBlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.world.GameMode;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.block.ExtraVariants;
import net.xanthian.variantvanillablocks.block.Beds;
import net.xanthian.variantvanillablocks.utils.CreativeTabIcons;
import net.xanthian.variantvanillablocks.utils.ModCreativeTab;

public class WorkstationGameTests implements FabricGameTest {
    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void woodInventoryTitlesPreserveMenusAndCustomNames(TestContext context) {
        var world = context.getWorld();
        var player = context.createMockPlayer(GameMode.SURVIVAL);
        BlockPos pos = new BlockPos(3, 2, 3);
        for (var family : List.of(BlockFamily.SMOKERS, BlockFamily.CRAFTERS, BlockFamily.CARTOGRAPHY_TABLES,
                BlockFamily.CRAFTING_TABLES, BlockFamily.LOOMS)) {
            context.setBlockState(pos, family.vanilla);
            var vanillaMenu = context.getBlockState(pos).createScreenHandlerFactory(world, context.getAbsolutePos(pos))
                    .createMenu(1, player.getInventory(), player);
            for (String wood : ExtraVariants.WOODS) {
                var block = family.forWood(wood);
                context.setBlockState(pos, block);
                var factory = context.getBlockState(pos).createScreenHandlerFactory(world, context.getAbsolutePos(pos));
                context.assertTrue(factory.getDisplayName().equals(block.getName()), "Wrong inventory title: " + wood + " " + family);
                var menu = factory.createMenu(2, player.getInventory(), player);
                context.assertTrue(menu.getClass() == vanillaMenu.getClass() && menu.slots.size() == vanillaMenu.slots.size(),
                        "Named inventory changed the menu: " + wood + " " + family);
                menu.onClosed(player);
                if (world.getBlockEntity(context.getAbsolutePos(pos)) instanceof LockableContainerBlockEntity entity) {
                    for (var name : List.of(Text.literal("My supplies"), Text.translatable("container." + family.path))) {
                        var stack = new ItemStack(block);
                        stack.set(DataComponentTypes.CUSTOM_NAME, name);
                        entity.readComponents(stack);
                        context.assertTrue(factory.getDisplayName().equals(name), "Custom name overridden: " + wood + " " + family);
                    }
                    entity.readComponents(new ItemStack(block));
                    context.assertTrue(factory.getDisplayName().equals(block.getName()), "Clearing custom name lost wood title");
                }
                context.removeBlock(pos);
            }
            vanillaMenu.onClosed(player);
        }
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void creativeIconsCycleAllBlocksAndBedColors(TestContext context) {
        var fallback = new ItemStack(Items.STONE);
        for (var group : List.of(ModCreativeTab.ITEM_GROUP, ModCreativeTab.BED_ITEM_GROUP)) {
            var expected = new HashSet<Item>();
            for (String wood : ExtraVariants.WOODS) {
                if (group == ModCreativeTab.ITEM_GROUP) {
                    for (var family : BlockFamily.values()) expected.add(family.forWood(wood).asItem());
                } else {
                    for (var color : DyeColor.values()) expected.add(Beds.forWood(wood, color).asItem());
                }
            }
            var seen = new HashSet<Item>();
            for (int i = 0; i < expected.size(); i++) {
                var frame = CreativeTabIcons.getIcon(group, fallback, i * 1000L);
                context.assertTrue(!frame.isEmpty(), "Empty creative icon");
                context.assertTrue(frame == CreativeTabIcons.getIcon(group, fallback, i * 1000L + 999),
                        "Icon changed before the next second");
                seen.add(frame.getItem());
            }
            context.assertTrue(seen.equals(expected), "Creative icon cycle misses variants");
            context.assertTrue(CreativeTabIcons.getIcon(group, fallback, expected.size() * 1000L)
                    == CreativeTabIcons.getIcon(group, fallback, 0), "Creative icon cycle does not repeat");
        }
        var vanilla = Registries.ITEM_GROUP.get(Identifier.ofVanilla("building_blocks"));
        context.assertTrue(vanilla != null && CreativeTabIcons.getIcon(vanilla, fallback, 1000) == fallback,
                "Vanilla creative icon changed");
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void barrelTitlesPreserveCustomNamesAndInventory(TestContext context) {
        var player = context.createMockPlayer(GameMode.SURVIVAL);
        BlockPos pos = new BlockPos(3, 2, 3);
        for (String wood : ExtraVariants.WOODS) {
            var block = BlockFamily.BARRELS.forWood(wood);
            context.setBlockState(pos, block);
            var entity = (net.minecraft.block.entity.BarrelBlockEntity) context.getBlockEntity(pos);
            var factory = context.getBlockState(pos).createScreenHandlerFactory(context.getWorld(), context.getAbsolutePos(pos));
            context.assertTrue(factory.getDisplayName().equals(block.getName()), "Wrong barrel title: " + wood);
            entity.setStack(0, new net.minecraft.item.ItemStack(net.minecraft.item.Items.DIAMOND, 7));
            var menu = factory.createMenu(1, player.getInventory(), player);
            context.assertTrue(menu instanceof net.minecraft.screen.GenericContainerScreenHandler container
                    && container.getRows() == 3 && container.getInventory().getStack(0).getCount() == 7,
                    "Barrel menu or contents changed: " + wood);
            menu.onClosed(player);
            for (var name : List.of(net.minecraft.text.Text.literal("My supplies"), net.minecraft.text.Text.translatable("container.barrel"))) {
                var stack = new net.minecraft.item.ItemStack(block);
                stack.set(net.minecraft.component.DataComponentTypes.CUSTOM_NAME, name);
                entity.readComponents(stack);
                context.assertTrue(factory.getDisplayName().equals(name), "Custom barrel name overridden: " + wood);
            }
            context.removeBlock(pos);
        }
        context.complete();
    }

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
