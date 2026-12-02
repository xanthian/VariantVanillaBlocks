package net.xanthian.variantvanillablocks.utils;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BedPart;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.poi.PointOfInterestType;
import net.minecraft.world.poi.PointOfInterestTypes;
import net.xanthian.variantvanillablocks.block.Beds;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.mixin.PointOfInterestTypesAccessor;

public final class ModPOITypes {
    public static void init() {
        register(PointOfInterestTypes.FISHERMAN, BlockFamily.BARRELS);
        register(PointOfInterestTypes.CARTOGRAPHER, BlockFamily.CARTOGRAPHY_TABLES);
        register(PointOfInterestTypes.FLETCHER, BlockFamily.FLETCHING_TABLES);
        register(PointOfInterestTypes.LIBRARIAN, BlockFamily.LECTERNS);
        register(PointOfInterestTypes.BEEHIVE, BlockFamily.BEEHIVES);
        register(PointOfInterestTypes.WEAPONSMITH, BlockFamily.GRINDSTONES);
        register(PointOfInterestTypes.FARMER, BlockFamily.COMPOSTERS);
        register(PointOfInterestTypes.TOOLSMITH, BlockFamily.SMITHING_TABLES);
        register(PointOfInterestTypes.BUTCHER, BlockFamily.SMOKERS);
        register(PointOfInterestTypes.SHEPHERD, BlockFamily.LOOMS);
        registerBeds();
    }

    private static void registerBeds() {
        var entry = Registries.POINT_OF_INTEREST_TYPE.getEntry(PointOfInterestTypes.HOME).orElseThrow();
        var states = new HashSet<BlockState>(entry.value().blockStates);
        var lookup = PointOfInterestTypesAccessor.getPointOfInterestStatesToType();
        Beds.MOD_BEDS.values().forEach(block -> block.getStateManager().getStates().forEach(state -> {
            if (state.get(BedBlock.PART) == BedPart.HEAD) {
                lookup.putIfAbsent(state, entry);
                states.add(state);
            }
        }));
        entry.value().blockStates = Set.copyOf(states);
    }

    private static void register(RegistryKey<PointOfInterestType> key, BlockFamily family) {
        var entry = Registries.POINT_OF_INTEREST_TYPE.getEntry(key).orElseThrow();
        var states = new HashSet<BlockState>(entry.value().blockStates);
        var lookup = PointOfInterestTypesAccessor.getPointOfInterestStatesToType();
        family.variants().values().forEach(block -> block.getStateManager().getStates().forEach(state -> {
            lookup.putIfAbsent(state, entry);
            states.add(state);
        }));
        entry.value().blockStates = Set.copyOf(states);
    }
}
