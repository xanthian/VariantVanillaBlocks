package net.xanthian.variantvanillablocks.entity;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.xanthian.variantvanillablocks.block.Chests;
import net.xanthian.variantvanillablocks.block.Chests.Wood;

public final class EntityInitialise {
    private static final Map<Wood, BlockEntityType<VariantChestBlockEntity>> CHEST_TYPES = new EnumMap<>(Wood.class);

    public static void registerBlockEntities() {
        for (Wood wood : Wood.values()) {
            var block = Chests.MOD_CHESTS.get(wood.getId());
            if (block == null) throw new IllegalStateException("Chest block must be registered first: " + wood.getId());
            var type = BlockEntityType.Builder.create((pos, state) -> new VariantChestBlockEntity(wood, pos, state), block).build(null);
            CHEST_TYPES.put(wood, Registry.register(Registries.BLOCK_ENTITY_TYPE, wood.getId(), type));
        }
    }

    public static BlockEntityType<VariantChestBlockEntity> chestType(Wood wood) {
        return Objects.requireNonNull(CHEST_TYPES.get(wood), "Chest entity type not registered: " + wood);
    }
}
