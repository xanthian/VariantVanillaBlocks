package net.xanthian.variantvanillablocks.block;

import java.util.List;

/** The vanilla wood names shared by every block family. */
public final class Woods {

    public static final List<String> ALL = List.of("acacia", "bamboo", "birch", "cherry", "crimson", "dark_oak",
            "jungle", "mangrove", "oak", "spruce", "warped");

    private Woods() {
    }

    public static boolean isNether(String wood) {
        return wood.equals("crimson") || wood.equals("warped");
    }
}
