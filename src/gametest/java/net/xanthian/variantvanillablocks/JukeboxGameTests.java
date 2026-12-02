package net.xanthian.variantvanillablocks;

import java.util.*;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.*;
import net.minecraft.block.entity.*;
import net.minecraft.component.type.JukeboxPlayableComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.AllayEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.*;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.Registries;
import net.minecraft.test.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import net.minecraft.world.GameMode;
import net.xanthian.variantvanillablocks.block.*;

public class JukeboxGameTests implements FabricGameTest {
    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void recordsPlaybackAutomationSaveEjectionAndBreaking(TestContext context) {
        var world = context.getWorld();
        var player = context.createMockPlayer(GameMode.SURVIVAL);
        BlockPos relative = new BlockPos(3, 2, 3), pos = context.getAbsolutePos(relative);
        for (Block block : Jukeboxes.MOD_JUKEBOXES.values()) {
            for (Item disc : List.of(Items.MUSIC_DISC_CAT, Items.MUSIC_DISC_PIGSTEP, Items.MUSIC_DISC_CREATOR)) {
                context.setBlockState(relative, block);
                var entity = (JukeboxBlockEntity) context.getBlockEntity(relative);
                context.assertTrue(entity.getType() == BlockEntityType.JUKEBOX && entity.isValid(0, new ItemStack(disc)), "Native jukebox inventory missing");
                var stack = new ItemStack(disc, 2);
                JukeboxPlayableComponent.tryPlayStack(world, pos, stack, player);
                context.assertTrue(stack.getCount() == 1 && entity.getStack().isOf(disc) && entity.getManager().isPlaying(), "Disc insertion/playback failed: " + block);
                context.expectBlockProperty(relative, JukeboxBlock.HAS_RECORD, true);
                var state = context.getBlockState(relative);
                context.assertTrue(state.getComparatorOutput(world, pos) == entity.getComparatorOutput()
                        && state.getComparatorOutput(world, pos) > 0, "Comparator output missing");
                context.assertTrue(state.getWeakRedstonePower(world, pos, Direction.NORTH) == 15, "Playing redstone output missing");
                context.assertTrue(!entity.isValid(0, new ItemStack(disc)), "Occupied jukebox accepts another disc");
                var nativeInventory = new JukeboxBlockEntity(pos, Blocks.JUKEBOX.getDefaultState());
                for (var destination : List.of(new SimpleInventory(1), new SimpleInventory(new ItemStack(Items.STONE)),
                        new SimpleInventory(new ItemStack(disc)))) {
                    context.assertTrue(entity.canTransferTo(destination, 0, entity.getStack())
                            == nativeInventory.canTransferTo(destination, 0, entity.getStack()), "Automation transfer differs from vanilla");
                }
                context.assertTrue(((JukeboxBlock) block).getTicker(world, state, BlockEntityType.JUKEBOX) != null, "Playback ticker missing");
                long ticks = entity.getManager().getTicksSinceSongStarted();
                JukeboxBlockEntity.tick(world, pos, state, entity);
                context.assertTrue(entity.getManager().getTicksSinceSongStarted() == ticks + 1, "Song did not advance");
                var restored = (JukeboxBlockEntity) BlockEntity.createFromNbt(pos, state,
                        entity.createNbtWithIdentifyingData(world.getRegistryManager()), world.getRegistryManager());
                context.assertTrue(restored != null && restored.getStack().isOf(disc)
                        && restored.getManager().getTicksSinceSongStarted() == entity.getManager().getTicksSinceSongStarted(), "Saved disc/playback state lost");
                entity.dropRecord();
                context.expectBlockProperty(relative, JukeboxBlock.HAS_RECORD, false);
                context.assertTrue(!entity.getManager().isPlaying() && entity.getStack().isEmpty(), "Ejection did not stop playback");
                context.expectItem(disc);
                context.killAllEntities(ItemEntity.class);
                JukeboxPlayableComponent.tryPlayStack(world, pos, new ItemStack(disc), player);
                world.breakBlock(pos, true);
                context.expectItem(disc);
                context.expectItem(block.asItem());
                context.killAllEntities(ItemEntity.class);
            }
        }
        context.complete();
    }

    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void dancingAndWoodRecipesRetainNativeRules(TestContext context) throws Exception {
        var world = context.getWorld();
        BlockPos relative = new BlockPos(3, 2, 3), pos = context.getAbsolutePos(relative);
        var allay = EntityType.ALLAY.create(world);
        var parrot = EntityType.PARROT.create(world);
        allay.refreshPositionAndAngles(pos.getX(), pos.getY() + 1, pos.getZ(), 0, 0);
        parrot.refreshPositionAndAngles(pos.getX(), pos.getY() + 1, pos.getZ(), 0, 0);
        var shouldStop = AllayEntity.class.getDeclaredMethod("shouldStopDancing");
        shouldStop.setAccessible(true);
        for (Block block : Jukeboxes.MOD_JUKEBOXES.values()) {
            context.setBlockState(relative, block);
            allay.updateJukeboxPos(pos, true);
            context.assertTrue(!(boolean) shouldStop.invoke(allay), "Allay rejects variant jukebox");
            parrot.setNearbySongPlaying(pos, true);
            parrot.tickMovement();
            context.assertTrue(parrot.isSongPlaying(), "Parrot rejects variant jukebox");
            context.setBlockState(relative, Blocks.OAK_PLANKS);
            context.assertTrue((boolean) shouldStop.invoke(allay), "Allay keeps dancing at removed jukebox");
            parrot.tickMovement();
            context.assertTrue(!parrot.isSongPlaying(), "Parrot keeps dancing at removed jukebox");
        }
        for (String wood : ExtraVariants.WOODS) for (String other : ExtraVariants.WOODS) {
            var stacks = new ArrayList<ItemStack>();
            var plank = Registries.ITEM.get(Identifier.ofVanilla(wood + "_planks"));
            for (int i = 0; i < 9; i++) stacks.add(new ItemStack(i == 4 ? Items.DIAMOND : plank));
            stacks.set(0, new ItemStack(Registries.ITEM.get(Identifier.ofVanilla(other + "_planks"))));
            var input = CraftingRecipeInput.create(3, 3, stacks);
            var recipe = world.getRecipeManager().getFirstMatch(RecipeType.CRAFTING, input, world).orElseThrow();
            var expected = wood.equals(other) ? BlockFamily.JUKEBOXES.forWood(wood) : Blocks.JUKEBOX;
            context.assertTrue(recipe.value().craft(input, world.getRegistryManager()).isOf(expected.asItem()), "Jukebox wood recipe mismatch");
        }
        context.complete();
    }
}
