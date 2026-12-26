package com.otectus.alexsbutchery.recipe;

import com.mojang.serialization.MapCodec;
import com.otectus.alexsbutchery.item.TrophyData;
import com.otectus.alexsbutchery.registry.ModItems;
import com.otectus.alexsbutchery.registry.ModRecipeSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

/**
 * A pelt rug: an ordinary shaped recipe (three pelts around the mob's head) whose crafted rug takes the appearance of the
 * head used, so a white tiger's head makes a white tiger rug. Pattern, ingredients, recipe book, JEI, remaining items and
 * network sync are vanilla's; only {@link #assemble} differs, and the displayed result stays the plain rug.
 */
public class RugRecipe extends ShapedRecipe {

    public RugRecipe(ShapedRecipe base) {
        super(base.getGroup(), base.category(), base.pattern, base.getResultItem(RegistryAccess.EMPTY), base.showNotification());
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack rug = super.assemble(input, registries);
        for (int i = 0; i < input.size(); i++) {
            ItemStack slot = input.getItem(i);
            ModItems.Owner owner = ModItems.owner(slot.getItem());
            if (owner != null && owner.kind() == ModItems.Kind.HEAD) return TrophyData.fromHead(rug, slot, ModItems.Kind.RUG);
        }
        return rug;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.RUG.get();
    }

    /** {@code alexsbutchery:rug}: the JSON and network form of {@code minecraft:crafting_shaped}. */
    public static final class Serializer implements RecipeSerializer<RugRecipe> {
        private static final MapCodec<RugRecipe> CODEC = RecipeSerializer.SHAPED_RECIPE.codec().xmap(RugRecipe::new, r -> r);
        private static final StreamCodec<RegistryFriendlyByteBuf, RugRecipe> STREAM_CODEC =
                RecipeSerializer.SHAPED_RECIPE.streamCodec().map(RugRecipe::new, r -> r);

        @Override
        public MapCodec<RugRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, RugRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
