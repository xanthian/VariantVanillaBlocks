package net.xanthian.variantvanillablocks.datagen;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.DataWriter;
import net.xanthian.variantvanillablocks.block.BlockFamily;

/** Extends music advancements' block predicates, preserving their other vanilla requirements. */
public final class MusicAdvancementGenerator implements DataProvider {
    private final FabricDataOutput output;

    public MusicAdvancementGenerator(FabricDataOutput output) { this.output = output; }

    @Override
    public CompletableFuture<?> run(DataWriter writer) {
        return CompletableFuture.allOf(
                write(writer, "husbandry/allay_deliver_cake_to_note_block", BlockFamily.NOTE_BLOCKS),
                write(writer, "adventure/play_jukebox_in_meadows", BlockFamily.JUKEBOXES));
    }

    private CompletableFuture<?> write(DataWriter writer, String name, BlockFamily family) {
        String path = "advancement/" + name + ".json";
        var advancement = VanillaResources.readData(path).getAsJsonObject();
        advancement.getAsJsonObject("criteria").getAsJsonObject(name.substring(name.lastIndexOf('/') + 1))
                .getAsJsonObject("conditions").getAsJsonArray("location").get(0).getAsJsonObject()
                .getAsJsonObject("predicate").getAsJsonObject("block")
                .addProperty("blocks", "#" + family.blockTag.id());
        return DataProvider.writeToPath(writer, advancement, output.getPath().resolve("data/minecraft/" + path));
    }

    @Override
    public String getName() { return "Variant music block advancements"; }
}
