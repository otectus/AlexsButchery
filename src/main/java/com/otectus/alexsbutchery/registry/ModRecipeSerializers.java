package com.otectus.alexsbutchery.registry;

import com.otectus.alexsbutchery.AlexsButchery;
import com.otectus.alexsbutchery.recipe.RugRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, AlexsButchery.MOD_ID);

    /** Shaped pelt-rug recipes that keep the head's appearance ({@link RugRecipe}). */
    public static final DeferredHolder<RecipeSerializer<?>, RugRecipe.Serializer> RUG =
            SERIALIZERS.register("rug", RugRecipe.Serializer::new);

    private ModRecipeSerializers() {}
}
