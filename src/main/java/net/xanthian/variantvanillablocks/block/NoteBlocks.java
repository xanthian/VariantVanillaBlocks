package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class NoteBlocks {

    /** Registered variants, keyed by wood name. */
    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();

    public static final RegistryObject<Block> ACACIA_NOTE_BLOCK = register("acacia");
    public static final RegistryObject<Block> BAMBOO_NOTE_BLOCK = register("bamboo");
    public static final RegistryObject<Block> BIRCH_NOTE_BLOCK = register("birch");
    public static final RegistryObject<Block> CHERRY_NOTE_BLOCK = register("cherry");
    public static final RegistryObject<Block> CRIMSON_NOTE_BLOCK = register("crimson");
    public static final RegistryObject<Block> DARK_OAK_NOTE_BLOCK = register("dark_oak");
    public static final RegistryObject<Block> JUNGLE_NOTE_BLOCK = register("jungle");
    public static final RegistryObject<Block> MANGROVE_NOTE_BLOCK = register("mangrove");
    public static final RegistryObject<Block> OAK_NOTE_BLOCK = register("oak");
    public static final RegistryObject<Block> SPRUCE_NOTE_BLOCK = register("spruce");
    public static final RegistryObject<Block> WARPED_NOTE_BLOCK = register("warped");

    private NoteBlocks() {
    }

    private static RegistryObject<Block> register(String wood) {
        return BlockRegistration.register(VARIANTS, wood, "note_block", 300,
                () -> new NoteBlock(BlockRegistration.properties(Blocks.NOTE_BLOCK, wood)));
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }
}
