package net.xanthian.variantvanillablocks;

import net.fabricmc.api.ModInitializer;
import net.minecraft.block.entity.BlockEntityType;
import net.xanthian.variantvanillablocks.block.*;
import net.xanthian.variantvanillablocks.command.ShowcaseCommand;
import net.xanthian.variantvanillablocks.entity.EntityInitialise;
import net.xanthian.variantvanillablocks.utils.ModCreativeTab;
import net.xanthian.variantvanillablocks.utils.ModPOITypes;
import net.xanthian.variantvanillablocks.utils.ModRegistries;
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

        BlockFamily.BARRELS.variants().values().forEach(BlockEntityType.BARREL::addSupportedBlock);
        BlockFamily.BEEHIVES.variants().values().forEach(BlockEntityType.BEEHIVE::addSupportedBlock);
        BlockFamily.LECTERNS.variants().values().forEach(BlockEntityType.LECTERN::addSupportedBlock);
        BlockFamily.SMOKERS.variants().values().forEach(BlockEntityType.SMOKER::addSupportedBlock);
        BlockFamily.CHISELED_BOOKSHELVES.variants().values().forEach(BlockEntityType.CHISELED_BOOKSHELF::addSupportedBlock);
        // Hooks queried by another initializer before this point safely retain vanilla results.
        WoodRecipeResults.initialize();
        WorkstationBlocks.initialize();
    }
}
