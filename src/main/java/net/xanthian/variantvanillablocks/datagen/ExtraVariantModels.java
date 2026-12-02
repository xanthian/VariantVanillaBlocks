package net.xanthian.variantvanillablocks.datagen;

import com.google.gson.*;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.data.client.*;
import net.minecraft.util.Identifier;
import net.xanthian.variantvanillablocks.Initialise;

/** Reuses vanilla geometry and state rotations, including every crafter and bookshelf state. */
final class ExtraVariantModels {
    private final BlockStateModelGenerator generator;
    private final Set<Identifier> models = new HashSet<>();

    ExtraVariantModels(BlockStateModelGenerator generator) {
        this.generator = generator;
    }

    void generate(Block block, String wood, String kind) {
        JsonElement state = transform(VanillaResources.read("blockstates/" + kind + ".json"), wood, "");
        generator.blockStateCollector.accept(new BlockStateSupplier() {
            public Block getBlock() { return block; }
            public JsonElement get() { return state; }
        });
        if (kind.equals("piston_head")) {
            generator.excludeFromSimpleItemModelGeneration(block);
            return;
        }
        JsonElement item = transform(VanillaResources.read("models/item/" + kind + ".json"), wood, "");
        generator.modelCollector.accept(ModelIds.getItemModelId(block.asItem()), () -> item);
        generator.excludeFromSimpleItemModelGeneration(block);
    }

    private JsonElement transform(JsonElement element, String wood, String key) {
        if (element.isJsonObject()) {
            JsonObject result = new JsonObject();
            element.getAsJsonObject().entrySet().forEach(entry -> result.add(entry.getKey(), transform(entry.getValue(), wood, entry.getKey())));
            return result;
        }
        if (element.isJsonArray()) {
            JsonArray result = new JsonArray();
            element.getAsJsonArray().forEach(value -> result.add(transform(value, wood, key)));
            return result;
        }
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) return element.deepCopy();
        String value = element.getAsString();
        String path = value.startsWith("minecraft:") ? value.substring(10) : value;
        if (!path.matches("block/(loom|crafter|piston|sticky_piston|chiseled_bookshelf)(_.+)?")) return element.deepCopy();
        Identifier target = Identifier.of(Initialise.MOD_ID, "block/" + wood + "_" + path.substring(6));
        if (key.equals("model") || key.equals("parent")) {
            if (models.add(target)) {
                JsonElement model = transform(VanillaResources.read("models/" + path + ".json"), wood, "");
                generator.modelCollector.accept(target, () -> model);
            }
        }
        return new JsonPrimitive(target.toString());
    }

}
