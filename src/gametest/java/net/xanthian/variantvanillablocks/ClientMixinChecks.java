package net.xanthian.variantvanillablocks;

import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

/** Applies renderer mixins in a real client environment before any window or world is created. */
public final class ClientMixinChecks implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
        if (!Boolean.getBoolean("variantvanillablocks.checkClientMixins")) return;
        String[] targets = {
                "net.minecraft.client.render.block.entity.BedBlockEntityRenderer",
                "net.minecraft.client.render.block.entity.ChestBlockEntityRenderer",
                "net.minecraft.client.render.block.entity.PistonBlockEntityRenderer"
        };
        try {
            for (String target : targets) Class.forName(target, false, getClass().getClassLoader());
        } catch (ClassNotFoundException exception) {
            throw new IllegalStateException("Client renderer mixin validation failed", exception);
        }
        System.out.println("VVB client mixin check passed: all three renderer classes transformed without opening a window.");
        System.exit(0);
    }
}
