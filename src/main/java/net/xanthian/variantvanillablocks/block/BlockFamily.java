package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

/** Ties each block type to its vanilla block and that block's wood; a null wood means vanilla is a separate style. */
public enum BlockFamily {
    BARRELS("barrel", "spruce", Blocks.BARREL, Barrels.VARIANTS),
    BEEHIVES("beehive", "oak", Blocks.BEEHIVE, Beehives.VARIANTS),
    BOOKSHELVES("bookshelf", "oak", Blocks.BOOKSHELF, Bookshelves.VARIANTS),
    CARTOGRAPHY_TABLES("cartography_table", "dark_oak", Blocks.CARTOGRAPHY_TABLE, CartographyTables.VARIANTS),
    CHESTS("chest", null, Blocks.CHEST, Chests.VARIANTS),
    CHISELED_BOOKSHELVES("chiseled_bookshelf", "oak", Blocks.CHISELED_BOOKSHELF, ChiseledBookshelves.VARIANTS),
    COMPOSTERS("composter", "spruce", Blocks.COMPOSTER, Composters.VARIANTS),
    CRAFTING_TABLES("crafting_table", "oak", Blocks.CRAFTING_TABLE, CraftingTables.VARIANTS),
    FLETCHING_TABLES("fletching_table", "birch", Blocks.FLETCHING_TABLE, FletchingTables.VARIANTS),
    GRINDSTONES("grindstone", "dark_oak", Blocks.GRINDSTONE, Grindstones.VARIANTS),
    PISTONS("piston", "oak", Blocks.PISTON, Pistons.VARIANTS),
    STICKY_PISTONS("sticky_piston", "oak", Blocks.STICKY_PISTON, StickyPistons.VARIANTS),
    LECTERNS("lectern", "oak", Blocks.LECTERN, Lecterns.VARIANTS),
    JUKEBOXES("jukebox", null, Blocks.JUKEBOX, Jukeboxes.VARIANTS),
    LOOMS("loom", "oak", Blocks.LOOM, Looms.VARIANTS),
    NOTE_BLOCKS("note_block", null, Blocks.NOTE_BLOCK, NoteBlocks.VARIANTS),
    SMITHING_TABLES("smithing_table", "mangrove", Blocks.SMITHING_TABLE, SmithingTables.VARIANTS),
    SMOKERS("smoker", "oak", Blocks.SMOKER, Smokers.VARIANTS);

    private static Map<Block, BlockFamily> byBlock = Map.of();

    public final String path;
    public final Block vanilla;
    private final String vanillaWood;
    private final Map<String, RegistryObject<Block>> variants;

    BlockFamily(String path, String vanillaWood, Block vanilla, Map<String, RegistryObject<Block>> variants) {
        this.path = path;
        this.vanillaWood = vanillaWood;
        this.vanilla = vanilla;
        this.variants = variants;
    }

    /** Builds the lookup once blocks exist. Earlier queries safely report "not a variant". */
    public static void initialise() {
        Map<Block, BlockFamily> map = new IdentityHashMap<>();
        for (BlockFamily family : values()) {
            family.variants.values().forEach(block -> map.put(block.get(), family));
        }
        byBlock = map;
    }

    /** Treats another mod's block as a variant of this family. Call after {@link #initialise()}. */
    public void add(Block block) {
        byBlock.put(block, this);
    }

    /** The family this variant belongs to, or null for vanilla and other mods' blocks. */
    @Nullable
    public static BlockFamily of(Block block) {
        return byBlock.get(block);
    }

    public static boolean isVariant(Block block, Block vanilla) {
        BlockFamily family = of(block);
        return family != null && family.vanilla == vanilla;
    }

    public static boolean isVariant(BlockState state, Block vanilla) {
        return isVariant(state.getBlock(), vanilla);
    }

    /** True when another mod's version is used instead: ours stay for placed blocks, but cannot be crafted and are hidden. */
    public boolean isReplaced() {
        return this == GRINDSTONES && ModList.get().isLoaded("vsas");
    }

    public Map<String, RegistryObject<Block>> variants() {
        return variants;
    }

    /** The block for this wood, which is the vanilla block when vanilla already uses it. */
    public Block forWood(String wood) {
        RegistryObject<Block> variant = variants.get(wood);
        if (variant != null) return variant.get();
        if (wood.equals(vanillaWood)) return vanilla;
        throw new IllegalArgumentException("Missing wood variant: " + wood + "_" + path);
    }
}
