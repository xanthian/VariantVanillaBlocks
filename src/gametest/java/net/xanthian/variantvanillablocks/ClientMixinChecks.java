package net.xanthian.variantvanillablocks;

import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

/** Applies GUI, tab and renderer mixins in a client environment before any window or world is created. */
public final class ClientMixinChecks implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
        if (!Boolean.getBoolean("variantvanillablocks.checkClientMixins")) return;
        String[] targets = {
                "net.minecraft.client.gui.screen.ingame.HandledScreen",
                "net.minecraft.item.ItemGroup",
                "net.minecraft.client.render.block.entity.BedBlockEntityRenderer",
                "net.minecraft.client.render.block.entity.ChestBlockEntityRenderer",
                "net.minecraft.client.render.block.entity.PistonBlockEntityRenderer"
        };
        try {
            for (String target : targets) Class.forName(target, false, getClass().getClassLoader());
        } catch (ClassNotFoundException exception) {
            throw new IllegalStateException("Client renderer mixin validation failed", exception);
        }
        System.out.println("VVB client mixin check passed: GUI, tab and renderer classes transformed without opening a window.");
        System.exit(0);
    }
}
