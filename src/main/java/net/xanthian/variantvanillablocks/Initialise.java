package net.xanthian.variantvanillablocks;

import net.fabricmc.api.ModInitializer;
import net.minecraft.block.entity.BlockEntityType;
import net.xanthian.variantvanillablocks.block.*;
import net.xanthian.variantvanillablocks.command.ShowcaseCommand;
import net.xanthian.variantvanillablocks.entity.EntityInitialise;
import net.xanthian.variantvanillablocks.utils.ModCreativeTab;
import net.xanthian.variantvanillablocks.utils.ModPOITypes;
import net.xanthian.variantvanillablocks.utils.ModRegistries;
import net.xanthian.variantvanillablocks.utils.BlockEntitySupport;
import net.xanthian.variantvanillablocks.utils.WoodRecipeResults;
import net.xanthian.variantvanillablocks.utils.WorkstationBlocks;

public class Initialise implements ModInitializer {

    public static final String MOD_ID = "variantvanillablocks";

    @Override
    public void onInitialize() {

        Barrels.registerVanillaBarrels();
        Beehives.registerVanillaHives();
        Bookshelves.registerVanillaBookShelves();
        CartographyTables.registerVanillaTables();
        Chests.registerVanillaChests();
        EntityInitialise.registerBlockEntities();
        ChiseledBookshelves.registerVanillaChiseledBookshelves();
        Composters.registerVanillaComposters();
        CraftingTables.registerVanillaTables();
        FletchingTables.registerVanillaTables();
        Grindstones.registerVanillaGrindstones();
        Lecterns.registerVanillaLecterns();
        SmithingTables.registerVanillaSmithingTables();
        Smokers.registerVanillaSmokers();

        Looms.registerVanillaLooms();
        Crafters.registerVanillaCrafters();
        Pistons.registerVanillaPistons();
        StickyPistons.registerVanillaStickyPistons();
        PistonHeads.registerVanillaPistonHeads();
        Beds.registerVanillaBeds();
        NoteBlocks.registerVanillaNoteBlocks();
        Jukeboxes.registerVanillaJukeboxes();
        ModCreativeTab.registerItemGroup();
        ModRegistries.registerFuelandFlammable();
        ModPOITypes.init();
        ShowcaseCommand.register();

        BlockEntitySupport.addBlocks(BlockEntityType.BARREL, Barrels.MOD_BARRELS.values());
        BlockEntitySupport.addBlocks(BlockEntityType.BEEHIVE, Beehives.MOD_BEEHIVES.values());
        BlockEntitySupport.addBlocks(BlockEntityType.LECTERN, Lecterns.MOD_LECTERNS.values());
        BlockEntitySupport.addBlocks(BlockEntityType.SMOKER, Smokers.MOD_SMOKERS.values());
        BlockEntitySupport.addBlocks(BlockEntityType.CHISELED_BOOKSHELF, ChiseledBookshelves.MOD_CHISELED_BOOKSHELVES.values());
        BlockEntitySupport.addBlocks(BlockEntityType.BED, Beds.MOD_BEDS.values());
        BlockEntitySupport.addBlocks(BlockEntityType.CRAFTER, Crafters.MOD_CRAFTERS.values());
        BlockEntitySupport.addBlocks(BlockEntityType.JUKEBOX, Jukeboxes.MOD_JUKEBOXES.values());
        // Hooks queried by another initializer before this point safely retain vanilla results.
        WoodRecipeResults.initialize();
        WorkstationBlocks.initialize();
    }
}
