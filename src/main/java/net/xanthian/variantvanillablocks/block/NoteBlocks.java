package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.NoteBlock;
import net.minecraft.util.Identifier;

/** All eleven frame woods; the original vanilla note block remains a separate style. */
public final class NoteBlocks {
    public static final Map<Identifier, Block> MOD_NOTE_BLOCKS = new LinkedHashMap<>();

    private NoteBlocks() {}

    public static void registerVanillaNoteBlocks() {
        for (String wood : ExtraVariants.WOODS) {
            BlockRegistration.register(wood + "_note_block",
                    new NoteBlock(BlockRegistration.forWood(AbstractBlock.Settings.copy(Blocks.NOTE_BLOCK), wood)), MOD_NOTE_BLOCKS);
        }
    }
}
