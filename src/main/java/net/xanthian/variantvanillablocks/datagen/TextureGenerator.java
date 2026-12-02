package net.xanthian.variantvanillablocks.datagen;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.block.Blocks;
import net.minecraft.data.DataProvider;
import net.minecraft.data.DataWriter;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.xanthian.variantvanillablocks.block.Beds;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.block.ExtraVariants;
import net.xanthian.variantvanillablocks.Initialise;

/** Rebuilds furniture skins from pristine vanilla pixels, never from a previous recolor. */
public final class TextureGenerator implements DataProvider {
    private static final String VANILLA = "assets/minecraft/textures/";
    private static final String OUTPUT = "assets/" + Initialise.MOD_ID + "/textures/";
    private static final Set<Integer> OAK = colors("967441 7E6237 AF8F55 67502C C29D62 9F844D B8945F");
    private static final Set<Integer> BEEHIVE = colors("967441 7E6237 AF8F55 67502C C29D62 9F844D B8945F 8A6938 987E47");
    private static final Set<Integer> FLETCHING = colors("C8B77A E4CD8E A59467 D7C185 B8A875 9E8B61 AE9F76");
    private static final Set<Integer> SMOKER = colors("967441 7E6237 AF8F55 67502C C29D62 9F844D B8945F 513D24 3A2F1E 543F1E");
    private static final Set<Integer> LOOM = colors("806337 C6A067 BC935A CAA671 A48048 695433 524127 322718 B38C51");
    // Include the dark frame/end-grain shades; only 19140C and 2D200C are the hollow interior.
    // Metal and redstone retain their vanilla pixels too.
    private static final Set<Integer> CRAFTER = colors("3B2B12 503D1E 967441 7E6237 AF8F55 67502C C29D62 9F844D B8945F D6AC6D");
    private static final Set<Integer> BARREL_BANDS = colors("28221C 453F3B 302C29");
    // All five mangrove body shades; metal and tool handles use separate palettes.
    private static final Set<Integer> SMITHING = colors("2F1411 421C17 4A1F1A 52221D 5F2721");
    private static final Set<Integer> BED_FRAME = colors("67502C AF8F55 7C623E 9F844D 9B7742 7E6237 B8945F 967441 BC9862 C29D62 695433 B38C51");
    private final FabricDataOutput output;
    private final Map<String, BufferedImage> images = new HashMap<>();
    private final Map<String, Set<Integer>> palettes = new HashMap<>();
    private ZipFile vanilla;

    public TextureGenerator(FabricDataOutput output) {
        this.output = output;
    }

    private record Template(String source, String target, String mask) { }

    @Override
    public CompletableFuture<?> run(DataWriter writer) {
        // Classpath resource lookup would read this mod's old minecraft overrides first.
        // Open Minecraft's own jar explicitly so generation always starts with vanilla artwork.
        try (ZipFile archive = new ZipFile(Path.of(Blocks.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toFile())) {
            vanilla = archive;
            for (BlockFamily family : BlockFamily.values()) {
                if (family == BlockFamily.STICKY_PISTONS) continue; // Shares regular piston textures.
                List<Template> templates = templates(family);
                Set<Integer> timber = new HashSet<>();
                Map<Template, List<Integer>> texturePalettes = new HashMap<>();
                for (Template template : templates) {
                    BufferedImage source = image(template.source);
                    Set<Integer> textureTimber = new HashSet<>();
                    for (int y = 0; y < source.getHeight(); y++) {
                        for (int x = 0; x < source.getWidth(); x++) {
                            if (wood(template, source, x, y)) textureTimber.add(source.getRGB(x, y) & 0xFFFFFF);
                        }
                    }
                    texturePalettes.put(template, sorted(textureTimber));
                    timber.addAll(textureTimber);
                }
                List<Integer> sourcePalette = sorted(timber);
                for (String wood : ExtraVariants.WOODS) {
                    if (!family.variants().containsKey(Identifier.of(Initialise.MOD_ID, wood + "_" + family.path))) continue;
                    BufferedImage planks = image("block/" + wood + "_planks.png");
                    Set<Integer> targetColors = new HashSet<>();
                    for (int y = 0; y < planks.getHeight(); y++) for (int x = 0; x < planks.getWidth(); x++) targetColors.add(planks.getRGB(x, y) & 0xFFFFFF);
                    List<Integer> targetPalette = sorted(targetColors);
                    Map<Integer, Integer> remap = remap(sourcePalette, targetPalette);
                    for (Template template : templates) {
                        BufferedImage source = image(template.source);
                        boolean plankGrain = template.mask.equals("crafting")
                                || family == BlockFamily.PISTONS && wood.equals("bamboo");
                        // Keep lid and grain shadows distinct instead of compressing them into
                        // a palette shared with other barrel faces. Carvings need the same treatment.
                        boolean fullRange = family == BlockFamily.BARRELS || family == BlockFamily.JUKEBOXES
                                || family == BlockFamily.CHISELED_BOOKSHELVES && template.mask.equals("all");
                        Map<Integer, Integer> pixelPalette = fullRange
                                ? remap(texturePalettes.get(template), targetPalette) : remap;
                        // Keep the same brown grille on every wood. Dark frames use their
                        // three brightest plank shades rather than recoloring the grille.
                        boolean darkNote = template.mask.equals("note_block")
                                && luminance(targetPalette.getFirst()) <= luminance(0x5A3420);
                        boolean darkOakNote = template.mask.equals("note_block") && wood.equals("dark_oak");
                        if (darkNote) pixelPalette = remap(texturePalettes.get(template),
                                targetPalette.subList(Math.max(0, targetPalette.size() - 3), targetPalette.size()));
                        BufferedImage result = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
                        for (int y = 0; y < source.getHeight(); y++) {
                            for (int x = 0; x < source.getWidth(); x++) {
                                int original = source.getRGB(x, y);
                                int color = original;
                                int rgb = original & 0xFFFFFF;
                                if (darkOakNote && (rgb == 0x412818 || rgb == 0x5A3420)) {
                                    // Dark oak needs deeper brown crosses than the shared grille.
                                    color = (original & 0xFF000000) | targetPalette.get(rgb == 0x412818 ? 0 : 2);
                                } else if (wood(template, source, x, y)) {
                                    // Crafting tables use a literal plank background; bamboo pistons
                                    // also need the segmented bamboo grain. Preserve all overlays.
                                    color = plankGrain ? planks.getRGB(x, y % 16)
                                            : (original & 0xFF000000) | pixelPalette.get(original & 0xFFFFFF);
                                }
                                result.setRGB(x, y, color);
                            }
                        }
                        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                        ImageIO.write(result, "PNG", bytes);
                        String target = OUTPUT + template.target.replace("{wood}", wood);
                        write(writer, target, bytes.toByteArray());
                        var metadata = vanilla.getEntry(VANILLA + template.source + ".mcmeta");
                        if (metadata != null) {
                            try (InputStream stream = vanilla.getInputStream(metadata)) {
                                write(writer, target + ".mcmeta", stream.readAllBytes());
                            }
                        }
                    }
                }
            }
            generateBeds(writer);
            return CompletableFuture.completedFuture(null);
        } catch (Exception exception) {
            return CompletableFuture.failedFuture(exception);
        } finally {
            images.clear();
            palettes.clear();
            vanilla = null;
        }
    }

    private void write(DataWriter writer, String relative, byte[] bytes) throws IOException {
        ResourceWriter.write(writer, output.getPath().resolve(relative), bytes);
    }

    private void generateBeds(DataWriter writer) throws IOException {
        List<BufferedImage> sheets = new ArrayList<>();
        for (DyeColor color : DyeColor.values()) sheets.add(image("entity/bed/" + color.getName() + ".png"));
        BufferedImage reference = sheets.get(DyeColor.WHITE.getId());
        BitSet frame = new BitSet(reference.getWidth() * reference.getHeight());
        Set<Integer> timber = new HashSet<>();
        for (int y = 0; y < reference.getHeight(); y++) {
            for (int x = 0; x < reference.getWidth(); x++) {
                int pixel = reference.getRGB(x, y);
                if ((pixel >>> 24) == 0 || !BED_FRAME.contains(pixel & 0xFFFFFF)) continue;
                boolean invariant = true;
                for (BufferedImage sheet : sheets) {
                    if (sheet.getRGB(x, y) != pixel) { invariant = false; break; }
                }
                // Color identity across every blanket prevents brown/yellow wool from
                // being mistaken for wood, even where their palette colors overlap.
                if (invariant) {
                    frame.set(y * reference.getWidth() + x);
                    timber.add(pixel & 0xFFFFFF);
                }
            }
        }
        if (frame.isEmpty()) throw new IOException("Vanilla bed frame mask is empty");
        for (String wood : ExtraVariants.WOODS) {
            if (wood.equals("oak")) continue;
            Map<Integer, Integer> remap = remap(sorted(timber), sorted(palette("block/" + wood + "_planks.png")));
            for (DyeColor color : DyeColor.values()) {
                if (Beds.variant(Beds.forWood(wood, color)) == null) throw new IOException("Missing registered bed: " + wood + " " + color);
                BufferedImage source = sheets.get(color.getId());
                BufferedImage result = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
                for (int y = 0; y < source.getHeight(); y++) {
                    for (int x = 0; x < source.getWidth(); x++) {
                        int pixel = source.getRGB(x, y);
                        result.setRGB(x, y, frame.get(y * source.getWidth() + x)
                                ? (pixel & 0xFF000000) | remap.get(pixel & 0xFFFFFF) : pixel);
                    }
                }
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                ImageIO.write(result, "PNG", bytes);
                write(writer, OUTPUT + "entity/bed/" + wood + "_" + color.getName() + ".png", bytes.toByteArray());
            }
        }
    }

    private BufferedImage image(String relative) throws IOException {
        BufferedImage cached = images.get(relative);
        if (cached != null) return cached;
        var entry = vanilla.getEntry(VANILLA + relative);
        if (entry == null) throw new IOException("Missing vanilla texture: " + relative);
        try (InputStream stream = vanilla.getInputStream(entry)) {
            BufferedImage image = ImageIO.read(stream);
            if (image == null) throw new IOException("Invalid PNG: " + relative);
            images.put(relative, image);
            return image;
        }
    }

    private boolean wood(Template template, BufferedImage source, int x, int y) throws IOException {
        int argb = source.getRGB(x, y);
        if ((argb >>> 24) == 0) return false;
        int color = argb & 0xFFFFFF;
        int row = y % 16;
        return switch (template.mask) {
            case "all" -> true;
            // Both recessed shades form the cross-shaped grille. Recoloring 5A3420 as
            // bright timber separates its pixels from the recess and hides the crosses.
            case "note_block" -> color != 0x292820 && color != 0x412818 && color != 0x5A3420;
            case "jukebox_top" -> color != 0x181514 && color != 0x292820 && color != 0x352F2B;
            case "oak" -> OAK.contains(color);
            case "crafting" -> image("block/oak_planks.png").getRGB(x, row) == argb;
            case "chiseled" -> x == 0 || x == 15 || row == 0 || row == 7 || row == 8 || row == 15;
            case "books" -> x == 0 || x == 15 || row == 0 || row == 7 || row == 8 || row == 15;
            case "chest" -> !(x < 8 && y < 8) && color != 0; // Latch and black occluded areas stay vanilla.
            case "barrel_side" -> !BARREL_BANDS.contains(color);
            case "barrel_top" -> !neutral(color);
            case "barrel_open" -> image("block/barrel_top.png").getRGB(x, y) == argb && !neutral(color);
            case "beehive" -> BEEHIVE.contains(color);
            case "honey" -> BEEHIVE.contains(color) && image("block/beehive_front.png").getRGB(x, row) == argb;
            case "cartography" -> palette("block/cartography_table_side3.png").contains(color);
            // The speckled strips between slats are compost, not timber.
            // The dark wood edges immediately above them still follow the wood palette.
            case "composter_side" -> row != 4 && row != 8 && row != 12;
            case "composter_top" -> x < 2 || x > 13 || row < 2 || row > 13;
            case "fletching" -> FLETCHING.contains(color);
            case "lectern_base" -> !(x >= 5 && x <= 10 && row >= 12); // Red carpet.
            case "lectern_front" -> !(x >= 1 && x <= 6 && row >= 7 && row <= 11); // Books and the dark recess above/behind them.
            case "smithing" -> SMITHING.contains(color);
            case "smoker" -> SMOKER.contains(color);
            case "smoker_fire" -> SMOKER.contains(color) && image("block/smoker_front.png").getRGB(x, row) == argb;
            case "loom" -> LOOM.contains(color);
            case "crafter" -> CRAFTER.contains(color);
            default -> throw new IllegalArgumentException("Unknown timber mask: " + template.mask);
        };
    }

    private Set<Integer> palette(String relative) throws IOException {
        Set<Integer> cached = palettes.get(relative);
        if (cached != null) return cached;
        BufferedImage reference = image(relative);
        Set<Integer> colors = new HashSet<>();
        for (int y = 0; y < reference.getHeight(); y++) for (int x = 0; x < reference.getWidth(); x++) colors.add(reference.getRGB(x, y) & 0xFFFFFF);
        palettes.put(relative, Set.copyOf(colors));
        return palettes.get(relative);
    }

    private static boolean neutral(int rgb) {
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
        return Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) <= 5;
    }

    private static Set<Integer> colors(String hex) {
        Set<Integer> values = new HashSet<>();
        for (String color : hex.split(" ")) values.add(Integer.parseInt(color, 16));
        return Set.copyOf(values);
    }

    private static List<Integer> sorted(Set<Integer> colors) {
        return colors.stream().sorted(Comparator.comparingDouble(TextureGenerator::luminance).thenComparingInt(Integer::intValue)).toList();
    }

    private static Map<Integer, Integer> remap(List<Integer> source, List<Integer> target) {
        Map<Integer, Integer> colors = new HashMap<>();
        for (int i = 0; i < source.size(); i++) {
            int index = source.size() == 1 ? target.size() / 2
                    : (int) Math.round((double) i * (target.size() - 1) / (source.size() - 1));
            colors.put(source.get(i), target.get(index));
        }
        return colors;
    }

    private static double luminance(int color) {
        return 0.2126 * (color >> 16 & 255) + 0.7152 * (color >> 8 & 255) + 0.0722 * (color & 255);
    }

    private static void blocks(List<Template> templates, String mask, String... names) {
        for (String name : names) templates.add(new Template("block/" + name + ".png", "block/{wood}_" + name + ".png", mask));
    }

    private static List<Template> templates(BlockFamily family) {
        List<Template> templates = new ArrayList<>();
        switch (family) {
            case BARRELS -> {
                blocks(templates, "all", "barrel_bottom");
                blocks(templates, "barrel_side", "barrel_side");
                blocks(templates, "barrel_top", "barrel_top");
                blocks(templates, "barrel_open", "barrel_top_open");
            }
            case BEEHIVES -> {
                blocks(templates, "beehive", "beehive_end", "beehive_front", "beehive_side");
                blocks(templates, "honey", "beehive_front_honey");
            }
            case BOOKSHELVES -> blocks(templates, "books", "bookshelf");
            case NOTE_BLOCKS -> blocks(templates, "note_block", "note_block");
            case JUKEBOXES -> {
                blocks(templates, "note_block", "jukebox_side");
                blocks(templates, "jukebox_top", "jukebox_top");
            }
            case CARTOGRAPHY_TABLES -> blocks(templates, "cartography", "cartography_table_side1", "cartography_table_side2", "cartography_table_side3", "cartography_table_top");
            case CHESTS -> {
                for (String half : List.of("", "_left", "_right")) templates.add(new Template("entity/chest/normal" + half + ".png", "entity/chest/{wood}_chest" + half + ".png", "chest"));
            }
            case CHISELED_BOOKSHELVES -> {
                blocks(templates, "chiseled", "chiseled_bookshelf_empty", "chiseled_bookshelf_occupied");
                blocks(templates, "all", "chiseled_bookshelf_side", "chiseled_bookshelf_top");
            }
            case COMPOSTERS -> {
                blocks(templates, "all", "composter_bottom");
                blocks(templates, "composter_side", "composter_side");
                blocks(templates, "composter_top", "composter_top");
            }
            case CRAFTING_TABLES -> blocks(templates, "crafting", "crafting_table_front", "crafting_table_side", "crafting_table_top");
            case FLETCHING_TABLES -> blocks(templates, "fletching", "fletching_table_front", "fletching_table_side", "fletching_table_top");
            case GRINDSTONES -> blocks(templates, "all", "grindstone_pivot"); // Legs use the actual vanilla log/stem textures.
            case LECTERNS -> {
                blocks(templates, "lectern_base", "lectern_base");
                blocks(templates, "all", "lectern_sides", "lectern_top");
                blocks(templates, "lectern_front", "lectern_front");
            }
            case SMITHING_TABLES -> blocks(templates, "smithing", "smithing_table_bottom", "smithing_table_front", "smithing_table_side", "smithing_table_top");
            case SMOKERS -> {
                blocks(templates, "smoker", "smoker_bottom", "smoker_front", "smoker_side", "smoker_top");
                blocks(templates, "smoker_fire", "smoker_front_on");
            }
            case LOOMS -> blocks(templates, "loom", "loom_bottom", "loom_front", "loom_side", "loom_top");
            case CRAFTERS -> blocks(templates, "crafter", "crafter_bottom", "crafter_east", "crafter_east_crafting", "crafter_east_triggered", "crafter_north", "crafter_north_crafting", "crafter_south", "crafter_south_triggered", "crafter_top", "crafter_top_crafting", "crafter_top_triggered", "crafter_west", "crafter_west_crafting", "crafter_west_triggered");
            case PISTONS -> blocks(templates, "oak", "piston_bottom", "piston_inner", "piston_side", "piston_top", "piston_top_sticky");
            case STICKY_PISTONS -> { }
        }
        return templates;
    }

    @Override
    public String getName() {
        return "Vanilla palette furniture textures";
    }
}
