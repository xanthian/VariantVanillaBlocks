package net.xanthian.variantvanillablocks;

import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.*;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.passive.AllayBrain;
import net.minecraft.item.*;
import net.minecraft.test.*;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.*;
import net.minecraft.world.GameMode;
import net.xanthian.variantvanillablocks.block.NoteBlocks;

public class NoteBlockGameTests implements FabricGameTest {
    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void birthdaySongAcceptsAllStylesAndStillRequiresCake(TestContext context) {
        var world = context.getWorld();
        var advancement = world.getServer().getAdvancementLoader().get(net.minecraft.util.Identifier.ofVanilla("husbandry/allay_deliver_cake_to_note_block"));
        context.assertTrue(advancement != null, "Birthday Song advancement missing");
        var conditions = (net.minecraft.advancement.criterion.ItemCriterion.Conditions) advancement.value().criteria()
                .get("allay_deliver_cake_to_note_block").conditions();
        var player = context.createMockPlayer(GameMode.SURVIVAL);
        BlockPos relative = new BlockPos(3, 2, 3), pos = context.getAbsolutePos(relative);
        var styles = new java.util.ArrayList<Block>(NoteBlocks.MOD_NOTE_BLOCKS.values());
        styles.add(Blocks.NOTE_BLOCK);
        styles.add(Blocks.OAK_PLANKS);
        for (Block block : styles) for (Item item : List.of(Items.CAKE, Items.BREAD)) {
            context.setBlockState(relative, block);
            var parameters = new net.minecraft.loot.context.LootContextParameterSet.Builder(world)
                    .add(net.minecraft.loot.context.LootContextParameters.ORIGIN, Vec3d.ofCenter(pos))
                    .add(net.minecraft.loot.context.LootContextParameters.THIS_ENTITY, player)
                    .add(net.minecraft.loot.context.LootContextParameters.BLOCK_STATE, context.getBlockState(relative))
                    .add(net.minecraft.loot.context.LootContextParameters.TOOL, new ItemStack(item))
                    .build(net.minecraft.loot.context.LootContextTypes.ADVANCEMENT_LOCATION);
            var loot = new net.minecraft.loot.context.LootContext.Builder(parameters).build(java.util.Optional.empty());
            context.assertTrue(conditions.test(loot) == (block != Blocks.OAK_PLANKS && item == Items.CAKE),
                    "Birthday Song block/cake requirements changed incorrectly: " + block + "/" + item);
        }
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void uniformPlanksCraftVariantsAndMixedPlanksCraftVanilla(TestContext context) {
        var world = context.getWorld();
        for (String wood : net.xanthian.variantvanillablocks.block.ExtraVariants.WOODS) {
            for (String other : net.xanthian.variantvanillablocks.block.ExtraVariants.WOODS) {
                var plank = net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.ofVanilla(wood + "_planks"));
                var stacks = new java.util.ArrayList<ItemStack>();
                for (int i = 0; i < 9; i++) stacks.add(new ItemStack(i == 4 ? Items.REDSTONE : plank));
                stacks.set(0, new ItemStack(net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.ofVanilla(other + "_planks"))));
                var input = net.minecraft.recipe.input.CraftingRecipeInput.create(3, 3, stacks);
                var entry = world.getRecipeManager().getFirstMatch(net.minecraft.recipe.RecipeType.CRAFTING, input, world).orElseThrow();
                var output = entry.value().craft(input, world.getRegistryManager());
                var expected = wood.equals(other) ? net.xanthian.variantvanillablocks.block.BlockFamily.NOTE_BLOCKS.forWood(wood) : Blocks.NOTE_BLOCK;
                context.assertTrue(output.isOf(expected.asItem()), "Wrong note block recipe result: " + wood + "/" + other);
            }
        }
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void placementInstrumentsTuningRedstoneAndPlaybackMatchVanilla(TestContext context) {
        var world = context.getWorld();
        var player = context.createMockPlayer(GameMode.SURVIVAL);
        BlockPos relative = new BlockPos(2, 2, 2), pos = context.getAbsolutePos(relative);
        BlockPos control = new BlockPos(5, 2, 2), controlPos = context.getAbsolutePos(control);
        var hit = new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos, false);
        for (Block block : NoteBlocks.MOD_NOTE_BLOCKS.values()) {
            context.setBlockState(relative.down(), Blocks.OAK_PLANKS);
            context.removeBlock(relative);
            var placement = new ItemPlacementContext(player, Hand.MAIN_HAND, new ItemStack(block),
                    new BlockHitResult(Vec3d.ofCenter(pos.down()), Direction.UP, pos.down(), false));
            var placed = block.getPlacementState(placement);
            context.assertTrue(placed != null && placed.get(NoteBlock.INSTRUMENT) == Blocks.OAK_PLANKS.getDefaultState().getInstrument(), "Placement instrument: " + block);
            context.setBlockState(relative, placed);
            context.setBlockState(control, Blocks.NOTE_BLOCK);
            for (Block under : List.of(Blocks.STONE, Blocks.SAND, Blocks.GLASS, Blocks.OAK_PLANKS,
                    Blocks.GOLD_BLOCK, Blocks.CLAY, Blocks.PACKED_ICE, Blocks.WHITE_WOOL, Blocks.BONE_BLOCK,
                    Blocks.IRON_BLOCK, Blocks.SOUL_SAND, Blocks.PUMPKIN, Blocks.EMERALD_BLOCK,
                    Blocks.HAY_BLOCK, Blocks.GLOWSTONE, Blocks.AIR)) {
                context.setBlockState(relative.down(), under);
                context.setBlockState(control.down(), under);
                context.assertTrue(context.getBlockState(relative).get(NoteBlock.INSTRUMENT)
                        == context.getBlockState(control).get(NoteBlock.INSTRUMENT), "Instrument differs: " + block + " / " + under);
            }
            for (Block top : List.of(Blocks.SKELETON_SKULL, Blocks.WITHER_SKELETON_SKULL, Blocks.ZOMBIE_HEAD,
                    Blocks.CREEPER_HEAD, Blocks.DRAGON_HEAD, Blocks.PIGLIN_HEAD, Blocks.PLAYER_HEAD, Blocks.STONE, Blocks.AIR)) {
                context.setBlockState(relative.up(), top);
                context.setBlockState(control.up(), top);
                var state = context.getBlockState(relative);
                var nativeState = context.getBlockState(control);
                context.assertTrue(state.get(NoteBlock.INSTRUMENT) == nativeState.get(NoteBlock.INSTRUMENT), "Head instrument differs: " + top);
                context.assertTrue(state.onSyncedBlockEvent(world, pos, 0, 0)
                        == nativeState.onSyncedBlockEvent(world, controlPos, 0, 0), "Playback/custom-head sound handling differs");
            }
            for (int note = 0; note < 25; note++) {
                var state = context.getBlockState(relative);
                state.onUse(world, player, hit);
                context.expectBlockProperty(relative, NoteBlock.NOTE, (note + 1) % 25);
            }
            var state = context.getBlockState(relative);
            context.assertTrue(state.onUseWithItem(new ItemStack(Items.CREEPER_HEAD), world, player, Hand.MAIN_HAND, hit)
                    == ItemActionResult.SKIP_DEFAULT_BLOCK_INTERACTION, "Head placement would tune note instead");
            state.onBlockBreakStart(world, pos, player);
            context.expectBlockProperty(relative, NoteBlock.NOTE, 0);
            context.setBlockState(relative.east(), Blocks.REDSTONE_BLOCK);
            context.expectBlockProperty(relative, NoteBlock.POWERED, true);
            context.removeBlock(relative.east());
            context.expectBlockProperty(relative, NoteBlock.POWERED, false);
            context.removeBlock(relative);
            context.removeBlock(control);
        }
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void allaysRetainVariantDeliveryTargetsAndRespectCooldown(TestContext context) throws Exception {
        var world = context.getWorld();
        BlockPos relative = new BlockPos(3, 2, 3), pos = context.getAbsolutePos(relative);
        var allay = EntityType.ALLAY.create(world);
        var check = AllayBrain.class.getDeclaredMethod("shouldGoTowardsNoteBlock", LivingEntity.class, Brain.class, GlobalPos.class);
        check.setAccessible(true);
        for (Block block : NoteBlocks.MOD_NOTE_BLOCKS.values()) {
            context.setBlockState(relative, block);
            AllayBrain.rememberNoteBlock(allay, pos);
            var target = GlobalPos.create(world.getRegistryKey(), pos);
            context.assertTrue((boolean) check.invoke(null, allay, allay.getBrain(), target), "Allay rejects variant note block: " + block);
            allay.getBrain().forget(MemoryModuleType.LIKED_NOTEBLOCK_COOLDOWN_TICKS);
            context.assertTrue(!(boolean) check.invoke(null, allay, allay.getBrain(), target), "Allay ignores expired cooldown");
            AllayBrain.rememberNoteBlock(allay, pos);
            context.setBlockState(relative, Blocks.OAK_PLANKS);
            context.assertTrue(!(boolean) check.invoke(null, allay, allay.getBrain(), target), "Allay accepts unrelated block");
        }
        context.complete();
    }
}
