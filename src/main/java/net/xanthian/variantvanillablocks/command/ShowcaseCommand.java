package net.xanthian.variantvanillablocks.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.block.*;
import net.minecraft.block.enums.BedPart;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameMode;
import net.xanthian.variantvanillablocks.block.Beds;
import net.xanthian.variantvanillablocks.block.BlockFamily;
import net.xanthian.variantvanillablocks.block.ExtraVariants;

public final class ShowcaseCommand {
    public static final List<String> TYPES = List.of("barrel", "beehive", "bookshelf", "cartography_table",
            "chest", "chiseled_bookshelf", "composter", "crafter", "crafting_table", "fletching_table",
            "grindstone", "jukebox", "lectern", "loom", "note_block", "piston", "smithing_table", "smoker", "sticky_piston");
    public static final List<String> WOODS = Arrays.stream(ExtraVariants.WOODS).sorted().toList();

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            var showcase = CommandManager.literal("showcase")
                    .executes(context -> place(context.getSource(), TYPES));
            for (String type : TYPES) {
                showcase.then(CommandManager.literal(type)
                        .executes(context -> place(context.getSource(), List.of(type))));
            }
            showcase.then(CommandManager.literal("beds").executes(context -> placeBeds(context.getSource())));
            dispatcher.register(CommandManager.literal("vvb").requires(ShowcaseCommand::canShowcase)
                    .then(showcase));
        });
    }

    private static boolean canShowcase(ServerCommandSource source) {
        var player = source.getPlayer();
        return source.hasPermissionLevel(2) && player != null
                && player.interactionManager.getGameMode() == GameMode.CREATIVE;
    }

    /** Columns run east in alphabetical wood order; each row steps one block south and up. */
    public static Map<BlockPos, BlockState> plan(BlockPos origin, List<String> types) {
        Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
        for (int row = 0; row < types.size(); row++) {
            String type = types.get(row);
            if (!TYPES.contains(type)) throw new IllegalArgumentException("Unknown showcase type: " + type);
            BlockFamily family = Arrays.stream(BlockFamily.values()).filter(value -> value.path.equals(type)).findFirst().orElseThrow();
            for (int column = 0; column < WOODS.size(); column++) {
                Block block = family.forWood(WOODS.get(column));
                BlockState state = block.getDefaultState();
                if (state.contains(Properties.HORIZONTAL_FACING)) state = state.with(Properties.HORIZONTAL_FACING, Direction.NORTH);
                if (state.contains(Properties.FACING)) state = state.with(Properties.FACING, Direction.NORTH);
                blocks.put(origin.add(column, row, row), state);
            }
        }
        return Collections.unmodifiableMap(blocks);
    }

    public static Map<BlockPos, BlockState> bedPlan(BlockPos origin) {
        Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
        for (DyeColor color : DyeColor.values()) {
            for (int column = 0; column < WOODS.size(); column++) {
                BlockPos foot = origin.add(column * 2, color.getId(), color.getId());
                BlockState state = Beds.forWood(WOODS.get(column), color).getDefaultState().with(BedBlock.FACING, Direction.SOUTH);
                blocks.put(foot, state.with(BedBlock.PART, BedPart.FOOT));
                blocks.put(foot.south(), state.with(BedBlock.PART, BedPart.HEAD));
            }
        }
        return Collections.unmodifiableMap(blocks);
    }

    private static int placeBeds(ServerCommandSource source) throws CommandSyntaxException {
        BlockPos origin = source.getPlayerOrThrow().getBlockPos().south(2);
        String colors = String.join(", ", Arrays.stream(DyeColor.values()).map(DyeColor::getName).toList());
        return place(source, origin, bedPlan(origin), WOODS.size() * DyeColor.values().length,
                "beds. Colors step south and up: " + colors);
    }

    private static int place(ServerCommandSource source, List<String> types) throws CommandSyntaxException {
        BlockPos origin = source.getPlayerOrThrow().getBlockPos().south(2);
        return place(source, origin, plan(origin, types), types.size() * WOODS.size(),
                "blocks. Rows step south and up: " + String.join(", ", types));
    }

    private static int place(ServerCommandSource source, BlockPos origin, Map<BlockPos, BlockState> blocks,
            int count, String description) {
        // Recheck at execution in case a parsed command outlives a game-mode change.
        if (!canShowcase(source)) {
            source.sendError(Text.literal("Showcase requires Creative mode and operator permission level 2."));
            return 0;
        }
        var world = source.getWorld();
        int width = blocks.keySet().stream().mapToInt(pos -> pos.getX() - origin.getX() + 1).max().orElse(0);
        int depth = blocks.keySet().stream().mapToInt(pos -> pos.getZ() - origin.getZ() + 1).max().orElse(0);
        int height = blocks.keySet().stream().mapToInt(pos -> pos.getY() - origin.getY() + 1).max().orElse(0);
        // Validate the entire display volume before changing the world.
        for (BlockPos pos : BlockPos.iterate(origin, origin.add(width - 1, height - 1, depth - 1))) {
            if (world.isOutOfHeightLimit(pos) || !world.getWorldBorder().contains(pos)
                    || !world.isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4) || !world.isAir(pos)) {
                source.sendError(Text.literal("Showcase needs a clear, loaded " + width + " wide x "
                        + height + " high x " + depth + " deep area starting two blocks south at your feet level. Blocked at " + pos.toShortString()));
                return 0;
            }
        }
        blocks.forEach((pos, state) -> world.setBlockState(pos, state, Block.NOTIFY_ALL));
        source.sendFeedback(() -> Text.literal("Placed " + count + " " + description
                + ". Woods west to east: " + String.join(", ", WOODS) + "."), false);
        return count;
    }
}
