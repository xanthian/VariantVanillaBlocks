package net.xanthian.variantvanillablocks.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraftforge.registries.RegistryObject;

import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/** Internal extension blocks: no item, recipe or creative tab entry. */
public final class PistonHeads {

    public static final Map<String, RegistryObject<Block>> VARIANTS = new LinkedHashMap<>();
    private static Map<Block, Block> heads = Map.of();

    static {
        for (String wood : Pistons.VARIANTS.keySet()) {
            VARIANTS.put(wood, BlockRegistration.BLOCKS.register(wood + "_piston_head", () -> new VariantHead(BlockRegistration.properties(Blocks.PISTON_HEAD, wood),
                    sticky -> (sticky ? BlockFamily.STICKY_PISTONS : BlockFamily.PISTONS).forWood(wood))));
        }
    }

    private PistonHeads() {
    }

    /** Loads this class so its blocks are queued for registration. */
    public static void init() {
    }

    /** Builds the piston to head lookup once blocks exist. */
    public static void initialise() {
        heads = new IdentityHashMap<>();
        VARIANTS.values().forEach(head -> add((VariantHead) head.get()));
    }

    public static void add(VariantHead head) {
        heads.put(head.base(false), head);
        heads.put(head.base(true), head);
        heads.put(head, head);
    }

    /** The matching head for a variant piston or head; unrelated pistons keep the supplied one. */
    public static Block forBlock(Block block, Block fallback) {
        return heads.getOrDefault(block, fallback);
    }

    public static final class VariantHead extends PistonHeadBlock {
        private final Function<Boolean, Block> base;

        /** @param base the piston this head belongs to, given whether it is sticky */
        public VariantHead(Properties properties, Function<Boolean, Block> base) {
            super(properties.noLootTable());
            this.base = base;
        }

        public Block base(boolean sticky) {
            return base.apply(sticky);
        }

        @Override
        public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
            return new ItemStack(base(state.getValue(TYPE) == PistonType.STICKY));
        }
    }
}
