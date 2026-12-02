package net.xanthian.variantvanillablocks.block;

import java.util.LinkedHashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.block.*;
import net.minecraft.block.enums.PistonType;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import net.xanthian.variantvanillablocks.Initialise;

/** Internal extension blocks: no item, recipe or creative-tab entry. */
public final class PistonHeads {
    public static final Map<Identifier, Block> MOD_PISTON_HEADS = new LinkedHashMap<>();
    private static final Map<Block, Block> HEADS = new IdentityHashMap<>();

    public static void registerVanillaPistonHeads() {
        for (String wood : ExtraVariants.WOODS) {
            if (wood.equals("oak")) continue;
            Identifier id = Identifier.of(Initialise.MOD_ID, wood + "_piston_head");
            Block normal = BlockFamily.PISTONS.forWood(wood);
            Block sticky = BlockFamily.STICKY_PISTONS.forWood(wood);
            Block head = Registry.register(Registries.BLOCK, id, new VariantHead(wood, normal, sticky));
            MOD_PISTON_HEADS.put(id, head);
            HEADS.put(normal, head);
            HEADS.put(sticky, head);
            HEADS.put(head, head);
        }
    }

    public static Block forBlock(Block block) {
        return HEADS.getOrDefault(block, Blocks.PISTON_HEAD);
    }

    /** Retains a head supplied by vanilla or another mod for unrelated pistons. */
    public static Block forBlock(Block block, Block fallback) {
        return HEADS.getOrDefault(block, fallback);
    }

    static boolean isPiston(Block block, Block vanilla) {
        if (block == vanilla) return true;
        var head = HEADS.get(block);
        if (head == null) return false;
        if (vanilla == Blocks.PISTON_HEAD) return block == head;
        var variant = (VariantHead) head;
        return vanilla == Blocks.PISTON && block == variant.normal
                || vanilla == Blocks.STICKY_PISTON && block == variant.sticky;
    }

    public static final class VariantHead extends PistonHeadBlock {
        private final Block normal;
        private final Block sticky;
        private VariantHead(String wood, Block normal, Block sticky) {
            super(BlockRegistration.forWood(AbstractBlock.Settings.copy(Blocks.PISTON_HEAD), wood));
            this.normal = normal;
            this.sticky = sticky;
        }
        public Block base(PistonType type) {
            return type == PistonType.STICKY ? sticky : normal;
        }
        @Override
        public ItemStack getPickStack(WorldView world, BlockPos pos, BlockState state) {
            return new ItemStack(base(state.get(TYPE)));
        }
    }
}
