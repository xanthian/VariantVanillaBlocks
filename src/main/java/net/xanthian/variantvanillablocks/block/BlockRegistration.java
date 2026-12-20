package net.xanthian.variantvanillablocks.block;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.xanthian.variantvanillablocks.Initialise;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.function.Supplier;

/** Shared registration for every block family. Variants copy their vanilla block, not planks. */
public final class BlockRegistration {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Initialise.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Initialise.MOD_ID);

    private BlockRegistration() {
    }

    /**
     * @param burnTime furnace fuel time in ticks, or -1 for vanilla's own lookup. Nether woods never burn.
     */
    static RegistryObject<Block> register(Map<String, RegistryObject<Block>> variants, String wood, String path,
                                          int burnTime, Supplier<Block> factory) {
        RegistryObject<Block> block = BLOCKS.register(wood + "_" + path, factory);
        int fuel = Woods.isNether(wood) ? 0 : burnTime;
        ITEMS.register(wood + "_" + path, () -> new VariantBlockItem(block.get(), fuel));
        variants.put(wood, block);
        return block;
    }

    static BlockBehaviour.Properties properties(Block vanilla, String wood) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.copy(vanilla);
        if (Woods.isNether(wood)) {
            properties.ignitedByLava = false;
            if (vanilla.defaultMapColor() == MapColor.WOOD) {
                properties.mapColor(wood.equals("crimson") ? MapColor.CRIMSON_STEM : MapColor.WARPED_STEM);
            }
        }
        return properties;
    }

    /** Properties.copy drops state predicates in 1.20.1, so vanilla's piston ones are restored here. */
    static BlockBehaviour.Properties pistonProperties(Block vanilla, String wood) {
        return withPistonPredicates(properties(vanilla, wood));
    }

    public static BlockBehaviour.Properties withPistonPredicates(BlockBehaviour.Properties properties) {
        BlockBehaviour.StatePredicate retracted = (state, level, pos) -> !state.getValue(PistonBaseBlock.EXTENDED);
        return properties
                .isRedstoneConductor((state, level, pos) -> false)
                .isSuffocating(retracted)
                .isViewBlocking(retracted);
    }

    public static final class VariantBlockItem extends BlockItem {
        private final int burnTime;

        public VariantBlockItem(Block block, int burnTime) {
            super(block, new Item.Properties());
            this.burnTime = burnTime;
        }

        @Override
        public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
            return burnTime;
        }
    }
}
