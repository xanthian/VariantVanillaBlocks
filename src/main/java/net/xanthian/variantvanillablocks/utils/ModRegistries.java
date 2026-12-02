package net.xanthian.variantvanillablocks.utils;

import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.xanthian.variantvanillablocks.block.Beds;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.block.ExtraVariants;
import net.xanthian.variantvanillablocks.block.PistonHeads;

public final class ModRegistries {
    public static void registerFuelandFlammable() {
        var fuels = FuelRegistry.INSTANCE;
        var fire = FlammableBlockRegistry.getDefaultInstance();
        Beds.MOD_BEDS.values().forEach(block -> {
            var bed = Beds.variant(block);
            if (bed.wood().equals("crimson") || bed.wood().equals("warped")) {
                fuels.remove(block);
                fire.add(block, 0, 0);
                return;
            }
            Integer fuel = fuels.get(Beds.vanilla(bed.color()));
            if (fuel != null && fuel > 0) fuels.add(block, fuel);
            var nativeFire = fire.get(Beds.vanilla(bed.color()));
            if (nativeFire != null) fire.add(block, nativeFire.getBurnChance(), nativeFire.getSpreadChance());
        });
        for (BlockFamily family : BlockFamily.values()) {
            Integer fuel = fuels.get(family.vanilla);
            var nativeFire = fire.get(family.vanilla);
            family.variants().forEach((id, block) -> {
                if (ExtraVariants.isNetherWood(id)) {
                    fuels.remove(block);
                    fire.add(block, 0, 0);
                    return;
                }
                if (fuel != null && fuel > 0) fuels.add(block, fuel);
                if (nativeFire != null) fire.add(block, nativeFire.getBurnChance(), nativeFire.getSpreadChance());
            });
        }
        // Heads have no items; avoid scanning unrelated mods' global registries at startup.
        PistonHeads.MOD_PISTON_HEADS.forEach((id, block) -> {
            if (ExtraVariants.isNetherWood(id)) fire.add(block, 0, 0);
        });
    }
}
