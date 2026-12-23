package net.xanthian.variantvanillablocks.compat;

import net.mehvahdjukaar.every_compat.EveryCompat;
import net.mehvahdjukaar.every_compat.api.AbstractSimpleEntrySet;
import net.mehvahdjukaar.every_compat.api.CompatModule;
import net.mehvahdjukaar.every_compat.api.EntrySet;
import net.mehvahdjukaar.every_compat.api.EveryCompatAPI;
import net.mehvahdjukaar.every_compat.api.PaletteStrategies;
import net.mehvahdjukaar.every_compat.api.PaletteStrategy;
import net.mehvahdjukaar.every_compat.api.SimpleEntrySet;
import net.mehvahdjukaar.every_compat.api.SimpleModule;
import net.mehvahdjukaar.every_compat.api.TextureInfo;
import net.mehvahdjukaar.every_compat.common_classes.CompatChestBlock;
import net.mehvahdjukaar.every_compat.common_classes.CompatChestBlockEntity;
import net.mehvahdjukaar.every_compat.common_classes.CompatChestBlockRenderer;
import net.mehvahdjukaar.every_compat.common_classes.CompatChestItem;
import net.mehvahdjukaar.every_compat.common_classes.CompatChestTexture;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.moonlight.api.resources.pack.ResourceGenTask;
import net.mehvahdjukaar.moonlight.api.resources.textures.Palette;
import net.mehvahdjukaar.moonlight.api.resources.textures.PaletteColor;
import net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodTypes;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CartographyTableBlock;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.FletchingTableBlock;
import net.minecraft.world.level.block.GrindstoneBlock;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LoomBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.SmithingTableBlock;
import net.minecraft.world.level.block.SmokerBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.xanthian.variantvanillablocks.Initialise;
import net.xanthian.variantvanillablocks.block.Barrels;
import net.xanthian.variantvanillablocks.block.Beehives;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.block.BlockRegistration;
import net.xanthian.variantvanillablocks.block.BlockRegistration.VariantBlockItem;
import net.xanthian.variantvanillablocks.block.Bookshelves;
import net.xanthian.variantvanillablocks.block.CartographyTables;
import net.xanthian.variantvanillablocks.block.Chests;
import net.xanthian.variantvanillablocks.block.ChiseledBookshelves;
import net.xanthian.variantvanillablocks.block.Composters;
import net.xanthian.variantvanillablocks.block.CraftingTables;
import net.xanthian.variantvanillablocks.block.FletchingTables;
import net.xanthian.variantvanillablocks.block.Grindstones;
import net.xanthian.variantvanillablocks.block.Jukeboxes;
import net.xanthian.variantvanillablocks.block.Lecterns;
import net.xanthian.variantvanillablocks.block.Looms;
import net.xanthian.variantvanillablocks.block.NoteBlocks;
import net.xanthian.variantvanillablocks.block.PistonHeads;
import net.xanthian.variantvanillablocks.block.Pistons;
import net.xanthian.variantvanillablocks.block.SmithingTables;
import net.xanthian.variantvanillablocks.block.Smokers;
import net.xanthian.variantvanillablocks.block.StickyPistons;
import net.xanthian.variantvanillablocks.utils.ModCreativeModTabs;
import net.xanthian.variantvanillablocks.utils.WoodRecipeResults;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Every Compat makes our blocks in other mods' woods. Older Every Compat versions ship their own module for our
 * original block types, which recolours parts that should stay the same, like chest trim and compost. Ours replaces
 * it under the same ids, so worlds keep their blocks. Only load this class when Every Compat is installed.
 */
public final class EveryCompatSupport {

    /** The module older Every Compat versions ship for us. */
    public static final String BUILT_IN_CLASS = "net.mehvahdjukaar.every_compat.modules.variants.VariantVanillaBlocksModule";

    /** Set by EveryCompatMixin when it stops Every Compat adding its module. */
    public static volatile boolean builtInSkipped;

    /**
     * Set while our chest textures are made, so they get one steady frame. Every Compat copies the animation of
     * animated planks onto chests and leaves some frames unrecoloured, so they flash between woods.
     */
    public static final ThreadLocal<Boolean> STEADY_CHESTS = ThreadLocal.withInitial(() -> false);

    /**
     * The wood's planks colours, leaving out specks: colours on under 4% of the planks, like Nemora's sparkles.
     * Every Compat spreads every colour across the block, so a few bright specks became big pale streaks. Normal
     * planks have no colour that rare, so they are unchanged.
     */
    static final PaletteStrategy PLANKS_WITHOUT_SPECKS = PaletteStrategies.registerCached((type, manager) -> {
        var planks = PaletteStrategies.MAIN_CHILD.getPaletteAndAnimation(type, manager);
        return PaletteStrategy.PaletteAndAnimation.of(withoutSpecks(planks.palette()), planks.animation());
    });

    private EveryCompatSupport() {
    }

    /** Copies of the palettes without their specks, keeping at least three colours. */
    public static List<Palette> withoutSpecks(List<Palette> palettes) {
        List<Palette> result = new ArrayList<>(palettes.size());
        for (Palette palette : palettes) {
            Palette copy = palette.copy();
            int total = 0;
            for (PaletteColor color : copy.getValues()) total += color.getOccurrence();
            List<PaletteColor> specks = new ArrayList<>();
            for (PaletteColor color : copy.getValues()) {
                if (color.getOccurrence() * 25 < total) specks.add(color);
            }
            if (copy.size() - specks.size() >= 3) specks.forEach(copy::remove);
            result.add(copy);
        }
        return result;
    }

    public static void register() {
        // If the mixin could not stop it, Every Compat's module keeps those ids and ours stays off.
        if (builtInSkipped || !hasBuiltInModule()) EveryCompatAPI.registerModule(new ClassicBlocksModule());
        EveryCompatAPI.registerModule(new NewBlocksModule());
    }

    private static boolean hasBuiltInModule() {
        try {
            Class.forName(BUILT_IN_CLASS, false, EveryCompat.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    /** Lets our hooks (menus, villagers, discs, recipes...) recognise all of its variants, from every module. */
    public static void link() {
        for (CompatModule module : EveryCompatAPI.getModule(Initialise.MOD_ID)) {
            if (!(module instanceof SimpleModule simple)) continue;
            for (EntrySet<?> entry : simple.getEntries()) {
                if (entry instanceof AbstractSimpleEntrySet<?, ?, ?> set) link(set);
            }
        }
    }

    private static void link(AbstractSimpleEntrySet<?, ?, ?> set) {
        set.blocks.forEach((type, block) -> {
            if (!(type instanceof WoodType wood) || wood.isVanilla()) return;
            if (block instanceof PistonHeads.VariantHead head) PistonHeads.add(head);
            for (BlockFamily family : BlockFamily.values()) {
                if (!family.path.equals(set.typeName)) continue;
                family.add(block);
                addRecipeMaterials(wood);
                WoodRecipeResults.addVariant(wood.getId().toString(), family, block.asItem());
            }
        });
    }

    private static void addRecipeMaterials(WoodType wood) {
        for (String child : new String[]{"planks", "slab", "log", "stripped_log", "wood", "stripped_wood"}) {
            Item item = wood.getItemOfThis(child);
            if (item != null) WoodRecipeResults.addMaterial(wood.getId().toString(), item);
        }
    }

    /** What both modules share: tags, tab, fuel, recipes and textures recoloured through our own masks. */
    private abstract static class VariantModule extends SimpleModule {

        VariantModule(String shortId) {
            super(Initialise.MOD_ID, shortId, EveryCompat.MOD_ID);
        }

        /**
         * @param tag      our tag for the type; it carries the vanilla and Forge tags, like mineable and chests
         * @param base     the variant whose models, recipe and textures are copied
         * @param burnTime furnace fuel time, -1 for vanilla's lookup; woods that cannot burn never do
         */
        SimpleEntrySet.Builder<WoodType, Block> family(BlockFamily family, String tag, Supplier<Block> base,
                                                       Supplier<WoodType> baseWood, int burnTime,
                                                       Function<WoodType, Block> factory) {
            return SimpleEntrySet.builder(WoodType.class, family.path, base, baseWood, factory)
                    .addTag(modRes(tag), Registries.BLOCK)
                    .addTag(modRes(tag), Registries.ITEM)
                    .setTabKey(ModCreativeModTabs.VVB_TAB.getId())
                    .addCustomItem((wood, block, properties) -> new VariantBlockItem(block, wood.canBurn() ? burnTime : 0))
                    .defaultRecipe();
        }

        /**
         * Recolours the whole texture. Animated planks are not copied: Every Compat leaves some of their frames
         * unrecoloured, so the blocks flash between woods. A texture's own animation, like the lit smoker, stays.
         */
        void texture(SimpleEntrySet.Builder<WoodType, Block> builder, String texture) {
            builder.addTexture(TextureInfo.of(modRes("block/" + texture)).setPalette(PLANKS_WITHOUT_SPECKS).noAnimation());
        }

        /** Recolours the texture but keeps the parts that are the same on every wood, like stone, iron and books. */
        void masked(SimpleEntrySet.Builder<WoodType, Block> builder, String texture, String mask) {
            builder.addTexture(TextureInfo.of(modRes("block/" + texture), modRes("everycomp_masks/" + mask))
                    .setPalette(PLANKS_WITHOUT_SPECKS).noAnimation());
        }

        static BlockBehaviour.Properties properties(Block vanilla, WoodType wood) {
            BlockBehaviour.Properties properties = BlockBehaviour.Properties.copy(vanilla);
            if (!wood.canBurn()) properties.ignitedByLava = false;
            return properties;
        }
    }

    /**
     * The block types Every Compat's own module covers. Names, base blocks and the short id match it, so worlds made
     * with it keep their blocks.
     */
    private static final class ClassicBlocksModule extends VariantModule {

        private final SimpleEntrySet<WoodType, Block> chests;

        private ClassicBlocksModule() {
            super("vvb");
            Supplier<WoodType> oak = () -> VanillaWoodTypes.OAK;
            Supplier<WoodType> spruce = () -> VanillaWoodTypes.SPRUCE;
            Supplier<WoodType> acacia = () -> VanillaWoodTypes.ACACIA;

            var barrels = family(BlockFamily.BARRELS, "barrels", Barrels.OAK_BARREL, oak, 300,
                    wood -> new BarrelBlock(properties(Blocks.BARREL, wood)));
            texture(barrels, "oak_barrel_bottom");
            masked(barrels, "oak_barrel_side", "barrel_side");
            masked(barrels, "oak_barrel_top", "barrel_top");
            masked(barrels, "oak_barrel_top_open", "barrel_top_open");
            addEntry(barrels.addTile(() -> BlockEntityType.BARREL).build());

            var beehives = family(BlockFamily.BEEHIVES, "beehives", Beehives.SPRUCE_BEEHIVE, spruce, -1,
                    wood -> new BeehiveBlock(properties(Blocks.BEEHIVE, wood)));
            texture(beehives, "spruce_beehive_end");
            masked(beehives, "spruce_beehive_front", "beehive_front");
            masked(beehives, "spruce_beehive_front_honey", "beehive_front_honey");
            masked(beehives, "spruce_beehive_side", "beehive_side");
            addEntry(beehives.addTile(() -> BlockEntityType.BEEHIVE).build());

            var bookshelves = family(BlockFamily.BOOKSHELVES, "bookshelves", Bookshelves.ACACIA_BOOKSHELF, acacia, 300,
                    wood -> new Block(properties(Blocks.BOOKSHELF, wood)));
            masked(bookshelves, "acacia_bookshelf", "bookshelf");
            addEntry(bookshelves.build());

            var cartographyTables = family(BlockFamily.CARTOGRAPHY_TABLES, "cartography_tables",
                    CartographyTables.OAK_CARTOGRAPHY_TABLE, oak, 300,
                    wood -> new CartographyTableBlock(properties(Blocks.CARTOGRAPHY_TABLE, wood)));
            masked(cartographyTables, "oak_cartography_table_side1", "cartography_table_side1");
            masked(cartographyTables, "oak_cartography_table_side2", "cartography_table_side2");
            texture(cartographyTables, "oak_cartography_table_side3");
            masked(cartographyTables, "oak_cartography_table_top", "cartography_table_top");
            addEntry(cartographyTables.build());

            // Chests use Every Compat's chest classes, which draw each wood's generated texture.
            var chestBuilder = family(BlockFamily.CHESTS, "chests", Chests.ACACIA_CHEST, acacia, 300,
                    wood -> new CompatChestBlock(this::chestTile, properties(Blocks.CHEST, wood)))
                    .addTile((pos, state) -> new CompatChestBlockEntity(chestTile(), pos, state))
                    .addCustomItem((wood, block, properties) -> new CompatChestItem(block, properties) {
                        @Override
                        public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> recipeType) {
                            return wood.canBurn() ? 300 : 0;
                        }
                    })
                    .addModelTransform(m -> m.addModifier((json, id, wood) -> json.replace(
                            "\"variantvanillablocks:chest/acacia_chest\"",
                            "\"" + wood.createFullIdWith(EveryCompat.MOD_ID, "chest", shortenedId(), "", "chest") + "\"")));
            chests = chestBuilder.build();
            addEntry(chests);

            var chiseledBookshelves = family(BlockFamily.CHISELED_BOOKSHELVES, "chiseled_bookshelves",
                    ChiseledBookshelves.ACACIA_CHISELED_BOOKSHELF, acacia, 300,
                    wood -> new ChiseledBookShelfBlock(properties(Blocks.CHISELED_BOOKSHELF, wood)));
            masked(chiseledBookshelves, "acacia_chiseled_bookshelf_empty", "chiseled_bookshelf_empty");
            masked(chiseledBookshelves, "acacia_chiseled_bookshelf_occupied", "chiseled_bookshelf_occupied");
            texture(chiseledBookshelves, "acacia_chiseled_bookshelf_side");
            texture(chiseledBookshelves, "acacia_chiseled_bookshelf_top");
            addEntry(chiseledBookshelves.addTile(() -> BlockEntityType.CHISELED_BOOKSHELF).build());

            var composters = family(BlockFamily.COMPOSTERS, "composters", Composters.OAK_COMPOSTER, oak, 300,
                    wood -> new ComposterBlock(properties(Blocks.COMPOSTER, wood)));
            texture(composters, "oak_composter_bottom");
            masked(composters, "oak_composter_side", "composter_side");
            texture(composters, "oak_composter_top");
            addEntry(composters.build());

            var craftingTables = family(BlockFamily.CRAFTING_TABLES, "crafting_tables",
                    CraftingTables.SPRUCE_CRAFTING_TABLE, spruce, 300,
                    wood -> new CraftingTableBlock(properties(Blocks.CRAFTING_TABLE, wood)));
            // The sides are the wood's planks under one frame-and-tools overlay that every wood shares, so
            // animated planks show through. The top is the same on every wood, but each model needs a copy.
            craftingTables.copyTexture(modRes("block/spruce_crafting_table_top"));
            addEntry(craftingTables.build());

            var fletchingTables = family(BlockFamily.FLETCHING_TABLES, "fletching_tables",
                    FletchingTables.OAK_FLETCHING_TABLE, oak, 300,
                    wood -> new FletchingTableBlock(properties(Blocks.FLETCHING_TABLE, wood)));
            masked(fletchingTables, "oak_fletching_table_front", "fletching_table_front");
            masked(fletchingTables, "oak_fletching_table_side", "fletching_table_side");
            masked(fletchingTables, "oak_fletching_table_top", "fletching_table_top");
            addEntry(fletchingTables.build());

            var grindstones = family(BlockFamily.GRINDSTONES, "grindstones", Grindstones.OAK_GRINDSTONE, oak, -1,
                    wood -> new GrindstoneBlock(properties(Blocks.GRINDSTONE, wood)));
            texture(grindstones, "oak_grindstone_pivot");
            addEntry(grindstones.build());

            var lecterns = family(BlockFamily.LECTERNS, "lecterns", Lecterns.ACACIA_LECTERN, acacia, 300,
                    wood -> new LecternBlock(properties(Blocks.LECTERN, wood)));
            masked(lecterns, "acacia_lectern_base", "lectern_base");
            masked(lecterns, "acacia_lectern_front", "lectern_front");
            texture(lecterns, "acacia_lectern_sides");
            texture(lecterns, "acacia_lectern_top");
            addEntry(lecterns.addTile(() -> BlockEntityType.LECTERN).build());

            var smithingTables = family(BlockFamily.SMITHING_TABLES, "smithing_tables",
                    SmithingTables.OAK_SMITHING_TABLE, oak, 300,
                    wood -> new SmithingTableBlock(properties(Blocks.SMITHING_TABLE, wood)));
            masked(smithingTables, "oak_smithing_table_bottom", "smithing_table_bottom");
            masked(smithingTables, "oak_smithing_table_front", "smithing_table_front");
            masked(smithingTables, "oak_smithing_table_side", "smithing_table_side");
            addEntry(smithingTables.build());

            var smokers = family(BlockFamily.SMOKERS, "smokers", Smokers.ACACIA_SMOKER, acacia, -1,
                    wood -> new SmokerBlock(properties(Blocks.SMOKER, wood)));
            for (String part : new String[]{"front", "front_on", "side", "top", "bottom"}) {
                masked(smokers, "acacia_smoker_" + part, "smoker_" + part);
            }
            addEntry(smokers.addTile(() -> BlockEntityType.SMOKER).build());
        }

        private BlockEntityType<CompatChestBlockEntity> chestTile() {
            return chests.getTile(CompatChestBlockEntity.class);
        }

        @Override
        public void registerBlockEntityRenderers(ClientHelper.BlockEntityRendererEvent event) {
            CompatChestBlockRenderer.register(event, chestTile(), shortenedId());
        }

        /** Chest textures are drawn by a renderer, not a model, so they are generated here. */
        @Override
        public void addDynamicClientResources(Consumer<ResourceGenTask> executor) {
            super.addDynamicClientResources(executor);
            executor.accept((manager, sink) -> {
                STEADY_CHESTS.set(true);
                try {
                    chests.blocks.forEach((wood, block) -> {
                        for (String part : new String[]{"chest", "chest_left", "chest_right"}) {
                            CompatChestTexture.generateChestTexture(sink, manager, shortenedId(), wood,
                                    modRes("entity/chest/acacia_" + part), modRes("everycomp_masks/" + part),
                                    modRes("everycomp_masks/" + part + "_overlay"), null);
                        }
                    });
                } finally {
                    STEADY_CHESTS.set(false);
                }
            });
        }
    }

    /** Block types added after Every Compat's module was written. */
    private static final class NewBlocksModule extends VariantModule {

        private NewBlocksModule() {
            super("vvbx");
            Supplier<WoodType> acacia = () -> VanillaWoodTypes.ACACIA;

            var looms = family(BlockFamily.LOOMS, "looms", Looms.ACACIA_LOOM, acacia, 300,
                    wood -> new LoomBlock(properties(Blocks.LOOM, wood)));
            texture(looms, "acacia_loom_bottom");
            for (String part : new String[]{"front", "side", "top"}) masked(looms, "acacia_loom_" + part, "loom_" + part);
            addEntry(looms.build());

            var jukeboxes = family(BlockFamily.JUKEBOXES, "jukeboxes", Jukeboxes.ACACIA_JUKEBOX, acacia, 300,
                    wood -> new JukeboxBlock(properties(Blocks.JUKEBOX, wood)));
            masked(jukeboxes, "acacia_jukebox_side", "jukebox_side");
            masked(jukeboxes, "acacia_jukebox_top", "jukebox_top");
            addEntry(jukeboxes.addTile(() -> BlockEntityType.JUKEBOX).build());

            var noteBlocks = family(BlockFamily.NOTE_BLOCKS, "note_blocks", NoteBlocks.ACACIA_NOTE_BLOCK, acacia, 300,
                    wood -> new NoteBlock(properties(Blocks.NOTE_BLOCK, wood)));
            masked(noteBlocks, "acacia_note_block", "note_block");
            addEntry(noteBlocks.build());

            var pistons = family(BlockFamily.PISTONS, "pistons", Pistons.ACACIA_PISTON, acacia, -1,
                    wood -> new PistonBaseBlock(false, BlockRegistration.withPistonPredicates(properties(Blocks.PISTON, wood))));
            for (String part : new String[]{"side", "top", "top_sticky"}) masked(pistons, "acacia_piston_" + part, "piston_" + part);
            // Stone on every wood, but the models still need a copy under each name.
            pistons.copyTexture(modRes("block/acacia_piston_bottom"));
            pistons.copyTexture(modRes("block/acacia_piston_inner"));
            pistons.includeModelsBlock(modRes("block/acacia_piston_inventory"));
            SimpleEntrySet<WoodType, Block> pistonSet = pistons.build();
            addEntry(pistonSet);

            var stickyPistons = family(BlockFamily.STICKY_PISTONS, "sticky_pistons", StickyPistons.ACACIA_STICKY_PISTON, acacia, -1,
                    wood -> new PistonBaseBlock(true, BlockRegistration.withPistonPredicates(properties(Blocks.STICKY_PISTON, wood))));
            stickyPistons.includeModelsBlock(modRes("block/acacia_sticky_piston_inventory"));
            SimpleEntrySet<WoodType, Block> stickySet = stickyPistons.build();
            addEntry(stickySet);

            addEntry(SimpleEntrySet.<WoodType, Block>builder(WoodType.class, "piston_head", PistonHeads.VARIANTS.get("acacia"),
                            acacia, wood -> new PistonHeads.VariantHead(properties(Blocks.PISTON_HEAD, wood),
                                    sticky -> (sticky ? stickySet : pistonSet).blocks.get(wood)))
                    .noItem().noDrops().noTab().build());
        }
    }
}
