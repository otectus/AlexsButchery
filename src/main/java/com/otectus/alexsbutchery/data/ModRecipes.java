package com.otectus.alexsbutchery.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.otectus.alexsbutchery.AlexsButchery;
import com.otectus.alexsbutchery.compat.ButcheryHooks;
import com.otectus.alexsbutchery.def.CompatDefs;
import com.otectus.alexsbutchery.def.ItemDefs;
import com.otectus.alexsbutchery.def.MobDef;
import com.otectus.alexsbutchery.recipe.RugRecipe;
import com.otectus.alexsbutchery.registry.ModItems;
import net.mcreator.butchery.jei_recipes.TaxidermyRecipe;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.neoforged.neoforge.common.conditions.ICondition;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Cooking for every meat family, Butchery taxidermy (wheat + head + the right empty mount) for every head, pelt rugs,
 * and conditional companion-mod recipes ({@link Conditional}: Immersive Tanning hide mounting, Farmer's Delight cutting
 * board, and one-way conversions of our meats and shells into a cooking addon's equivalents).
 */
final class ModRecipes extends RecipeProvider {

    ModRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput out) {
        for (ItemDefs.ItemDef raw : ItemDefs.meatFamilies()) {
            Item rawItem = ModItems.simple(raw.id()).get();
            Item cooked = ModItems.simple(raw.cookedId()).get();
            String unlock = "has_" + raw.id();
            SimpleCookingRecipeBuilder.smelting(Ingredient.of(rawItem), RecipeCategory.FOOD, cooked, 0.35F, 200)
                    .unlockedBy(unlock, has(rawItem)).save(out, AlexsButchery.id("cooking/" + raw.cookedId() + "_smelting"));
            SimpleCookingRecipeBuilder.smoking(Ingredient.of(rawItem), RecipeCategory.FOOD, cooked, 0.35F, 100)
                    .unlockedBy(unlock, has(rawItem)).save(out, AlexsButchery.id("cooking/" + raw.cookedId() + "_smoking"));
            SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(rawItem), RecipeCategory.FOOD, cooked, 0.35F, 600)
                    .unlockedBy(unlock, has(rawItem)).save(out, AlexsButchery.id("cooking/" + raw.cookedId() + "_campfire"));
        }
        RecipeOutput rugOut = new RecipeOutput() {
            @Override
            public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... conditions) {
                out.accept(id, new RugRecipe((ShapedRecipe) recipe), advancement, conditions);
            }

            @Override
            @SuppressWarnings("removal")
            public Advancement.Builder advancement() {
                return out.advancement();
            }
        };
        for (ModItems.Entries e : ModItems.all()) {
            if (e.rug() == null || e.head() == null) continue;
            Item skin = ModItems.simple(e.def().rug()).get();
            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, e.rug().get())
                    .pattern("aba").pattern(" a ")
                    .define('a', skin).define('b', e.head().get())
                    .unlockedBy("has_" + e.def().rug(), has(skin))
                    .save(rugOut, AlexsButchery.id("rug/" + e.def().id() + "_rug"));
        }
        for (ModItems.Entries e : ModItems.all()) {
            if (e.head() == null || e.mount() == null) continue;
            MobDef def = e.def();
            NonNullList<Ingredient> ingredients = NonNullList.of(Ingredient.EMPTY,
                    Ingredient.of(Items.WHEAT),
                    Ingredient.of(e.head().get()),
                    Ingredient.of(ButcheryHooks.emptyMount(def.mount().butcheryMount)));
            out.accept(AlexsButchery.id("taxidermy/" + def.id() + "_head_mount"),
                    new TaxidermyRecipe(new ItemStack(e.mount().get(), 1), ingredients), null);
        }
    }

    /**
     * Emits conditional recipes targeting optional companion mods whose serializers or items are not loaded during
     * standalone {@code runData}. Uses NeoForge 1.21.1's {@code neoforge:conditions} ({@code neoforge:mod_loaded}),
     * singular {@code data/alexsbutchery/recipe/} paths, and 1.21.1 {@code ItemStack} / {@code DataComponentIngredient}
     * codecs.
     */
    static final class Conditional implements DataProvider {
        private final PackOutput output;

        Conditional(PackOutput output) {
            this.output = output;
        }

        @Override
        public CompletableFuture<?> run(CachedOutput cache) {
            List<CompletableFuture<?>> writes = new ArrayList<>();
            Path root = output.getOutputFolder(PackOutput.Target.DATA_PACK).resolve(AlexsButchery.MOD_ID).resolve("recipe");

            save(cache, writes, root, "immersive_tanning/hide_mounting_small",
                    hideMounting("small", List.of("rattlesnake_skin", "caiman_hide", "raccoon_pelt", "skunk_pelt", "tasmanian_devil_pelt", "platypus_pelt")));
            save(cache, writes, root, "immersive_tanning/hide_mounting_medium",
                    hideMounting("medium", List.of("grizzly_pelt", "gazelle_hide", "gorilla_hide", "tiger_pelt", "snow_leopard_pelt", "maned_wolf_pelt",
                            "anteater_hide", "gelada_pelt", "dropbear_pelt", "froststalker_hide", "tusklin_hide", "endergrade_hide", "anaconda_skin",
                            "komodo_hide", "crocodile_hide", "seal_skin", "shark_skin")));
            save(cache, writes, root, "immersive_tanning/hide_mounting_large",
                    hideMounting("large", List.of("elephant_hide", "rhino_hide", "bison_hide", "moose_hide", "cosmaw_hide", "laviathan_hide",
                            "orca_hide", "whale_hide", "sea_bear_hide")));

            String mince = "farmersdelight:minced_beef";
            String cuts = "farmersdelight:chicken_cuts";
            for (String meat : List.of("venison", "big_cat_meat", "bear_meat", "primate_meat", "bushmeat", "seal_meat", "cosmaw_meat",
                    "endergrade_meat", "straddler_meat", "froststalker_meat")) {
                save(cache, writes, root, "farmersdelight/cutting/raw_" + meat, cutting("raw_" + meat, mince, 2));
            }
            for (String meat : List.of("whale_meat", "elephant_meat", "rhino_meat", "laviathan_meat")) {
                save(cache, writes, root, "farmersdelight/cutting/raw_" + meat, cutting("raw_" + meat, mince, 3));
            }
            for (String meat : List.of("game_bird", "emu_meat", "reptile_meat")) {
                save(cache, writes, root, "farmersdelight/cutting/raw_" + meat, cutting("raw_" + meat, cuts, 2));
            }
            save(cache, writes, root, "farmersdelight/cutting/raw_tusklin_meat", cutting("raw_tusklin_meat", "farmersdelight:bacon", 2));
            save(cache, writes, root, "farmersdelight/cutting/raw_shark_meat", cutting("raw_shark_meat", "farmersdelight:cod_slice", 2));

            for (CompatDefs.Equivalence eq : CompatDefs.equivalences()) {
                ResourceLocation id = CompatDefs.equivalenceRecipe(eq);
                save(cache, writes, root, id.getPath(), conversion(eq));
            }
            return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
        }

        private static void save(CachedOutput cache, List<CompletableFuture<?>> writes, Path root, String relPath, JsonObject json) {
            writes.add(DataProvider.saveStable(cache, json, root.resolve(relPath + ".json")));
        }

        private static JsonArray modLoadedCondition(String modid) {
            JsonArray conditions = new JsonArray();
            JsonObject loaded = new JsonObject();
            loaded.addProperty("type", "neoforge:mod_loaded");
            loaded.addProperty("modid", modid);
            conditions.add(loaded);
            return conditions;
        }

        private static JsonObject cutting(String raw, String result, int count) {
            JsonObject json = new JsonObject();
            json.add("neoforge:conditions", modLoadedCondition("farmersdelight"));
            json.addProperty("type", "farmersdelight:cutting");
            JsonArray ingredients = new JsonArray();
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", AlexsButchery.id(raw).toString());
            ingredients.add(ingredient);
            json.add("ingredients", ingredients);
            JsonObject tool = new JsonObject();
            tool.addProperty("tag", "c:tools/knife");
            json.add("tool", tool);
            JsonArray results = new JsonArray();
            JsonObject entry = new JsonObject();
            JsonObject stack = new JsonObject();
            stack.addProperty("id", result);
            stack.addProperty("count", count);
            entry.add("item", stack);
            results.add(entry);
            json.add("result", results);
            return json;
        }

        private static JsonObject conversion(CompatDefs.Equivalence equivalence) {
            JsonObject json = new JsonObject();
            json.add("neoforge:conditions", modLoadedCondition(equivalence.provider()));
            json.addProperty("type", "minecraft:crafting_shapeless");
            json.addProperty("category", "misc");
            json.addProperty("group", AlexsButchery.MOD_ID + "_compat");
            JsonArray ingredients = new JsonArray();
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("type", "neoforge:components");
            ingredient.addProperty("items", AlexsButchery.id(equivalence.ours()).toString());
            ingredient.add("components", new JsonObject());
            ingredient.addProperty("strict", true);
            ingredients.add(ingredient);
            json.add("ingredients", ingredients);
            JsonObject result = new JsonObject();
            result.addProperty("id", equivalence.theirs().toString());
            result.addProperty("count", 1);
            json.add("result", result);
            return json;
        }

        private static JsonObject hideMounting(String size, List<String> skins) {
            JsonObject json = new JsonObject();
            json.add("neoforge:conditions", modLoadedCondition("immersive_tanning"));
            json.addProperty("type", "immersive_tanning:hide_mounting");
            JsonArray ingredient = new JsonArray();
            for (String skin : skins) {
                JsonObject o = new JsonObject();
                o.addProperty("item", AlexsButchery.id(skin).toString());
                ingredient.add(o);
            }
            json.add("ingredient", ingredient);
            json.addProperty("size", size);
            return json;
        }

        @Override
        public String getName() {
            return "Alex's Butchery conditional companion recipes";
        }
    }
}
