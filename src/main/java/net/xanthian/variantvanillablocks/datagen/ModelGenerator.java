package net.xanthian.variantvanillablocks.datagen;

import com.google.gson.JsonObject;
import java.util.Optional;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.data.client.*;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.xanthian.variantvanillablocks.block.*;
import net.xanthian.variantvanillablocks.Initialise;

public class ModelGenerator extends FabricModelProvider {
    private static final TextureKey SIDES_TEXTURE = TextureKey.of("sides");
    private static final TextureKey BASE_TEXTURE = TextureKey.of("base");
    private static final TextureKey PIVOT_TEXTURE = TextureKey.of("pivot");
    private static final TextureKey ROUND_TEXTURE = TextureKey.of("round");
    private static final TextureKey LEG_TEXTURE = TextureKey.of("leg");
    private static final TextureKey CHEST_TEXTURE = TextureKey.of("chest");
    private static final Model CHEST_MODEL = model("variantchest", CHEST_TEXTURE);
    private static final Model COMPOSTER_MODEL = model("variantcomposter", TextureKey.TOP, TextureKey.BOTTOM, TextureKey.SIDE, TextureKey.INSIDE, TextureKey.PARTICLE);
    private static final Model GRINDSTONE_MODEL = model("variantgrindstone", PIVOT_TEXTURE, TextureKey.SIDE, ROUND_TEXTURE, LEG_TEXTURE, TextureKey.PARTICLE);
    private static final Model LECTERN_MODEL = model("variantlectern", BASE_TEXTURE, TextureKey.BOTTOM, SIDES_TEXTURE, TextureKey.FRONT, TextureKey.TOP, TextureKey.PARTICLE);

    private static Identifier blockModelId(String path) {
        return Identifier.of(Initialise.MOD_ID, "block/" + path);
    }

    private static Model model(String parent, TextureKey... textures) {
        return new Model(Optional.of(blockModelId(parent)), Optional.empty(), textures);
    }


    public ModelGenerator(FabricDataOutput output) {
        super(output);
    }

    private static Identifier getMCBlockId(String id) {
        return Identifier.of(id);
    }

    private static Identifier getId(Block block) {
        Identifier identifier = Registries.BLOCK.getId(block);
        return identifier.withPrefixedPath("chest/");
    }

    @Override
    public void generateBlockStateModels(BlockStateModelGenerator blockStateModelGenerator) {
        for (String kind : new String[]{"composter", "grindstone", "lectern"}) {
            JsonObject template = VanillaResources.read("models/block/" + kind + ".json").getAsJsonObject();
            template.remove("textures"); // Each variant supplies the complete texture map.
            blockStateModelGenerator.modelCollector.accept(blockModelId("variant" + kind), () -> template);
        }
        blockStateModelGenerator.modelCollector.accept(blockModelId("variantchest"), ChestItemModel::generate);
        Beds.MOD_BEDS.forEach((id, block) -> {
            var bed = Beds.variant(block);
            Block planks = Registries.BLOCK.get(Identifier.ofVanilla(bed.wood() + "_planks"));
            blockStateModelGenerator.registerBuiltin(id.withPrefixedPath("block/"), planks).includeWithoutItem(block);
            JsonObject item = new JsonObject();
            item.addProperty("parent", "minecraft:item/template_bed");
            JsonObject textures = new JsonObject();
            textures.addProperty("particle", "minecraft:block/" + bed.color().getName() + "_wool");
            item.add("textures", textures);
            blockStateModelGenerator.modelCollector.accept(ModelIds.getItemModelId(block.asItem()), () -> item);
            blockStateModelGenerator.excludeFromSimpleItemModelGeneration(block);
        });
        ExtraVariantModels extraModels = new ExtraVariantModels(blockStateModelGenerator);
        PistonHeads.MOD_PISTON_HEADS.forEach((id, block) -> extraModels.generate(block, id.getPath().replaceFirst("_piston_head$", ""), "piston_head"));
        for (BlockFamily family : BlockFamily.values()) {
            family.variants().forEach((id, block) -> {
                String wood = id.getPath().substring(0, id.getPath().length() - family.path.length() - 1);
                Block planks = Registries.BLOCK.get(Identifier.ofVanilla(wood + "_planks"));
                switch (family) {
                    case BARRELS -> createBarrel(blockStateModelGenerator, block);
                    case NOTE_BLOCKS -> blockStateModelGenerator.registerSimpleCubeAll(block);
                    case JUKEBOXES -> blockStateModelGenerator.blockStateCollector.accept(
                            BlockStateModelGenerator.createSingletonBlockState(block,
                                    Models.CUBE_TOP.upload(block, TextureMap.of(TextureKey.SIDE, TextureMap.getSubId(block, "_side"))
                                            .put(TextureKey.TOP, TextureMap.getSubId(block, "_top")), blockStateModelGenerator.modelCollector)));
                    case BEEHIVES -> blockStateModelGenerator.registerBeehive(block, TextureMap::sideFrontEnd);
                    case BOOKSHELVES -> blockStateModelGenerator.registerCubeWithCustomTextures(block, planks, ModelGenerator::bookshelfTextures);
                    case CARTOGRAPHY_TABLES -> blockStateModelGenerator.registerCubeWithCustomTextures(block, planks, ModelGenerator::cartographyTextures);
                    case CHESTS -> blockStateModelGenerator.registerBuiltin(id.withPrefixedPath("block/"), planks).includeWithoutItem(block);
                    case CHISELED_BOOKSHELVES -> extraModels.generate(block, wood, family.path);
                    case COMPOSTERS -> createComposter(blockStateModelGenerator, block);
                    case CRAFTING_TABLES -> blockStateModelGenerator.registerCubeWithCustomTextures(block, planks, TextureMap::frontSideWithCustomBottom);
                    case FLETCHING_TABLES -> blockStateModelGenerator.registerCubeWithCustomTextures(block, planks, TextureMap::frontTopSide);
                    case GRINDSTONES -> createGrindstone(blockStateModelGenerator, block, wood);
                    case LECTERNS -> createLectern(blockStateModelGenerator, block, planks);
                    case SMITHING_TABLES -> createSmithingTable(blockStateModelGenerator, block);
                    case SMOKERS -> blockStateModelGenerator.registerCooker(block, TexturedModel.ORIENTABLE_WITH_BOTTOM);
                    case CRAFTERS, LOOMS, PISTONS, STICKY_PISTONS -> extraModels.generate(block, wood, family.path);
                }
            });
        }
    }
    @Override
    public void generateItemModels(ItemModelGenerator itemModelGenerator) {
        Chests.MOD_CHESTS.values().forEach(block -> createChestItem(itemModelGenerator, block));
    }

    private void createBarrel(BlockStateModelGenerator blockStateModelGenerator, Block block) {
        Identifier identifier = TextureMap.getSubId(block, "_top_open");
blockStateModelGenerator.blockStateCollector.accept(VariantsBlockStateSupplier.create(block).coordinate(blockStateModelGenerator.createUpDefaultFacingVariantMap())
                .coordinate(BlockStateVariantMap.create(Properties.OPEN).register(false, BlockStateVariant.create()
                        .put(VariantSettings.MODEL, TexturedModel.CUBE_BOTTOM_TOP.upload(block, blockStateModelGenerator.modelCollector))).register(true, BlockStateVariant.create()
                        .put(VariantSettings.MODEL, TexturedModel.CUBE_BOTTOM_TOP.get(block).textures(textureMap -> textureMap
                                .put(TextureKey.TOP, identifier)).upload(block, "_open", blockStateModelGenerator.modelCollector)))));
    }

    private void createComposter(BlockStateModelGenerator blockStateModelGenerator, Block block) {
        TextureMap textureMap = TextureMap.of(
                        TextureKey.TOP, TextureMap.getSubId(block, "_top"))
                .put(TextureKey.BOTTOM, TextureMap.getSubId(block, "_bottom"))
                .put(TextureKey.INSIDE, TextureMap.getSubId(block, "_bottom"))
                .put(TextureKey.PARTICLE, TextureMap.getSubId(block, "_side"))
                .put(TextureKey.SIDE, TextureMap.getSubId(block, "_side"));
        COMPOSTER_MODEL.upload(block, textureMap, blockStateModelGenerator.modelCollector);
        blockStateModelGenerator.blockStateCollector.accept(MultipartBlockStateSupplier.create(block).with(BlockStateVariant.create()
                .put(VariantSettings.MODEL, TextureMap.getId(block))).with(When.create().set(Properties.LEVEL_8, 1), BlockStateVariant.create()
                .put(VariantSettings.MODEL, TextureMap.getSubId(Blocks.COMPOSTER, "_contents1"))).with(When.create().set(Properties.LEVEL_8, 2), BlockStateVariant.create()
                .put(VariantSettings.MODEL, TextureMap.getSubId(Blocks.COMPOSTER, "_contents2"))).with(When.create().set(Properties.LEVEL_8, 3), BlockStateVariant.create()
                .put(VariantSettings.MODEL, TextureMap.getSubId(Blocks.COMPOSTER, "_contents3"))).with(When.create().set(Properties.LEVEL_8, 4), BlockStateVariant.create()
                .put(VariantSettings.MODEL, TextureMap.getSubId(Blocks.COMPOSTER, "_contents4"))).with(When.create().set(Properties.LEVEL_8, 5), BlockStateVariant.create()
                .put(VariantSettings.MODEL, TextureMap.getSubId(Blocks.COMPOSTER, "_contents5"))).with(When.create().set(Properties.LEVEL_8, 6), BlockStateVariant.create()
                .put(VariantSettings.MODEL, TextureMap.getSubId(Blocks.COMPOSTER, "_contents6"))).with(When.create().set(Properties.LEVEL_8, 7), BlockStateVariant.create()
                .put(VariantSettings.MODEL, TextureMap.getSubId(Blocks.COMPOSTER, "_contents7"))).with(When.create().set(Properties.LEVEL_8, 8), BlockStateVariant.create()
                .put(VariantSettings.MODEL, TextureMap.getSubId(Blocks.COMPOSTER, "_contents_ready"))));
    }

    private void createGrindstone(BlockStateModelGenerator blockStateModelGenerator, Block block, String wood) {
        String leg = switch (wood) {
            case "crimson", "warped" -> wood + "_stem";
            case "bamboo" -> "bamboo_block";
            default -> wood + "_log";
        };
        TextureMap textureMap = TextureMap.of(
                        PIVOT_TEXTURE, TextureMap.getSubId(block, "_pivot"))
                .put(ROUND_TEXTURE, getMCBlockId("minecraft:block/grindstone_round"))
                .put(TextureKey.SIDE, getMCBlockId("minecraft:block/grindstone_side"))
                .put(TextureKey.PARTICLE, getMCBlockId("minecraft:block/grindstone_side"))
                .put(LEG_TEXTURE, Identifier.ofVanilla("block/" + leg));
        GRINDSTONE_MODEL.upload(block, textureMap, blockStateModelGenerator.modelCollector);
        blockStateModelGenerator.blockStateCollector.accept(VariantsBlockStateSupplier.create(block, BlockStateVariant.create()
                .put(VariantSettings.MODEL, ModelIds.getBlockModelId(block))).coordinate(BlockStateVariantMap.create(Properties.BLOCK_FACE, Properties.HORIZONTAL_FACING).register(BlockFace.FLOOR, Direction.NORTH, BlockStateVariant.create()).register(BlockFace.FLOOR, Direction.EAST, BlockStateVariant.create()
                .put(VariantSettings.Y, VariantSettings.Rotation.R90)).register(BlockFace.FLOOR, Direction.SOUTH, BlockStateVariant.create()
                .put(VariantSettings.Y, VariantSettings.Rotation.R180)).register(BlockFace.FLOOR, Direction.WEST, BlockStateVariant.create()
                .put(VariantSettings.Y, VariantSettings.Rotation.R270)).register(BlockFace.WALL, Direction.NORTH, BlockStateVariant.create()
                .put(VariantSettings.X, VariantSettings.Rotation.R90)).register(BlockFace.WALL, Direction.EAST, BlockStateVariant.create()
                .put(VariantSettings.X, VariantSettings.Rotation.R90)
                .put(VariantSettings.Y, VariantSettings.Rotation.R90)).register(BlockFace.WALL, Direction.SOUTH, BlockStateVariant.create()
                .put(VariantSettings.X, VariantSettings.Rotation.R90)
                .put(VariantSettings.Y, VariantSettings.Rotation.R180)).register(BlockFace.WALL, Direction.WEST, BlockStateVariant.create()
                .put(VariantSettings.X, VariantSettings.Rotation.R90)
                .put(VariantSettings.Y, VariantSettings.Rotation.R270)).register(BlockFace.CEILING, Direction.SOUTH, BlockStateVariant.create()
                .put(VariantSettings.X, VariantSettings.Rotation.R180)).register(BlockFace.CEILING, Direction.WEST, BlockStateVariant.create()
                .put(VariantSettings.X, VariantSettings.Rotation.R180).put(VariantSettings.Y, VariantSettings.Rotation.R90)).register(BlockFace.CEILING, Direction.NORTH, BlockStateVariant.create()
                .put(VariantSettings.X, VariantSettings.Rotation.R180).put(VariantSettings.Y, VariantSettings.Rotation.R180)).register(BlockFace.CEILING, Direction.EAST, BlockStateVariant.create()
                .put(VariantSettings.X, VariantSettings.Rotation.R180).put(VariantSettings.Y, VariantSettings.Rotation.R270))));
    }

    private void createLectern(BlockStateModelGenerator blockStateModelGenerator, Block block, Block plank) {
        TextureMap textureMap = TextureMap.of(
                        TextureKey.TOP, TextureMap.getSubId(block, "_top"))
                .put(TextureKey.BOTTOM, TextureMap.getId(plank))
                .put(BASE_TEXTURE, TextureMap.getSubId(block, "_base"))
                .put(TextureKey.PARTICLE, TextureMap.getSubId(block, "_sides"))
                .put(TextureKey.FRONT, TextureMap.getSubId(block, "_front"))
                .put(SIDES_TEXTURE, TextureMap.getSubId(block, "_sides"));
        LECTERN_MODEL.upload(block, textureMap, blockStateModelGenerator.modelCollector);
        blockStateModelGenerator.blockStateCollector.accept(VariantsBlockStateSupplier.create(block, BlockStateVariant.create()
                .put(VariantSettings.MODEL, ModelIds.getBlockModelId(block))).coordinate(BlockStateModelGenerator.createNorthDefaultHorizontalRotationStates()));
    }

    private void createSmithingTable(BlockStateModelGenerator blockStateModelGenerator, Block block) {
        TextureMap textureMap = new TextureMap().put(TextureKey.PARTICLE, TextureMap.getSubId(block, "_front"))
                .put(TextureKey.DOWN, TextureMap.getSubId(block, "_bottom"))
                .put(TextureKey.UP, TextureMap.getSubId(Blocks.SMITHING_TABLE, "_top"))
                .put(TextureKey.NORTH, TextureMap.getSubId(block, "_front"))
                .put(TextureKey.SOUTH, TextureMap.getSubId(block, "_front"))
                .put(TextureKey.EAST, TextureMap.getSubId(block, "_side"))
                .put(TextureKey.WEST, TextureMap.getSubId(block, "_side"));
        blockStateModelGenerator.blockStateCollector.accept(BlockStateModelGenerator.createSingletonBlockState(block, Models.CUBE.upload(block, textureMap, blockStateModelGenerator.modelCollector)));
    }

    private void createChestItem(ItemModelGenerator itemModelGenerator, Block block) {
        TextureMap textureMap = new TextureMap().put(CHEST_TEXTURE, getId(block));
        CHEST_MODEL.upload(ModelIds.getItemModelId(block.asItem()), textureMap, itemModelGenerator.writer);
    }
    // Texture map used in datagen for the Cartography Table models
    private static TextureMap cartographyTextures(Block frontTopSideBlock, Block downBlock) {
        return (new TextureMap())
                .put(TextureKey.PARTICLE, TextureMap.getSubId(frontTopSideBlock, "_side3"))
                .put(TextureKey.DOWN, TextureMap.getId(downBlock))
                .put(TextureKey.UP, TextureMap.getSubId(frontTopSideBlock, "_top"))
                .put(TextureKey.NORTH, TextureMap.getSubId(frontTopSideBlock, "_side3"))
                .put(TextureKey.SOUTH, TextureMap.getSubId(frontTopSideBlock, "_side1"))
                .put(TextureKey.EAST, TextureMap.getSubId(frontTopSideBlock, "_side3"))
                .put(TextureKey.WEST, TextureMap.getSubId(frontTopSideBlock, "_side2"));
    }

    // Texture map used in datagen for the Bookshelf models
    private static TextureMap bookshelfTextures(Block frontTopSideBlock, Block endBlock) {
        return (new TextureMap())
                .put(TextureKey.PARTICLE, TextureMap.getId(frontTopSideBlock))
                .put(TextureKey.DOWN, TextureMap.getId(endBlock))
                .put(TextureKey.UP, TextureMap.getId(endBlock))
                .put(TextureKey.NORTH, TextureMap.getId(frontTopSideBlock))
                .put(TextureKey.SOUTH, TextureMap.getId(frontTopSideBlock))
                .put(TextureKey.EAST, TextureMap.getId(frontTopSideBlock))
                .put(TextureKey.WEST, TextureMap.getId(frontTopSideBlock));
    }

}
