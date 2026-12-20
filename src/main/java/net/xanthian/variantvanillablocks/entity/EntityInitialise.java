package net.xanthian.variantvanillablocks.entity;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.xanthian.variantvanillablocks.Initialise;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.block.custom.VariantChests;

import java.util.EnumMap;
import java.util.Map;

public final class EntityInitialise {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Initialise.MOD_ID);
    public static final Map<VariantChests, RegistryObject<BlockEntityType<VariantChestBlockEntity>>> CHESTS =
            new EnumMap<>(VariantChests.class);

    static {
        for (VariantChests type : VariantChests.values()) {
            CHESTS.put(type, BLOCK_ENTITIES.register(type.wood() + "_chest", () -> BlockEntityType.Builder
                    .of((pos, state) -> new VariantChestBlockEntity(pos, state, type), BlockFamily.CHESTS.forWood(type.wood()))
                    .build(null)));
        }
    }

    private EntityInitialise() {
    }
}
