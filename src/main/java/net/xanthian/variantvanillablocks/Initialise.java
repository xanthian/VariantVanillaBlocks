package net.xanthian.variantvanillablocks;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLConstructModEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.xanthian.variantvanillablocks.block.*;
import net.xanthian.variantvanillablocks.compat.EveryCompatSupport;
import net.xanthian.variantvanillablocks.entity.EntityInitialise;
import net.xanthian.variantvanillablocks.renderer.VariantChestRenderer;
import net.xanthian.variantvanillablocks.utils.ModCreativeModTabs;
import net.xanthian.variantvanillablocks.utils.WoodRecipeResults;
import org.slf4j.Logger;

@Mod(Initialise.MOD_ID)
public class Initialise {

    public static final String MOD_ID = "variantvanillablocks";
    public static final Logger LOGGER = LogUtils.getLogger();
    private static boolean everyCompat = ModList.get().isLoaded("everycomp");

    public Initialise() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        Barrels.init();
        Beehives.init();
        Bookshelves.init();
        CartographyTables.init();
        Chests.init();
        ChiseledBookshelves.init();
        Composters.init();
        CraftingTables.init();
        FletchingTables.init();
        Grindstones.init();
        Jukeboxes.init();
        Lecterns.init();
        Looms.init();
        NoteBlocks.init();
        Pistons.init();
        StickyPistons.init();
        PistonHeads.init();
        SmithingTables.init();
        Smokers.init();
        Beds.init();

        BlockRegistration.BLOCKS.register(modEventBus);
        BlockRegistration.ITEMS.register(modEventBus);
        EntityInitialise.BLOCK_ENTITIES.register(modEventBus);
        ModCreativeModTabs.CREATIVE_MODE_TABS.register(modEventBus);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(EventPriority.LOWEST, ModCreativeModTabs::hideReplaced);

        if (everyCompat) modEventBus.addListener(this::construct);
    }

    /** Mods are constructed in parallel; this waits until Every Compat has been. */
    private void construct(FMLConstructModEvent event) {
        event.enqueueWork(() -> {
            try {
                EveryCompatSupport.register();
            } catch (Exception | LinkageError e) {
                // LinkageError: this version of Every Compat changed or removed something we use
                everyCompat = false;
                LOGGER.error("Could not add our blocks to Every Compat", e);
            }
        });
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            BlockFamily.initialise();
            PistonHeads.initialise();
            WoodRecipeResults.initialise();
            if (everyCompat) EveryCompatSupport.link();
            copyFireChances();
        });
    }

    /** Gives variants the fire chances of their vanilla block; nether woods stay fireproof. */
    private static void copyFireChances() {
        FireBlock fire = (FireBlock) Blocks.FIRE;
        for (BlockFamily family : BlockFamily.values()) {
            BlockState vanilla = family.vanilla.defaultBlockState();
            int ignite = vanilla.getFireSpreadSpeed(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, Direction.UP);
            int burn = vanilla.getFlammability(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, Direction.UP);
            if (ignite == 0 && burn == 0) continue;
            family.variants().forEach((wood, block) -> {
                if (!Woods.isNether(wood)) fire.setFlammable(block.get(), ignite, burn);
            });
        }
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientEvents {
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            EntityInitialise.CHESTS.values().forEach(type ->
                    event.registerBlockEntityRenderer(type.get(), VariantChestRenderer::new));
        }
    }
}
