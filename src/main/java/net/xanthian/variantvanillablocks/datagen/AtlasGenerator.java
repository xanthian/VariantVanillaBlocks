package net.xanthian.variantvanillablocks.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.DataWriter;
import net.xanthian.variantvanillablocks.Initialise;
import net.xanthian.variantvanillablocks.block.Chests.Wood;

/** Adds the generated chest sheets to the block atlas used by chest item models. */
public final class AtlasGenerator implements DataProvider {
    private final FabricDataOutput output;

    public AtlasGenerator(FabricDataOutput output) { this.output = output; }

    @Override
    public CompletableFuture<?> run(DataWriter writer) {
        JsonArray sources = new JsonArray();
        for (Wood wood : Wood.values()) {
            JsonObject source = new JsonObject();
            source.addProperty("type", "minecraft:single");
            source.addProperty("resource", Initialise.MOD_ID + ":entity/chest/" + wood.getId().getPath());
            source.addProperty("sprite", Initialise.MOD_ID + ":chest/" + wood.getId().getPath());
            sources.add(source);
        }
        JsonObject atlas = new JsonObject();
        atlas.add("sources", sources);
        return DataProvider.writeToPath(writer, atlas, output.getPath().resolve("assets/minecraft/atlases/blocks.json"));
    }

    @Override
    public String getName() { return "Chest item texture atlas"; }
}
