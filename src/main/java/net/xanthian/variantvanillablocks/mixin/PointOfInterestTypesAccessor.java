package net.xanthian.variantvanillablocks.mixin;

import java.util.Map;
import net.minecraft.block.BlockState;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.poi.PointOfInterestType;
import net.minecraft.world.poi.PointOfInterestTypes;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Exposes the vanilla state-to-POI lookup so variant states can use existing villager and bee POIs.
 *
 * @author Aton-kish
 * @see PointOfInterestTypes
 */

@Mixin(PointOfInterestTypes.class)
public interface PointOfInterestTypesAccessor {
    /**
     * Returns the mutable lookup used when resolving a block state's point of interest.
     * The registration code also updates the corresponding POI type's block-state set.
     *
     * @return the vanilla block-state to POI registry-entry map
     */
    @Accessor("POI_STATES_TO_TYPE")
    static Map<BlockState, RegistryEntry<PointOfInterestType>> getPointOfInterestStatesToType() {
        throw new UnsupportedOperationException();
    }
}
