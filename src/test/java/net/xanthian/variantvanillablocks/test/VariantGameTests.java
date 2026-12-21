package net.xanthian.variantvanillablocks.test;

import com.google.gson.JsonParser;
import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.WorkAtComposter;
import net.minecraft.world.entity.ai.goal.CatSitOnBlockGoal;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.allay.AllayAi;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.xanthian.variantvanillablocks.Initialise;
import net.xanthian.variantvanillablocks.block.Beds;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.block.BlockRegistration;
import net.xanthian.variantvanillablocks.block.PistonHeads;
import net.xanthian.variantvanillablocks.block.Woods;
import net.xanthian.variantvanillablocks.utils.ModCreativeModTabs;

import java.lang.reflect.Method;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@GameTestHolder(Initialise.MOD_ID)
@PrefixGameTestTemplate(false)
public class VariantGameTests {

    private static final String EMPTY = "empty";
    private static final BlockPos CENTRE = new BlockPos(4, 2, 4);

    static void check(boolean condition, Object message) {
        if (!condition) throw new net.minecraft.gametest.framework.GameTestAssertException(String.valueOf(message));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static BlockState copyProperties(BlockState from, Block to) {
        BlockState state = to.defaultBlockState();
        for (Property property : from.getProperties()) state = state.setValue(property, from.getValue(property));
        return state;
    }

    /** Every state of every variant behaves like the same state of its vanilla block. */
    @GameTest(template = EMPTY)
    public static void vanillaParity(GameTestHelper helper) {
        for (BlockFamily family : BlockFamily.values()) {
            family.variants().forEach((wood, block) -> compare(helper, wood, block.get(), family.vanilla));
        }
        Beds.VARIANTS.forEach((wood, beds) -> beds.forEach((colour, bed) -> compare(helper, wood, bed.get(), Beds.vanilla(colour))));
        PistonHeads.VARIANTS.forEach((wood, head) -> compare(helper, wood, head.get(), Blocks.PISTON_HEAD));
        helper.succeed();
    }

    private static void compare(GameTestHelper helper, String wood, Block block, Block vanilla) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(CENTRE);
        boolean nether = Woods.isNether(wood);
        for (BlockState expected : vanilla.getStateDefinition().getPossibleStates()) {
            BlockState state = copyProperties(expected, block);
            check(state.getDestroySpeed(level, pos) == expected.getDestroySpeed(level, pos), "hardness " + state);
            check(state.getExplosionResistance(level, pos, null) == expected.getExplosionResistance(level, pos, null), "blast " + state);
            check(state.getLightEmission(level, pos) == expected.getLightEmission(level, pos), "light " + state);
            check(state.requiresCorrectToolForDrops() == expected.requiresCorrectToolForDrops(), "tool " + state);
            check(state.getSoundType() == expected.getSoundType(), "sound " + state);
            check(state.getPistonPushReaction() == expected.getPistonPushReaction(), "push " + state);
            check(state.isRedstoneConductor(level, pos) == expected.isRedstoneConductor(level, pos), "conductor " + state);
            check(state.isSuffocating(level, pos) == expected.isSuffocating(level, pos), "suffocating " + state);
            check(state.isViewBlocking(level, pos) == expected.isViewBlocking(level, pos), "view " + state);
            check(state.canOcclude() == expected.canOcclude(), "occlude " + state);
            check(state.instrument() == expected.instrument(), "instrument " + state);
            check(state.is(BlockTags.MINEABLE_WITH_AXE) == expected.is(BlockTags.MINEABLE_WITH_AXE), "axe " + state);
            check(state.is(BlockTags.MINEABLE_WITH_PICKAXE) == expected.is(BlockTags.MINEABLE_WITH_PICKAXE), "pickaxe " + state);
            check(state.ignitedByLava() == (!nether && expected.ignitedByLava()), "lava " + state);
            check(state.getFireSpreadSpeed(level, pos, Direction.UP) == (nether ? 0 : expected.getFireSpreadSpeed(level, pos, Direction.UP)), "ignite " + state);
            check(state.getFlammability(level, pos, Direction.UP) == (nether ? 0 : expected.getFlammability(level, pos, Direction.UP)), "burn " + state);
            check(PoiTypes.forState(state).equals(PoiTypes.forState(expected)), "poi " + state);
            check(PoiTypes.hasPoi(state) == PoiTypes.hasPoi(expected), "has poi " + state);
            if (block instanceof EntityBlock entityBlock) {
                BlockEntity entity = entityBlock.newBlockEntity(pos, state);
                check(entity != null && entity.getType().isValid(state), "block entity " + state);
            }
        }
        if (block.asItem() != Items.AIR) {
            int fuel = ForgeHooks.getBurnTime(new ItemStack(vanilla), RecipeType.SMELTING);
            check(ForgeHooks.getBurnTime(new ItemStack(block), RecipeType.SMELTING) == (nether ? 0 : fuel), "fuel " + block);
            check(level.getServer().getLootData().getLootTable(block.getLootTable()) != LootTable.EMPTY, "loot " + block);
        }
    }

    /** Grindstones leave every tab when Variant Sticks and Stuff replaces them; everything else stays. */
    @GameTest(template = EMPTY)
    public static void creativeTabs(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        CreativeModeTabs.tryRebuildTabContents(level.enabledFeatures(), true, level.registryAccess());
        boolean replaced = ModList.get().isLoaded("vsas");
        for (CreativeModeTab tab : CreativeModeTabs.allTabs()) {
            for (ItemStack stack : tab.getDisplayItems()) {
                check(!replaced || BlockFamily.of(Block.byItem(stack.getItem())) != BlockFamily.GRINDSTONES, stack + " in " + tab.getDisplayName().getString());
            }
        }
        CreativeModeTab ours = ModCreativeModTabs.VVB_TAB.get();
        for (BlockFamily family : BlockFamily.values()) {
            boolean shown = !(replaced && family == BlockFamily.GRINDSTONES);
            for (String wood : Woods.ALL) {
                check(ours.contains(new ItemStack(family.forWood(wood))) == shown, wood + " " + family.path + " in our tab");
            }
        }
        if (ModList.get().isLoaded("everycomp") && ModList.get().isLoaded("biomesoplenty")) {
            Block barrel = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("everycomp", "vvb/biomesoplenty/fir_barrel"));
            check(CreativeModeTabs.allTabs().stream().anyMatch(tab -> tab.contains(new ItemStack(barrel))), "Every Compat's blocks in a tab");
        }
        helper.succeed();
    }
    /** Every Compat names our blocks in other woods from these; without one the raw key is shown. */
    @GameTest(template = EMPTY)
    public static void everyCompatNames(GameTestHelper helper) throws IOException {
        try (InputStream file = Initialise.class.getResourceAsStream("/assets/variantvanillablocks/lang/en_us.json")) {
            JsonObject names = JsonParser.parseReader(new InputStreamReader(file, StandardCharsets.UTF_8)).getAsJsonObject();
            for (BlockFamily family : BlockFamily.values()) {
                check(names.has("block_type.variantvanillablocks." + family.path), "name for " + family.path);
            }
            check(names.has("block_type.variantvanillablocks.piston_head"), "name for piston_head");
        }
        helper.succeed();
    }
    /** Variants share vanilla's own POI types, ticket counts included. */
    @GameTest(template = EMPTY)
    public static void pointsOfInterestKeepVanillaTickets(GameTestHelper helper) {
        check(PoiTypes.forState(Blocks.BEEHIVE.defaultBlockState()).orElseThrow().value().maxTickets() == 0, "beehive tickets");
        check(PoiTypes.forState(BlockFamily.LECTERNS.forWood("birch").defaultBlockState()).orElseThrow()
                .is(PoiTypes.LIBRARIAN), "birch lectern");
        BlockState foot = Beds.forWood("birch", DyeColor.RED).defaultBlockState().setValue(BedBlock.PART, BedPart.FOOT);
        check(PoiTypes.forState(foot).isEmpty(), "bed foot");
        helper.succeed();
    }

    /** Regression: this threw because the old hook asked chests for the furnace's lit property. */
    @GameTest(template = EMPTY)
    public static void catsCanTargetVariantChests(GameTestHelper helper) {
        Cat cat = helper.spawn(EntityType.CAT, 1, 2, 1);
        CatProbe goal = new CatProbe(cat);
        BlockPos pos = helper.absolutePos(CENTRE);
        for (String wood : Woods.ALL) {
            helper.setBlock(CENTRE, BlockFamily.CHESTS.forWood(wood));
            check(goal.isValidTarget(helper.getLevel(), pos), wood + " chest");
        }
        helper.setBlock(CENTRE, Blocks.CHEST);
        check(goal.isValidTarget(helper.getLevel(), pos), "vanilla chest");
        helper.setBlock(CENTRE, Blocks.FURNACE);
        check(!goal.isValidTarget(helper.getLevel(), pos), "unlit furnace");
        helper.setBlock(CENTRE, BlockFamily.BARRELS.forWood("birch"));
        check(!goal.isValidTarget(helper.getLevel(), pos), "barrel");
        helper.succeed();
    }

    private static final class CatProbe extends CatSitOnBlockGoal {
        private CatProbe(Cat cat) {
            super(cat, 1.0);
        }

        @Override
        public boolean isValidTarget(LevelReader level, BlockPos pos) {
            return super.isValidTarget(level, pos);
        }
    }

    static CraftingContainer grid(List<ItemStack> stacks, int width) {
        CraftingContainer grid = new TransientCraftingContainer(new IdleMenu(), 3, 3);
        for (int i = 0; i < stacks.size(); i++) grid.setItem(i / width * 3 + i % width, stacks.get(i));
        return grid;
    }

    static Item craft(GameTestHelper helper, CraftingContainer grid) {
        Optional<CraftingRecipe> recipe = helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel());
        return recipe.map(r -> r.assemble(grid, helper.getLevel().registryAccess()).getItem()).orElse(Items.AIR);
    }

    /** Lets a crafting grid exist without a real player. */
    private static final class IdleMenu extends AbstractContainerMenu {
        private IdleMenu() {
            super(null, 0);
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }

    /** Every recipe of ours gives its own result even though vanilla's any-wood recipe also matches. */
    @GameTest(template = EMPTY)
    public static void everyRecipeCraftsItsVariant(GameTestHelper helper) {
        int count = 0;
        for (CraftingRecipe recipe : helper.getLevel().getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            if (!recipe.getId().getNamespace().equals(Initialise.MOD_ID) || recipe.getId().getPath().startsWith("compat/")) continue;
            List<ItemStack> stacks = new ArrayList<>();
            for (Ingredient ingredient : recipe.getIngredients()) {
                check(ingredient.isEmpty() || ingredient.getItems().length > 0, "no items for " + recipe.getId());
                stacks.add(ingredient.isEmpty() ? ItemStack.EMPTY : ingredient.getItems()[0].copy());
            }
            int width = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
            Item expected = recipe.getResultItem(helper.getLevel().registryAccess()).getItem();
            Item actual = craft(helper, grid(stacks, width));
            check(actual == expected, recipe.getId() + " gave " + actual);
            count++;
        }
        check(count > 500, "only " + count + " recipes loaded");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void mixedWoodCraftsVanilla(GameTestHelper helper) {
        ItemStack oak = new ItemStack(Items.OAK_PLANKS), birch = new ItemStack(Items.BIRCH_PLANKS), none = ItemStack.EMPTY;
        check(craft(helper, grid(List.of(oak, birch, birch, oak), 2)) == Items.CRAFTING_TABLE, "mixed crafting table");
        check(craft(helper, grid(List.of(birch, birch, birch, birch), 2))
                == BlockFamily.CRAFTING_TABLES.forWood("birch").asItem(), "birch crafting table");
        check(craft(helper, grid(List.of(oak, birch, oak, oak, none, oak, oak, oak, oak), 3)) == Items.CHEST, "mixed chest");
        check(craft(helper, grid(List.of(oak, oak, oak, oak, none, oak, oak, oak, oak), 3))
                == BlockFamily.CHESTS.forWood("oak").asItem(), "oak chest");
        ItemStack wool = new ItemStack(Items.RED_WOOL);
        check(craft(helper, grid(List.of(wool, wool, wool, oak, birch, oak), 3)) == Items.RED_BED, "mixed bed");
        helper.succeed();
    }

    /** Workstation screens open on every variant, use its name and close when the player leaves. */
    @GameTest(template = EMPTY)
    public static void workstationMenus(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        BlockPos pos = helper.absolutePos(CENTRE);
        for (BlockFamily family : List.of(BlockFamily.CRAFTING_TABLES, BlockFamily.CARTOGRAPHY_TABLES, BlockFamily.GRINDSTONES,
                BlockFamily.LOOMS, BlockFamily.SMITHING_TABLES)) {
            for (String wood : Woods.ALL) {
                Block block = family.forWood(wood);
                helper.setBlock(CENTRE, block);
                MenuProvider provider = helper.getBlockState(CENTRE).getMenuProvider(helper.getLevel(), pos);
                check(provider != null, "no menu " + block);
                if (family != BlockFamily.GRINDSTONES && family != BlockFamily.SMITHING_TABLES) {
                    check(provider.getDisplayName().equals(block.getName()), "title " + block);
                }
                AbstractContainerMenu menu = provider.createMenu(1, player.getInventory(), player);
                player.setPos(Vec3.atCenterOf(pos.above()));
                check(menu.stillValid(player), "near " + block);
                player.setPos(Vec3.atCenterOf(pos.above(40)));
                check(!menu.stillValid(player), "far " + block);
                player.setPos(Vec3.atCenterOf(pos.above()));
                helper.setBlock(CENTRE, Blocks.STONE);
                check(!menu.stillValid(player), "removed " + block);
            }
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void containerTitles(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(CENTRE);
        for (String wood : Woods.ALL) {
            for (BlockFamily family : List.of(BlockFamily.BARRELS, BlockFamily.SMOKERS)) {
                helper.setBlock(CENTRE, Blocks.AIR);
                helper.setBlock(CENTRE, family.forWood(wood));
                MenuProvider provider = helper.getBlockState(CENTRE).getMenuProvider(helper.getLevel(), pos);
                check(provider != null && provider.getDisplayName().equals(family.forWood(wood).getName()), wood + " " + family.path);
            }
            Block chest = BlockFamily.CHESTS.forWood(wood);
            check(largeChestTitle(helper, chest).equals(Component.translatable("container.variantvanillablocks.large_chest", chest.getName())), "double " + wood);
        }
        check(largeChestTitle(helper, Blocks.CHEST).equals(Component.translatable("container.chestDouble")), "double vanilla");
        helper.succeed();
    }

    static Component largeChestTitle(GameTestHelper helper, Block block) {
        BlockState left = block.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH).setValue(ChestBlock.TYPE, ChestType.LEFT);
        helper.setBlock(CENTRE, left);
        helper.setBlock(CENTRE.relative(ChestBlock.getConnectedDirection(left)), left.setValue(ChestBlock.TYPE, ChestType.RIGHT));
        return left.getMenuProvider(helper.getLevel(), helper.absolutePos(CENTRE)).getDisplayName();
    }

    /** Discs go in, play, stop and come back out of every variant. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void jukeboxes(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        ServerLevel level = helper.getLevel();
        int x = 0;
        List<BlockPos> placed = new ArrayList<>();
        for (RegistryObject<Block> block : BlockFamily.JUKEBOXES.variants().values()) {
            BlockPos relative = new BlockPos(x % 6, 2, x / 6 * 3);
            x++;
            placed.add(relative);
            helper.setBlock(relative, block.get());
            BlockPos pos = helper.absolutePos(relative);
            ItemStack disc = new ItemStack(Items.MUSIC_DISC_CAT);
            player.setItemInHand(InteractionHand.MAIN_HAND, disc);
            disc.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));
            check(helper.getBlockState(relative).getValue(JukeboxBlock.HAS_RECORD), "insert " + block.getId());
            check(level.getBlockEntity(pos) instanceof JukeboxBlockEntity jukebox && jukebox.isRecordPlaying(), "play " + block.getId());
        }
        helper.runAfterDelay(30, () -> {
            for (BlockPos relative : placed) {
                JukeboxBlockEntity jukebox = (JukeboxBlockEntity) level.getBlockEntity(helper.absolutePos(relative));
                // Only a ticking block entity advances this, which needs BlockEntityType.isValid to accept the variant.
                check(jukebox != null && jukebox.saveWithoutMetadata().getLong("TickCount") > 20, "ticking " + helper.getBlockState(relative));
                jukebox.popOutRecord();
                check(!helper.getBlockState(relative).getValue(JukeboxBlock.HAS_RECORD), "eject " + helper.getBlockState(relative));
            }
            helper.succeed();
        });
    }

    @GameTestGenerator
    public static List<TestFunction> pistons() {
        List<TestFunction> tests = new ArrayList<>();
        for (String wood : Woods.ALL) {
            for (boolean sticky : new boolean[]{false, true}) {
                tests.add(new TestFunction("pistons", "piston_" + wood + (sticky ? "_sticky" : ""),
                        Initialise.MOD_ID + ":" + EMPTY, 100, 0, true, helper -> piston(helper, wood, sticky)));
            }
        }
        return tests;
    }

    /** Extends with a matching head while pushing another variant piston, then retracts, pulling it back if sticky. */
    private static void piston(GameTestHelper helper, String wood, boolean sticky) {
        Block piston = (sticky ? BlockFamily.STICKY_PISTONS : BlockFamily.PISTONS).forWood(wood);
        Block head = PistonHeads.forBlock(piston, Blocks.PISTON_HEAD);
        Block cargo = BlockFamily.PISTONS.forWood(wood);
        check(wood.equals("oak") == (head == Blocks.PISTON_HEAD), "head of " + piston);
        BlockPos base = new BlockPos(2, 2, 4), front = base.east(), beyond = front.east(), power = base.west();
        helper.setBlock(base, piston.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.EAST));
        helper.setBlock(front, cargo);
        helper.startSequence()
                .thenExecute(() -> helper.setBlock(power, Blocks.REDSTONE_BLOCK))
                .thenExecuteAfter(8, () -> {
                    helper.assertBlockPresent(head, front);
                    helper.assertBlockPresent(cargo, beyond);
                    check(helper.getBlockState(base).getValue(PistonBaseBlock.EXTENDED), "extended");
                    BlockPos at = helper.absolutePos(front);
                    ItemStack picked = helper.getBlockState(front).getCloneItemStack(
                            new BlockHitResult(Vec3.atCenterOf(at), Direction.WEST, at, false), helper.getLevel(), at, helper.makeMockPlayer());
                    check(picked.is(piston.asItem()), "pick " + picked);
                    check(helper.getBlockState(front).canSurvive(helper.getLevel(), helper.absolutePos(front)), "attached");
                    helper.setBlock(power, Blocks.AIR);
                })
                .thenExecuteAfter(8, () -> {
                    check(!helper.getBlockState(base).getValue(PistonBaseBlock.EXTENDED), "retracted");
                    helper.assertBlockPresent(sticky ? cargo : Blocks.AIR, front);
                    helper.assertBlockPresent(sticky ? Blocks.AIR : cargo, beyond);
                    helper.setBlock(power, Blocks.REDSTONE_BLOCK);
                })
                .thenExecuteAfter(8, () -> {
                    check(helper.getBlockState(front).getBlock() instanceof PistonHeadBlock, "extended again");
                    helper.setBlock(base, Blocks.AIR);
                })
                .thenExecuteAfter(2, () -> check(!(helper.getBlockState(front).getBlock() instanceof PistonHeadBlock), "orphan head"))
                .thenSucceed();
    }

    /** Farmers use variant composters and allays deliver to variant note blocks. */
    @GameTest(template = EMPTY)
    public static void mobsUseVariants(GameTestHelper helper) throws ReflectiveOperationException {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(CENTRE);
        Villager villager = helper.spawn(EntityType.VILLAGER, 1, 2, 1);
        villager.getBrain().setMemory(MemoryModuleType.JOB_SITE, GlobalPos.of(level.dimension(), pos));
        Method work = WorkAtComposter.class.getDeclaredMethod("useWorkstation", ServerLevel.class, Villager.class);
        work.setAccessible(true);
        Allay allay = helper.spawn(EntityType.ALLAY, 2, 2, 1);
        Method deposit = AllayAi.class.getDeclaredMethod("shouldDepositItemsAtLikedNoteblock", LivingEntity.class, Brain.class, GlobalPos.class);
        deposit.setAccessible(true);
        for (String wood : Woods.ALL) {
            helper.setBlock(CENTRE, BlockFamily.COMPOSTERS.forWood(wood).defaultBlockState().setValue(ComposterBlock.LEVEL, 8));
            work.invoke(new WorkAtComposter(), level, villager);
            check(helper.getBlockState(CENTRE).getValue(ComposterBlock.LEVEL) < 8, "farmer empties " + wood + " composter");
            helper.setBlock(CENTRE, BlockFamily.NOTE_BLOCKS.forWood(wood));
            allay.getBrain().setMemory(MemoryModuleType.LIKED_NOTEBLOCK_COOLDOWN_TICKS, 100);
            check((boolean) deposit.invoke(null, allay, allay.getBrain(), GlobalPos.of(level.dimension(), pos)), wood + " note block");
        }
        helper.succeed();
    }

    /** Counts guard against a family silently failing to register. */
    @GameTest(template = EMPTY)
    public static void registeredCounts(GameTestHelper helper) {
        int items = BlockRegistration.ITEMS.getEntries().size();
        int blocks = BlockRegistration.BLOCKS.getEntries().size();
        check(items == 343 && blocks == 353, items + " items, " + blocks + " blocks");
        helper.succeed();
    }
}
