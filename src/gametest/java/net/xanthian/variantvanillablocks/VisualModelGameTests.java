package net.xanthian.variantvanillablocks;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;
import java.util.zip.ZipFile;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.*;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.Property;
import net.minecraft.test.*;
import net.minecraft.util.Identifier;
import net.xanthian.variantvanillablocks.block.*;

/** Compares effective model geometry/materials for every real state, rather than JSON filenames. */
public class VisualModelGameTests implements FabricGameTest {
    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void everyStateUsesVanillaGeometryUvsAndTextureRoles(TestContext context) throws Exception {
        try (Models models = new Models()) {
            for (BlockFamily family : BlockFamily.values()) {
                family.variants().forEach((id, block) -> compare(context, models, block, family.vanilla,
                        id.getPath().substring(0, id.getPath().length() - family.path.length() - 1)));
            }
            Beds.MOD_BEDS.forEach((id, block) -> compare(context, models, block, Beds.vanilla(Beds.variant(block).color()), Beds.variant(block).wood()));
            PistonHeads.MOD_PISTON_HEADS.forEach((id, block) -> compare(context, models, block, Blocks.PISTON_HEAD, id.getPath().replaceFirst("_piston_head$", "")));
            System.out.println("Visual model parity: " + models.states + " states; " + models.normalized.size() + " resolved models checked against vanilla.");
        }
        context.complete();
    }

    private static void compare(TestContext context, Models models, Block block, Block vanilla, String wood) {
        for (BlockState state : block.getStateManager().getStates()) {
            Map<String, String> properties = new HashMap<>();
            state.getEntries().forEach((property, value) -> properties.put(property.getName(), propertyName(property, value)));
            var expected = models.parts(vanilla, properties, wood, false);
            var actual = models.parts(block, properties, wood, true);
            if (!expected.equals(actual)) context.assertTrue(false, "Visual model mismatch for " + state + "\nExpected: " + expected + "\nActual: " + actual);
            models.states++;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static String propertyName(Property property, Comparable value) { return property.name(value); }

    private record Model(JsonObject data, Map<String, String> textures) { }

    private static final class Models implements AutoCloseable {
        private final ZipFile vanilla;
        private final Map<String, JsonObject> resources = new HashMap<>();
        private final Map<String, Model> resolved = new HashMap<>();
        private final Map<String, JsonObject> normalized = new HashMap<>();
        private int states;

        Models() throws Exception {
            vanilla = new ZipFile(Path.of(Blocks.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toFile());
        }

        private JsonObject read(String namespace, String path) {
            String resource = "assets/" + namespace + "/" + path + ".json";
            return resources.computeIfAbsent(resource, ignored -> {
                try (InputStream stream = namespace.equals("minecraft") ? vanilla.getInputStream(Objects.requireNonNull(vanilla.getEntry(resource), resource))
                        : VisualModelGameTests.class.getResourceAsStream("/" + resource)) {
                    if (stream == null) throw new IllegalStateException("Missing visual resource: " + resource);
                    return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
                } catch (IOException exception) { throw new UncheckedIOException(exception); }
            });
        }

        private Model model(String name) {
            Identifier id = Identifier.of(name);
            Model cached = resolved.get(id.toString());
            if (cached != null) return cached;
            JsonObject source = read(id.getNamespace(), "models/" + id.getPath());
            Model parent = source.has("parent") && !source.get("parent").getAsString().contains("builtin/")
                    ? model(source.get("parent").getAsString()) : new Model(new JsonObject(), Map.of());
            JsonObject data = parent.data.deepCopy();
            Map<String, String> textures = new HashMap<>(parent.textures);
            source.entrySet().forEach(entry -> {
                if (entry.getKey().equals("textures")) entry.getValue().getAsJsonObject().entrySet().forEach(texture -> textures.put(texture.getKey(), texture.getValue().getAsString()));
                else if (!entry.getKey().equals("parent") && !entry.getKey().equals("credit")) data.add(entry.getKey(), entry.getValue().deepCopy());
            });
            Model result = new Model(data, Map.copyOf(textures));
            resolved.put(id.toString(), result);
            return result;
        }

        private String texture(String value, Map<String, String> textures, String wood, boolean actual) {
            Set<String> visited = new HashSet<>();
            while (value.startsWith("#")) {
                if (!visited.add(value)) throw new IllegalStateException("Texture reference cycle: " + value);
                value = Objects.requireNonNull(textures.get(value.substring(1)), "Missing texture " + value);
            }
            Identifier id = Identifier.of(value);
            if (id.getNamespace().equals(Initialise.MOD_ID)) {
                String prefix = "block/" + wood + "_";
                if (!actual || !id.getPath().startsWith(prefix)) throw new IllegalStateException("Texture references a different wood: " + id);
                return "minecraft:block/" + id.getPath().substring(prefix.length());
            }
            String path = id.getPath();
            if (id.getNamespace().equals("minecraft") && path.matches("block/(oak|spruce|birch|jungle|acacia|dark_oak|mangrove|cherry|bamboo|crimson|warped)_planks")) {
                if (actual && !path.equals("block/" + wood + "_planks")) throw new IllegalStateException("Wrong plank texture: " + id + " for " + wood);
                return "wood:planks";
            }
            if (id.getNamespace().equals("minecraft") && (path.endsWith("_log") || path.endsWith("_stem") || path.equals("block/bamboo_block"))) {
                String expected = "block/" + (wood.equals("bamboo") ? "bamboo_block" : wood + (wood.equals("crimson") || wood.equals("warped") ? "_stem" : "_log"));
                if (actual && !path.equals(expected)) throw new IllegalStateException("Wrong leg bark texture: " + id + " for " + wood);
                return "wood:log";
            }
            return id.toString();
        }

        private JsonObject effective(String name, String wood, boolean actual) {
            String key = name + "/" + wood + "/" + actual;
            JsonObject cached = normalized.get(key);
            if (cached != null) return cached;
            Model model = model(name);
            JsonObject data = model.data.deepCopy();
            if (data.has("elements")) for (JsonElement element : data.getAsJsonArray("elements")) {
                JsonObject box = element.getAsJsonObject();
                box.remove("name");
                box.getAsJsonObject("faces").entrySet().forEach(face -> {
                    JsonObject value = face.getValue().getAsJsonObject();
                    value.addProperty("texture", texture(value.get("texture").getAsString(), model.textures, wood, actual));
                });
            }
            if (model.textures.containsKey("particle")) data.addProperty("particle", texture(model.textures.get("particle"), model.textures, wood, actual));
            normalized.put(key, data);
            return data;
        }

        private Map<JsonObject, Integer> parts(Block block, Map<String, String> properties, String wood, boolean actual) {
            Identifier id = Registries.BLOCK.getId(block);
            JsonObject state = read(id.getNamespace(), "blockstates/" + id.getPath());
            Map<JsonObject, Integer> result = new HashMap<>();
            if (state.has("variants")) state.getAsJsonObject("variants").entrySet().forEach(entry -> {
                boolean matches = Arrays.stream(entry.getKey().split(",")).allMatch(test -> test.isEmpty() || properties.get(test.split("=")[0]).equals(test.split("=")[1]));
                if (matches) addParts(result, entry.getValue(), wood, actual);
            });
            if (state.has("multipart")) for (JsonElement element : state.getAsJsonArray("multipart")) {
                JsonObject part = element.getAsJsonObject();
                if (!part.has("when") || matches(part.getAsJsonObject("when"), properties)) addParts(result, part.get("apply"), wood, actual);
            }
            if (result.isEmpty()) throw new IllegalStateException("No model for " + id + properties);
            return result;
        }

        private void addParts(Map<JsonObject, Integer> result, JsonElement element, String wood, boolean actual) {
            if (element.isJsonArray()) { element.getAsJsonArray().forEach(part -> addParts(result, part, wood, actual)); return; }
            JsonObject source = element.getAsJsonObject();
            JsonObject part = new JsonObject();
            part.add("geometry", effective(source.get("model").getAsString(), wood, actual));
            for (String angle : List.of("x", "y")) part.addProperty(angle, source.has(angle) ? source.get(angle).getAsInt() : 0);
            part.addProperty("uvlock", source.has("uvlock") && source.get("uvlock").getAsBoolean());
            part.addProperty("weight", source.has("weight") ? source.get("weight").getAsInt() : 1);
            result.merge(part, 1, Integer::sum);
        }

        private boolean matches(JsonObject when, Map<String, String> properties) {
            for (var condition : when.entrySet()) {
                if (condition.getKey().equals("AND")) {
                    for (JsonElement part : condition.getValue().getAsJsonArray()) if (!matches(part.getAsJsonObject(), properties)) return false;
                } else if (condition.getKey().equals("OR")) {
                    boolean any = false;
                    for (JsonElement part : condition.getValue().getAsJsonArray()) any |= matches(part.getAsJsonObject(), properties);
                    if (!any) return false;
                } else if (!Arrays.asList(condition.getValue().getAsString().split("\\|")).contains(properties.get(condition.getKey()))) return false;
            }
            return true;
        }

        @Override
        public void close() throws IOException { vanilla.close(); }
    }
}
