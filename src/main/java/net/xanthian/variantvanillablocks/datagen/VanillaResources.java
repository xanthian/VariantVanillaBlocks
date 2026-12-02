package net.xanthian.variantvanillablocks.datagen;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.zip.ZipFile;
import net.minecraft.block.Blocks;

/** Reads pristine Minecraft templates without picking up this mod or resource-pack overrides. */
final class VanillaResources {
    private static final Map<String, JsonElement> CACHE = new ConcurrentHashMap<>();

    private VanillaResources() { }

    static JsonElement read(String path) {
        return CACHE.computeIfAbsent("assets/minecraft/" + path, VanillaResources::load).deepCopy();
    }

    static JsonElement readData(String path) {
        return CACHE.computeIfAbsent("data/minecraft/" + path, VanillaResources::load).deepCopy();
    }

    private static JsonElement load(String path) {
        try (ZipFile archive = new ZipFile(Path.of(Blocks.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toFile())) {
            var entry = archive.getEntry(path);
            if (entry == null) throw new IllegalStateException("Missing vanilla datagen template: " + path);
            try (var reader = new InputStreamReader(archive.getInputStream(entry), StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader);
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Cannot read vanilla datagen template: " + path, exception);
        }
    }
}
