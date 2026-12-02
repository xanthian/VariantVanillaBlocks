package net.xanthian.variantvanillablocks.mixin;

import net.minecraft.item.*;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.recipe.ShapedRecipe;
import net.minecraft.registry.*;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.xanthian.variantvanillablocks.utils.WoodRecipeResults;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Resolves matching wood variants from vanilla shaped recipe results, independently of recipe order.
 * Mixed wood ingredients retain the vanilla result; replacements preserve count and components.
 *
 * @see ShapedRecipe
 */
@Mixin(ShapedRecipe.class)
public class ShapedRecipeMixin {
    @ModifyReturnValue(method = "craft(Lnet/minecraft/recipe/input/CraftingRecipeInput;Lnet/minecraft/registry/RegistryWrapper$WrapperLookup;)Lnet/minecraft/item/ItemStack;", at = @At("RETURN"))
    private ItemStack woodResult(ItemStack result, CraftingRecipeInput input, RegistryWrapper.WrapperLookup lookup) {
        return WoodRecipeResults.resolve(input, result);
    }
}
