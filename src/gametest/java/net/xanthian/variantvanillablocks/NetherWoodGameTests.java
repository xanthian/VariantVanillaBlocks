package net.xanthian.variantvanillablocks;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.test.*;
import net.xanthian.variantvanillablocks.block.ExtraVariants;

public class NetherWoodGameTests implements FabricGameTest {
    @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE)
    public void everyNetherVariantResistsFireAndCannotFuelFurnaces(TestContext context) {
        int items = 0, blocks = 0;
        for (var item : Registries.ITEM) {
            var id = Registries.ITEM.getId(item);
            if (!id.getNamespace().equals(Initialise.MOD_ID) || !ExtraVariants.isNetherWood(id)) continue;
            context.assertTrue(new ItemStack(item).isIn(ItemTags.NON_FLAMMABLE_WOOD), "Missing non-flammable wood tag: " + id);
            Integer fuel = FuelRegistry.INSTANCE.get(item);
            context.assertTrue(fuel == null || fuel == 0, "Nether variant is furnace fuel: " + id);
            items++;
        }
        for (var block : Registries.BLOCK) {
            var id = Registries.BLOCK.getId(block);
            if (!id.getNamespace().equals(Initialise.MOD_ID) || !ExtraVariants.isNetherWood(id)) continue;
            var entry = FlammableBlockRegistry.getDefaultInstance().get(block);
            context.assertTrue(entry == null || (entry.getBurnChance() == 0 && entry.getSpreadChance() == 0), "Nether variant can burn/spread fire: " + id);
            context.assertTrue(!block.getDefaultState().isBurnable(), "Nether variant can ignite nearby lava fire: " + id);
            blocks++;
        }
        context.assertTrue(items == 70 && blocks == 72, "Nether audit must cover 70 items and 72 blocks, including beds and heads");
        context.complete();
    }
}
