package net.xanthian.variantvanillablocks.test;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.registries.ForgeRegistries;
import net.xanthian.variantvanillablocks.Initialise;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.block.PistonHeads;
import net.xanthian.variantvanillablocks.block.Woods;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static net.xanthian.variantvanillablocks.test.VariantGameTests.check;
import static net.xanthian.variantvanillablocks.test.VariantGameTests.craft;
import static net.xanthian.variantvanillablocks.test.VariantGameTests.grid;

/** Only run when the mods are there: gradlew runGameTestServer -PcompatTest */
@GameTestHolder(Initialise.MOD_ID)
public class CompatGameTests {

    private static final BlockPos CENTRE = new BlockPos(4, 2, 4);

    @GameTestGenerator
    public static List<TestFunction> tests() {
        List<TestFunction> tests = new ArrayList<>();
        if (ModList.get().isLoaded("vsas")) add(tests, "vsas_grindstones", CompatGameTests::vsasGrindstones);
        if (ModList.get().isLoaded("everycomp") && ModList.get().isLoaded("biomesoplenty")) {
            add(tests, "every_compat_blocks", CompatGameTests::everyCompatBlocks);
            add(tests, "every_compat_classic", CompatGameTests::everyCompatClassic);
            add(tests, "every_compat_recipes", CompatGameTests::everyCompatRecipes);
            add(tests, "every_compat_piston", CompatGameTests::everyCompatPiston);
        }
        return tests;
    }

    private static void add(List<TestFunction> tests, String name, Consumer<GameTestHelper> test) {
        tests.add(new TestFunction("compat", name, Initialise.MOD_ID + ":empty", 100, 0, true, test));
    }

    private static Item item(String id) {
        ResourceLocation key = ResourceLocation.parse(id);
        check(ForgeRegistries.ITEMS.containsKey(key), "missing item " + id);
        return ForgeRegistries.ITEMS.getValue(key);
    }

    private static Item grindstone(GameTestHelper helper, Item planks, Item stick) {
        ItemStack p = new ItemStack(planks), s = new ItemStack(stick);
        return craft(helper, grid(List.of(s, new ItemStack(Items.STONE_SLAB), s, p, ItemStack.EMPTY, p), 3));
    }

    private static void vsasGrindstones(GameTestHelper helper) {
        for (String wood : Woods.ALL) {
            Item planks = item("minecraft:" + wood + "_planks");
            Item result = grindstone(helper, planks, Items.STICK);
            check(!(ForgeRegistries.ITEMS.getKey(result).getNamespace().equals(Initialise.MOD_ID)), "vanilla sticks gave " + result);
            if (wood.equals("dark_oak")) continue;
            check(helper.getLevel().getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath(Initialise.MOD_ID, wood + "_grindstone")).isEmpty(), "recipe " + wood);
            result = grindstone(helper, planks, wood.equals("oak") ? Items.STICK : item("vsas:sticks/" + wood + "_stick"));
            check(ForgeRegistries.ITEMS.getKey(result).getNamespace().equals("vsas"), wood + " sticks gave " + result);
        }
        helper.succeed();
    }

    /** Both modules' blocks exist, and our hooks treat them as variants. */
    private static void everyCompatBlocks(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        BlockPos pos = helper.absolutePos(CENTRE);
        for (BlockFamily family : BlockFamily.values()) {
            Block block = find(family.path);
            check(BlockFamily.isVariant(block, family.vanilla), "not linked " + block);
            check(PoiTypes.hasPoi(block.defaultBlockState()) == PoiTypes.hasPoi(family.vanilla.defaultBlockState()), "poi " + block);
            check(!Block.getDrops(block.defaultBlockState(), helper.getLevel(), pos, null, null, new ItemStack(Items.DIAMOND_PICKAXE)).isEmpty()
                    || Block.getDrops(family.vanilla.defaultBlockState(), helper.getLevel(), pos, null, null, new ItemStack(Items.DIAMOND_PICKAXE)).isEmpty(), "drops " + block);
            if (block instanceof EntityBlock entity && family != BlockFamily.CHESTS) {
                check(entity.newBlockEntity(pos, block.defaultBlockState()).getType().isValid(block.defaultBlockState()), "entity " + block);
            }
            if (List.of(BlockFamily.CRAFTING_TABLES, BlockFamily.CARTOGRAPHY_TABLES, BlockFamily.GRINDSTONES,
                    BlockFamily.LOOMS, BlockFamily.SMITHING_TABLES).contains(family)) {
                helper.setBlock(CENTRE, block);
                MenuProvider provider = helper.getBlockState(CENTRE).getMenuProvider(helper.getLevel(), pos);
                AbstractContainerMenu menu = provider.createMenu(1, player.getInventory(), player);
                player.setPos(Vec3.atCenterOf(pos.above()));
                check(menu.stillValid(player), "menu closes " + block);
            }
        }
        helper.succeed();
    }

    /**
     * The older types come from Every Compat's own module when it has one, otherwise from ours, under the same ids.
     * Either way chests work and the placeholder point of interest that saved worlds may hold still exists.
     */
    private static void everyCompatClassic(GameTestHelper helper) {
        String builtIn = "net.mehvahdjukaar.every_compat.modules.variants.VariantVanillaBlocksModule";
        boolean hasBuiltIn;
        try {
            Class.forName(builtIn, false, CompatGameTests.class.getClassLoader());
            hasBuiltIn = true;
        } catch (ClassNotFoundException e) {
            hasBuiltIn = false;
        }
        // Every Compat's module makes its blocks from anonymous classes inside it; ours uses vanilla's.
        Block table = find("crafting_table");
        check(table.getClass().getName().startsWith(builtIn) == hasBuiltIn, "crafting table from " + table.getClass().getName());
        for (BlockFamily family : BlockFamily.values()) {
            if (List.of(BlockFamily.LOOMS, BlockFamily.JUKEBOXES, BlockFamily.NOTE_BLOCKS, BlockFamily.PISTONS,
                    BlockFamily.STICKY_PISTONS).contains(family)) continue;
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("everycomp", "vvb/biomesoplenty/fir_" + family.path);
            check(ForgeRegistries.BLOCKS.containsKey(id), "missing " + id);
            check(ForgeRegistries.ITEMS.containsKey(id), "missing item " + id);
        }
        check(ForgeRegistries.POI_TYPES.containsKey(ResourceLocation.fromNamespaceAndPath("everycomp", "vvb_beehive")), "legacy poi");

        helper.setBlock(CENTRE, find("chest"));
        if (!(helper.getBlockEntity(CENTRE) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest)) {
            throw new net.minecraft.gametest.framework.GameTestAssertException("no chest entity: " + helper.getBlockEntity(CENTRE));
        }
        check(chest.getType().isValid(helper.getBlockState(CENTRE)), "chest entity type");
        chest.setItem(0, new ItemStack(Items.DIAMOND));
        check(chest.getItem(0).is(Items.DIAMOND), "chest holds items");
        helper.succeed();
    }

    private static Block find(String path) {
        for (String module : List.of("vvb", "vvbx")) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("everycomp", module + "/biomesoplenty/fir_" + path);
            if (ForgeRegistries.BLOCKS.containsKey(id)) return ForgeRegistries.BLOCKS.getValue(id);
        }
        throw new net.minecraft.gametest.framework.GameTestAssertException("missing fir_" + path);
    }

    /** Vanilla's any-wood recipes also match fir planks, but must not win. */
    private static void everyCompatRecipes(GameTestHelper helper) {
        ItemStack fir = new ItemStack(item("biomesoplenty:fir_planks")), slab = new ItemStack(item("biomesoplenty:fir_slab")), none = ItemStack.EMPTY;
        ItemStack string = new ItemStack(Items.STRING), cobble = new ItemStack(Items.COBBLESTONE), redstone = new ItemStack(Items.REDSTONE);
        expect(helper, "crafting_table", grid(List.of(fir, fir, fir, fir), 2));
        expect(helper, "chest", grid(List.of(fir, fir, fir, fir, none, fir, fir, fir, fir), 3));
        expect(helper, "barrel", grid(List.of(fir, slab, fir, fir, none, fir, fir, slab, fir), 3));
        expect(helper, "loom", grid(List.of(string, string, fir, fir), 2));
        expect(helper, "note_block", grid(List.of(fir, fir, fir, fir, redstone, fir, fir, fir, fir), 3));
        expect(helper, "jukebox", grid(List.of(fir, fir, fir, fir, new ItemStack(Items.DIAMOND), fir, fir, fir, fir), 3));
        expect(helper, "piston", grid(List.of(fir, fir, fir, cobble, new ItemStack(Items.IRON_INGOT), cobble, cobble, redstone, cobble), 3));
        expect(helper, "sticky_piston", grid(List.of(new ItemStack(Items.SLIME_BALL), new ItemStack(find("piston"))), 1));
        // Every Compat copies the condition on our grindstone recipe.
        Item grindstone = grindstone(helper, fir.getItem(), Items.STICK);
        check(grindstone == (ModList.get().isLoaded("vsas") ? Items.AIR : find("grindstone").asItem()), "grindstone recipe gave " + grindstone);
        helper.succeed();
    }

    private static void expect(GameTestHelper helper, String path, net.minecraft.world.inventory.CraftingContainer grid) {
        Item result = craft(helper, grid);
        check(result == find(path).asItem(), path + " recipe gave " + ForgeRegistries.ITEMS.getKey(result));
    }

    private static void everyCompatPiston(GameTestHelper helper) {
        Block piston = find("sticky_piston"), head = find("piston_head");
        check(PistonHeads.forBlock(piston, Blocks.PISTON_HEAD) == head, "head lookup");
        BlockPos base = new BlockPos(2, 2, 4), front = base.east();
        helper.setBlock(base, piston.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.EAST));
        helper.setBlock(front, find("piston"));
        helper.startSequence()
                .thenExecute(() -> helper.setBlock(base.west(), Blocks.REDSTONE_BLOCK))
                .thenExecuteAfter(8, () -> {
                    helper.assertBlockPresent(head, front);
                    helper.assertBlockPresent(find("piston"), front.east());
                    helper.setBlock(base.west(), Blocks.AIR);
                })
                .thenExecuteAfter(8, () -> helper.assertBlockPresent(find("piston"), front))
                .thenSucceed();
    }
}