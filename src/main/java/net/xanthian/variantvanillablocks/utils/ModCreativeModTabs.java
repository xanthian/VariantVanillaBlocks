package net.xanthian.variantvanillablocks.utils;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.xanthian.variantvanillablocks.Initialise;
import net.xanthian.variantvanillablocks.block.Beds;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.block.CartographyTables;
import net.xanthian.variantvanillablocks.block.Woods;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class ModCreativeModTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Initialise.MOD_ID);

    public static final RegistryObject<CreativeModeTab> VVB_TAB = CREATIVE_MODE_TABS.register("variantvanillablocks",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(CartographyTables.MANGROVE_CARTOGRAPHY_TABLE.get()))
                    .title(Component.literal("Variant Vanilla Blocks"))
                    .withBackgroundLocation(background("variantvanillablocks")).hideTitle()
                    .displayItems((parameters, output) -> {
                        for (String wood : Woods.ALL) {
                            for (BlockFamily family : BlockFamily.values()) output.accept(family.forWood(wood));
                        }
                    }).build());

    public static final RegistryObject<CreativeModeTab> BEDS_TAB = CREATIVE_MODE_TABS.register("variantvanillabeds",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(Beds.forWood("mangrove", DyeColor.RED)))
                    .title(Component.literal("Variant Vanilla Blocks (Beds)"))
                    .withBackgroundLocation(background("variantvanillabeds")).hideTitle()
                    .withTabsBefore(VVB_TAB.getId())
                    .displayItems((parameters, output) -> {
                        List<DyeColor> colours = Arrays.stream(DyeColor.values())
                                .sorted(Comparator.comparing(DyeColor::getName)).toList();
                        for (String wood : Woods.ALL) {
                            for (DyeColor colour : colours) output.accept(Beds.forWood(wood, colour));
                        }
                    }).build());

    private static ResourceLocation background(String tab) {
        return ResourceLocation.fromNamespaceAndPath(Initialise.MOD_ID, "textures/gui/container/creative_inventory/tab_" + tab + ".png");
    }
}
