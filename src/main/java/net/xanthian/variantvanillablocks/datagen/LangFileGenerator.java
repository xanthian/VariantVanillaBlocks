package net.xanthian.variantvanillablocks.datagen;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import net.xanthian.variantvanillablocks.block.*;
import net.xanthian.variantvanillablocks.block.Chests.Wood;

public class LangFileGenerator extends FabricLanguageProvider {
    public LangFileGenerator(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registries) {
        super(output, registries);
    }

    @Override
    public void generateTranslations(RegistryWrapper.WrapperLookup registries, TranslationBuilder translations) {
        tag(translations, Beds.ITEM_TAG, "Beds");
        tag(translations, ExtraVariants.BAMBOO_LOGS, "Bamboo Blocks");
        for (String wood : ExtraVariants.WOODS) tag(translations, Beds.woodTag(wood), title(wood) + " Beds");
        Beds.MOD_BEDS.forEach((id, block) -> translations.add(block, title(id.getPath())));
        for (BlockFamily family : BlockFamily.values()) {
            tag(translations, family.itemTag, title(family.itemTag.id().getPath()));
            family.variants().forEach((id, block) -> translations.add(block, title(id.getPath())));
        }
        PistonHeads.MOD_PISTON_HEADS.forEach((id, block) -> translations.add(block, title(id.getPath())));
        for (Wood wood : Wood.values()) {
            translations.add("container.variantvanillablocks." + wood.getId().getPath(), title(wood.getId().getPath()));
            translations.add("container.variantvanillablocks.large_" + wood.getId().getPath(), "Large " + title(wood.getId().getPath()));
        }
    }

    private static void tag(TranslationBuilder translations, TagKey<Item> tag, String name) {
        Identifier id = tag.id();
        translations.add("tag.item." + id.getNamespace() + "." + id.getPath().replace('/', '.'), name);
    }

    static String title(String path) {
        return Arrays.stream(path.split("_")).map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
                .collect(Collectors.joining(" "));
    }
}
