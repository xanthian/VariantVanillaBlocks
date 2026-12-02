package net.xanthian.variantvanillablocks.utils;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.xanthian.variantvanillablocks.block.*;
import net.xanthian.variantvanillablocks.Initialise;

public class ModCreativeTab {

    public static final ItemGroup ITEM_GROUP = Registry.register(Registries.ITEM_GROUP,
            Identifier.of(Initialise.MOD_ID, "variantvanillablocks"),

            FabricItemGroup.builder()
                    .displayName(Text.literal("Variant Vanilla Blocks"))
                    .icon(() -> new ItemStack(CartographyTables.MANGROVE_CARTOGRAPHY_TABLE))
                    .entries((context, entries) -> {
                        var families = List.of(BlockFamily.BARRELS, BlockFamily.BEEHIVES,
                                BlockFamily.BOOKSHELVES, BlockFamily.CARTOGRAPHY_TABLES, BlockFamily.CHESTS,
                                BlockFamily.CHISELED_BOOKSHELVES, BlockFamily.COMPOSTERS, BlockFamily.CRAFTERS,
                                BlockFamily.CRAFTING_TABLES, BlockFamily.FLETCHING_TABLES, BlockFamily.GRINDSTONES,
                                BlockFamily.PISTONS, BlockFamily.STICKY_PISTONS, BlockFamily.LECTERNS,
                                BlockFamily.JUKEBOXES, BlockFamily.LOOMS, BlockFamily.NOTE_BLOCKS, BlockFamily.SMITHING_TABLES, BlockFamily.SMOKERS);
                        Arrays.stream(ExtraVariants.WOODS).sorted().forEach(wood ->
                                families.forEach(family -> entries.add(family.forWood(wood))));
                    })
                    .texture(Identifier.of(Initialise.MOD_ID, "textures/gui/container/creative_inventory/tab_variantvanillablocks.png")).noRenderedName().build());

    public static final ItemGroup BED_ITEM_GROUP = Registry.register(Registries.ITEM_GROUP,
            Identifier.of(Initialise.MOD_ID, "variantvanillabeds"),
            FabricItemGroup.builder()
                    .displayName(Text.literal("Variant Vanilla Blocks (Beds)"))
                    .icon(() -> new ItemStack(Beds.forWood("mangrove", DyeColor.RED)))
                    .entries((context, entries) -> {
                        var colors = Arrays.stream(DyeColor.values())
                                .sorted(Comparator.comparing(DyeColor::getName)).toList();
                        Arrays.stream(ExtraVariants.WOODS).sorted().forEach(wood ->
                                colors.forEach(color -> entries.add(Beds.forWood(wood, color))));
                    })
                    .texture(Identifier.of(Initialise.MOD_ID, "textures/gui/container/creative_inventory/tab_variantvanillabeds.png"))
                    .noRenderedName().build());

    public static void registerItemGroup() {
    }
}
