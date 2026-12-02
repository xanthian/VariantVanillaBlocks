package net.xanthian.variantvanillablocks.block;

import java.util.Map;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.xanthian.variantvanillablocks.Initialise;

final class BlockRegistration {
    static AbstractBlock.Settings nonFlammable(AbstractBlock.Settings settings) {
        settings.burnable = false;
        return settings;
    }

    static AbstractBlock.Settings forWood(AbstractBlock.Settings settings, String wood) {
        return wood.equals("crimson") || wood.equals("warped") ? nonFlammable(settings) : settings;
    }
    private BlockRegistration() { }

    static void register(String name, Block block, Map<Identifier, Block> variants) {
        Identifier id = Identifier.of(Initialise.MOD_ID, name);
        Registry.register(Registries.BLOCK, id, block);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        variants.put(id, block);
    }
}
