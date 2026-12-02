package net.xanthian.variantvanillablocks.datagen;

import com.google.gson.JsonObject;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.DataWriter;
import net.xanthian.variantvanillablocks.block.BlockFamily;

public final class VanillaNameGenerator implements DataProvider {
    private final FabricDataOutput output;
    public VanillaNameGenerator(FabricDataOutput output) { this.output = output; }

    @Override
    public CompletableFuture<?> run(DataWriter writer) {
        return CompletableFuture.allOf(write(writer, "en_us"), write(writer, "en_gb"));
    }

    private CompletableFuture<?> write(DataWriter writer, String language) {
        JsonObject names = new JsonObject();
        for (BlockFamily family : BlockFamily.values()) {
            if (family == BlockFamily.CHESTS || family == BlockFamily.NOTE_BLOCKS || family == BlockFamily.JUKEBOXES) continue; // Separate original vanilla styles.
            String name = LangFileGenerator.title(family.vanillaWood + "_" + family.path);
            if (language.equals("en_gb")) name = name.replace("Chiseled", "Chiselled");
            names.addProperty(family.vanilla.getTranslationKey(), name);
        }
        return DataProvider.writeToPath(writer, names, output.getPath().resolve("assets/minecraft/lang/" + language + ".json"));
    }

    @Override
    public String getName() { return "Vanilla wood display names"; }
}
