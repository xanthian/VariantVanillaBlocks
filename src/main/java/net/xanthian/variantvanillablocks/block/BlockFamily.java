package net.xanthian.variantvanillablocks.block;

import java.util.Collections;
import java.util.function.Supplier;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.xanthian.variantvanillablocks.Initialise;

/** Shared family metadata; each block type retains its own registration class. */
public enum BlockFamily {
    BARRELS("barrel", "barrels", "spruce", Blocks.BARREL, () -> Barrels.MOD_BARRELS),
    BEEHIVES("beehive", "beehives", "oak", Blocks.BEEHIVE, () -> Beehives.MOD_BEEHIVES),
    BOOKSHELVES("bookshelf", "bookshelves", "oak", Blocks.BOOKSHELF, () -> Bookshelves.MOD_BOOKSHELVES),
    CARTOGRAPHY_TABLES("cartography_table", "cartography_tables", "dark_oak", Blocks.CARTOGRAPHY_TABLE, () -> CartographyTables.MOD_CARTOGRAPHY_TABLES),
    CHESTS("chest", "chests", "oak", Blocks.CHEST, () -> Chests.MOD_CHESTS),
    CHISELED_BOOKSHELVES("chiseled_bookshelf", "chiseled_bookshelves", "oak", Blocks.CHISELED_BOOKSHELF, () -> ChiseledBookshelves.MOD_CHISELED_BOOKSHELVES),
    COMPOSTERS("composter", "composters", "spruce", Blocks.COMPOSTER, () -> Composters.MOD_COMPOSTERS),
    CRAFTERS("crafter", "crafters", "oak", Blocks.CRAFTER, () -> Crafters.MOD_CRAFTERS),
    CRAFTING_TABLES("crafting_table", "crafting_tables", "oak", Blocks.CRAFTING_TABLE, () -> CraftingTables.MOD_CRAFTING_TABLES),
    FLETCHING_TABLES("fletching_table", "fletching_tables", "birch", Blocks.FLETCHING_TABLE, () -> FletchingTables.MOD_FLETCHING_TABLES),
    GRINDSTONES("grindstone", "grindstones", "dark_oak", Blocks.GRINDSTONE, () -> Grindstones.MOD_GRINDSTONES),
    LECTERNS("lectern", "lecterns", "oak", Blocks.LECTERN, () -> Lecterns.MOD_LECTERNS),
    LOOMS("loom", "looms", "oak", Blocks.LOOM, () -> Looms.MOD_LOOMS),
    JUKEBOXES("jukebox", "jukeboxes", "oak", Blocks.JUKEBOX, () -> Jukeboxes.MOD_JUKEBOXES),
    NOTE_BLOCKS("note_block", "note_blocks", "oak", Blocks.NOTE_BLOCK, () -> NoteBlocks.MOD_NOTE_BLOCKS),
    PISTONS("piston", "pistons", "oak", Blocks.PISTON, () -> Pistons.MOD_PISTONS),
    SMITHING_TABLES("smithing_table", "smithing_tables", "mangrove", Blocks.SMITHING_TABLE, () -> SmithingTables.MOD_SMITHING_TABLES),
    SMOKERS("smoker", "smokers", "oak", Blocks.SMOKER, () -> Smokers.MOD_SMOKERS),
    STICKY_PISTONS("sticky_piston", "sticky_pistons", "oak", Blocks.STICKY_PISTON, () -> StickyPistons.MOD_STICKY_PISTONS);

    public final String path;
    public final String vanillaWood;
    public final Block vanilla;
    public final TagKey<Block> blockTag;
    public final TagKey<Item> itemTag;
    private final Supplier<Map<Identifier, Block>> variants;
    private Map<Identifier, Block> variantView;

    BlockFamily(String path, String tag, String vanillaWood, Block vanilla, Supplier<Map<Identifier, Block>> variants) {
        this.path = path;
        this.vanillaWood = vanillaWood;
        this.vanilla = vanilla;
        this.variants = variants;
        Identifier id = Identifier.of(Initialise.MOD_ID, tag);
        this.blockTag = TagKey.of(RegistryKeys.BLOCK, id);
        this.itemTag = TagKey.of(RegistryKeys.ITEM, id);
    }

    public Map<Identifier, Block> variants() {
        if (variantView == null) variantView = Collections.unmodifiableMap(variants.get());
        return variantView;
    }

    public Block forWood(String wood) {
        Block variant = variants().get(Identifier.of(Initialise.MOD_ID, wood + "_" + path));
        if (variant != null) return variant;
        if (wood.equals(vanillaWood)) return vanilla;
        throw new IllegalArgumentException("Missing wood variant: " + wood + "_" + path);
    }
}
