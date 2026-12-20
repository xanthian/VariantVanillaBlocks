package net.xanthian.variantvanillablocks.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CartographyTableScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.LoomScreen;
import net.minecraft.client.gui.screens.inventory.SmokerScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Keeps long wood titles inside the window: moved left first, then shrunk if still too wide. */
@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin {

    @Shadow
    protected int imageWidth;

    @WrapOperation(method = "renderLabels", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)I"))
    private int variantvanillablocks$fitTitle(GuiGraphics graphics, Font font, Component text, int x, int y, int colour,
                                              boolean shadow, Operation<Integer> original) {
        Screen screen = (Screen) (Object) this;
        if (text != screen.getTitle() || !(screen instanceof SmokerScreen || screen instanceof CraftingScreen
                || screen instanceof CartographyTableScreen || screen instanceof LoomScreen)) {
            return original.call(graphics, font, text, x, y, colour, shadow);
        }
        int width = font.width(text);
        int available = Math.max(1, imageWidth - 16);
        int left = Math.max(8, Math.min(x, imageWidth - 8 - Math.min(width, available)));
        if (width <= available) return original.call(graphics, font, text, left, y, colour, shadow);
        float scale = (float) available / width;
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(left, y, 0);
            graphics.pose().scale(scale, scale, 1.0F);
            return original.call(graphics, font, text, 0, 0, colour, shadow);
        } finally {
            graphics.pose().popPose();
        }
    }
}
