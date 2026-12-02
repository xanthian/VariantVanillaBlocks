package net.xanthian.variantvanillablocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.CartographyTableScreen;
import net.minecraft.client.gui.screen.ingame.CrafterScreen;
import net.minecraft.client.gui.screen.ingame.CraftingScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.LoomScreen;
import net.minecraft.client.gui.screen.ingame.SmokerScreen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Fits wood-specific inventory titles within the GUI margins, including translated and custom names.
 * Moves text before reducing its scale, preserving the single-line header space above the slots.
 *
 * @see HandledScreen
 */
@Mixin(HandledScreen.class)
public class HandledScreenMixin {
    @Shadow protected int backgroundWidth;

    @WrapOperation(method = "drawForeground", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIIZ)I"))
    private int variantvanillablocks$fitTitle(DrawContext context, TextRenderer renderer, Text text,
                                             int x, int y, int color, boolean shadow, Operation<Integer> original) {
        var screen = (HandledScreen<?>) (Object) this;
        if (text != screen.getTitle() || !(screen instanceof SmokerScreen || screen instanceof CrafterScreen
                || screen instanceof CraftingScreen || screen instanceof CartographyTableScreen || screen instanceof LoomScreen)) {
            return original.call(context, renderer, text, x, y, color, shadow);
        }
        int width = renderer.getWidth(text);
        int available = Math.max(1, backgroundWidth - 16);
        float scale = width > available ? (float) available / width : 1.0F;
        // Unlike Math.clamp, this remains valid if another mod makes the GUI narrower than the margins.
        int left = Math.max(8, Math.min(x, backgroundWidth - 8 - Math.min(width, available)));
        if (scale == 1.0F) return original.call(context, renderer, text, left, y, color, shadow);
        var matrices = context.getMatrices();
        matrices.push();
        try {
            matrices.translate(left, y, 0);
            matrices.scale(scale, scale, 1.0F);
            return original.call(context, renderer, text, 0, 0, color, shadow);
        } finally {
            matrices.pop();
        }
    }
}
