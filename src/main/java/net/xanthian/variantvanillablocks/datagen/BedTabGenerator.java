package net.xanthian.variantvanillablocks.datagen;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.block.Blocks;
import net.minecraft.data.DataProvider;
import net.minecraft.data.DataWriter;

/** Derives a beds header from the original branding, leaving the original artwork intact. */
public final class BedTabGenerator implements DataProvider {
    private final FabricDataOutput output;
    public BedTabGenerator(FabricDataOutput output) { this.output = output; }

    @Override
    public CompletableFuture<?> run(DataWriter writer) {
        try (var background = BedTabGenerator.class.getResourceAsStream("/assets/minecraft/textures/gui/container/creative_inventory/tab_variantvanillablocks.png");
                var archive = new ZipFile(Path.of(Blocks.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toFile())) {
            BufferedImage original = ImageIO.read(background);
            BufferedImage result = new BufferedImage(original.getWidth(), original.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < result.getHeight(); y++) for (int x = 0; x < result.getWidth(); x++) result.setRGB(x, y, original.getRGB(x, y));
            int header = original.getRGB(113, 4);
            for (int y = 4; y < 15; y++) for (int x = 114; x < 174; x++) result.setRGB(x, y, header);
            try (var fontStream = archive.getInputStream(archive.getEntry("assets/minecraft/textures/font/ascii.png"))) {
                BufferedImage font = ImageIO.read(fontStream);
                int cursor = 115;
                int cell = font.getWidth() / 16;
                for (char letter : "(Beds)".toCharArray()) {
                    int width = 0;
                    for (int y = 0; y < 8; y++) for (int x = 0; x < 8; x++) {
                        int pixel = font.getRGB(letter % 16 * cell + x * cell / 8, letter / 16 * cell + y * cell / 8);
                        if ((pixel >>> 24) != 0) { result.setRGB(cursor + x, 6 + y, 0xFF404040); width = Math.max(width, x + 1); }
                    }
                    cursor += width + 1;
                }
            }
            // A compact bed sprite: pillow, red blanket, wooden frame and feet.
            String[] bed = {"..kkkkkkkkkk..", ".kwwrrrrrrrrk.", "kwwrrrrrrrrrk.", "ktttttttttttk.", "ktkkkkkkkkktk.", "ktk.......ktk.", ".kk........kk."};
            for (int y = 0; y < bed.length; y++) for (int x = 0; x < bed[y].length(); x++) {
                int color = switch (bed[y].charAt(x)) { case 'k' -> 0xFF49331E; case 'w' -> 0xFFF4F1E7; case 'r' -> 0xFFB52D32; case 't' -> 0xFFB8945F; default -> 0; };
                if (color != 0) result.setRGB(157 + x, 6 + y, color);
            }
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            ImageIO.write(result, "PNG", bytes);
            ResourceWriter.write(writer, output.getPath().resolve("assets/variantvanillablocks/textures/gui/container/creative_inventory/tab_variantvanillabeds.png"), bytes.toByteArray());
            return CompletableFuture.completedFuture(null);
        } catch (Exception exception) { return CompletableFuture.failedFuture(exception); }
    }

    @Override
    public String getName() { return "Branded beds creative tab"; }
}
