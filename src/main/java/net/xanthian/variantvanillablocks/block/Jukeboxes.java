package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.Identifier;

/** Eleven frame woods with native playback; the original jukebox stays separate. */
public final class Jukeboxes {
    public static final Map<Identifier, Block> MOD_JUKEBOXES = new LinkedHashMap<>();
    private Jukeboxes() {}

    public static void registerVanillaJukeboxes() {
        for (String wood : ExtraVariants.WOODS) {
            Block block = new Variant(BlockRegistration.forWood(AbstractBlock.Settings.copy(Blocks.JUKEBOX), wood));
            BlockRegistration.register(wood + "_jukebox", block, MOD_JUKEBOXES);
            BlockEntityType.JUKEBOX.addSupportedBlock(block);
        }
    }

    /** Exposes vanilla's protected constructor without overriding any behaviour. */
    private static final class Variant extends JukeboxBlock {
        private Variant(AbstractBlock.Settings settings) { super(settings); }
    }
}
