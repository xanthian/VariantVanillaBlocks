package net.xanthian.variantvanillablocks.block;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.xanthian.variantvanillablocks.Initialise;
import net.minecraft.util.Identifier;

/** Shared wood names and views over the per-type registries. */
public final class ExtraVariants {
    public static final TagKey<Item> BAMBOO_LOGS = TagKey.of(RegistryKeys.ITEM, Identifier.of(Initialise.MOD_ID, "bamboo_logs"));
    public static boolean isNetherWood(Identifier id) {
        return id.getPath().startsWith("crimson_") || id.getPath().startsWith("warped_");
    }
    public static final String[] WOODS = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "bamboo", "crimson", "warped"};

    public static Map<String, Block> blocks() {
        Map<String, Block> blocks = new LinkedHashMap<>();
        for (var registry : List.of(Looms.MOD_LOOMS, Crafters.MOD_CRAFTERS,
                Pistons.MOD_PISTONS, StickyPistons.MOD_STICKY_PISTONS)) {
            registry.forEach((id, block) -> blocks.put(id.getPath(), block));
        }
        return Collections.unmodifiableMap(blocks);
    }

    public static boolean isPiston(Block block, Block vanilla) {
        return PistonHeads.isPiston(block, vanilla);
    }
}
