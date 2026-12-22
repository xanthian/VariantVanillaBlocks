package net.xanthian.variantvanillablocks.mixin;

import net.mehvahdjukaar.every_compat.api.CompatModule;
import net.xanthian.variantvanillablocks.compat.EveryCompatSupport;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Stops Every Compat adding its own module for us, so ours is used. Skipped when Every Compat is missing or changes. */
@Pseudo
@Mixin(targets = "net.mehvahdjukaar.every_compat.EveryCompat", remap = false)
public abstract class EveryCompatMixin {

    @Inject(method = "addModule", at = @At("HEAD"), cancellable = true, require = 0)
    private static void variantvanillablocks$skipBuiltIn(CompatModule module, CallbackInfo ci) {
        if (module.getClass().getName().equals(EveryCompatSupport.BUILT_IN_CLASS)) {
            EveryCompatSupport.builtInSkipped = true;
            ci.cancel();
        }
    }
}