package com.otectus.alexsbutchery.test;

import com.google.gson.JsonParser;
import com.otectus.alexsbutchery.AlexsButchery;
import com.otectus.alexsbutchery.compat.CompatPolicy;
import com.otectus.alexsbutchery.compat.RecipePolicy;
import com.otectus.alexsbutchery.def.CompatDefs;
import com.otectus.alexsbutchery.def.ItemDefs;
import com.otectus.alexsbutchery.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static com.otectus.alexsbutchery.test.CompatTestSupport.AD;
import static com.otectus.alexsbutchery.test.CompatTestSupport.AMD;
import static com.otectus.alexsbutchery.test.CompatTestSupport.ad;
import static com.otectus.alexsbutchery.test.CompatTestSupport.amd;
import static com.otectus.alexsbutchery.test.CompatTestSupport.fd;
import static com.otectus.alexsbutchery.test.CompatTestSupport.item;
import static com.otectus.alexsbutchery.test.CompatTestSupport.key;
import static com.otectus.alexsbutchery.test.CompatTestSupport.state;

/** The recipes around the awarded ingredients: conversions, the dual-addon conflict policy and real cooking chains. */
@GameTestHolder(AlexsButchery.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CompatRecipeTests {
    private static final ResourceLocation CUTTING = ResourceLocation.parse("farmersdelight:cutting");

    @GameTest(template = "empty")
    public static void conversionsFollowThePolicy(GameTestHelper h) {
        RecipeManager recipes = h.getLevel().getRecipeManager();
        CompatPolicy policy = state(h).policy();
        for (CompatDefs.Equivalence e : CompatDefs.equivalences()) {
            ResourceLocation id = CompatDefs.equivalenceRecipe(e);
            boolean expected = ModList.get().isLoaded(e.provider()) && policy.preferExternal() && policy.enabled(e.provider());
            Optional<RecipeHolder<?>> holder = recipes.byKey(id);
            h.assertTrue(holder.isPresent() == expected, id + " present=" + holder.isPresent() + ", expected " + expected);
            if (holder.isEmpty()) continue;
            Recipe<?> recipe = holder.get().value();
            List<Ingredient> ingredients = recipe.getIngredients().stream().filter(i -> !i.isEmpty()).toList();
            h.assertTrue(ingredients.size() == 1 && ingredients.get(0).test(new ItemStack(ModItems.simple(e.ours()).get())), id + " takes our " + e.ours());
            ItemStack result = recipe.getResultItem(h.getLevel().registryAccess());
            h.assertTrue(result.getCount() == 1 && key(result.getItem()).equals(e.theirs().toString()), id + " gives one " + e.theirs());
            boolean cooked = ItemDefs.byId(e.ours()).kind() == ItemDefs.Kind.COOKED_MEAT;
            h.assertTrue(cooked == e.theirs().getPath().startsWith("cooked_"), id + ": raw to raw, cooked to cooked");
        }
        if (amd() && policy.preferExternal()) {
            h.assertTrue(recipes.byKey(AlexsButchery.id("compat/alexsmobsdelight/raw_bear_meat")).isPresent(), "old bear meat has a route into the addon's bear recipes");
        }
        RecipePolicy.Plan nativeMode = RecipePolicy.plan(clean(h), h.getLevel().registryAccess(), policy.withPreferExternal(false));
        h.assertTrue(nativeMode.recipes().stream().noneMatch(r -> CompatDefs.providerOfEquivalenceRecipe(r.id()) != null), "native mode has no conversions");
        for (RecipeHolder<?> holder : recipes.getRecipes()) {
            Recipe<?> r = holder.value();
            Item out = r.getResultItem(h.getLevel().registryAccess()).getItem();
            if (!key(out).startsWith(AlexsButchery.MOD_ID + ":")) continue;
            for (Ingredient ingredient : r.getIngredients()) for (ItemStack in : ingredient.getItems()) {
                String ns = BuiltInRegistries.ITEM.getKey(in.getItem()).getNamespace();
                h.assertTrue(!ns.equals(AMD) && !ns.equals(AD), holder.id() + " must not turn " + key(in.getItem()) + " back into " + key(out));
            }
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void conversionsSkipStacksWithItemData(GameTestHelper h) {
        int checked = 0;
        for (CompatDefs.Equivalence e : CompatDefs.equivalences()) {
            Optional<RecipeHolder<?>> holder = h.getLevel().getRecipeManager().byKey(CompatDefs.equivalenceRecipe(e));
            if (holder.isEmpty()) continue;
            Ingredient ingredient = holder.get().value().getIngredients().stream().filter(i -> !i.isEmpty()).findFirst().orElseThrow();
            ItemStack plain = new ItemStack(ModItems.simple(e.ours()).get());
            ItemStack tagged = plain.copy();
            TestSupport.setCustomTag(tagged, t -> t.putString("CustomData", "kept"));
            h.assertTrue(ingredient.test(plain), e.ours() + ": a plain stack converts");
            h.assertTrue(!ingredient.test(tagged), e.ours() + ": a stack with item data does not");
            checked++;
        }
        h.assertTrue((checked > 0) == (amd() || ad()) || !state(h).policy().preferExternal(), "conversions checked: " + checked);
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void sharedInputsHaveOneOwner(GameTestHelper h) {
        RecipePolicy.Result result = state(h).recipes();
        CompatPolicy policy = state(h).policy();
        boolean both = amd() && ad();
        for (RecipePolicy.Conflict conflict : RecipePolicy.KNOWN) {
            RecipePolicy.Outcome outcome = result.outcome(conflict.name());
            h.assertTrue(outcome != null, conflict.name() + " has an outcome");
            if (!both) {
                h.assertTrue(outcome.status() == RecipePolicy.Status.NOT_PRESENT, conflict.name() + " needs both addons: " + outcome);
                continue;
            }
            String owner = policy.resolveConflicts() ? policy.providerPriority().stream().filter(p -> p.equals(AMD) || p.equals(AD)).findFirst().orElse(null) : null;
            checkOwner(h, h.getLevel().getRecipeManager().getRecipes(), conflict, owner, "server order");
            RecipePolicy.Plan reversed = RecipePolicy.plan(clean(h), h.getLevel().registryAccess(), policy.withPriority(List.of(AD, AMD)).withResolveConflicts(true));
            checkOwner(h, reversed.recipes(), conflict, AD, "reversed order");
            RecipePolicy.Plan off = RecipePolicy.plan(clean(h), h.getLevel().registryAccess(), policy.withResolveConflicts(false));
            checkOwner(h, off.recipes(), conflict, null, "resolution off");
            h.assertTrue(off.result().outcome(conflict.name()).status() == RecipePolicy.Status.REPORTED, "unresolved conflicts are reported");
        }
        h.succeed();
    }

    private static void checkOwner(GameTestHelper h, Collection<RecipeHolder<?>> recipes, RecipePolicy.Conflict conflict, @Nullable String owner, String label) {
        Set<ResourceLocation> types = new HashSet<>();
        for (RecipePolicy.KnownRecipe known : conflict.recipes()) types.add(known.type());
        Item input = item(conflict.input().toString());
        for (ResourceLocation type : types) {
            List<RecipeHolder<?>> matching = new ArrayList<>();
            for (RecipeHolder<?> r : recipes) {
                if (type.equals(BuiltInRegistries.RECIPE_TYPE.getKey(r.value().getType())) && takesOnly(r.value(), input)) matching.add(r);
            }
            if (owner == null) {
                h.assertTrue(matching.size() == 2, label + ": " + conflict.name() + " keeps both " + type + " recipes, got " + ids(matching));
                continue;
            }
            h.assertTrue(matching.size() == 1, label + ": " + conflict.name() + " has one " + type + " recipe, got " + ids(matching));
            String result = key(matching.get(0).value().getResultItem(h.getLevel().registryAccess()).getItem());
            h.assertTrue(result.startsWith(owner + ":"), label + ": " + conflict.name() + " owned by " + owner + ", gives " + result);
        }
        if (owner == null) return;
        for (RecipePolicy.KnownRecipe known : conflict.recipes()) {
            if (known.provider().equals(owner)) continue;
            boolean reachable = recipes.stream().anyMatch(r -> key(r.value().getResultItem(h.getLevel().registryAccess()).getItem()).equals(known.result().toString()));
            h.assertTrue(reachable, label + ": " + known.result() + " stays reachable");
        }
    }

    @GameTest(template = "empty")
    public static void packRewrittenRecipesAreKept(GameTestHelper h) {
        if (!(amd() && ad())) {
            h.succeed();
            return;
        }
        List<RecipeHolder<?>> clean = new ArrayList<>(clean(h));
        ResourceLocation id = ResourceLocation.parse("alexsdelight:cutting/kangaroo_shank");
        clean.removeIf(r -> r.id().equals(id));
        RecipeHolder<?> rewritten = RecipePolicy.parseJson(id, JsonParser.parseString(
                "{\"type\":\"farmersdelight:cutting\",\"ingredients\":[{\"item\":\"alexsmobs:kangaroo_meat\"}],"
                        + "\"tool\":{\"tag\":\"c:tools/knife\"},\"result\":[{\"item\":{\"id\":\"alexsdelight:kangaroo_shank\",\"count\":3}}]}"
        ).getAsJsonObject(), h.getLevel().registryAccess());
        h.assertTrue(rewritten != null, "rewritten cutting recipe parsed");
        clean.add(rewritten);
        RecipePolicy.Plan plan = RecipePolicy.plan(clean, h.getLevel().registryAccess(), state(h).policy().withPriority(List.of(AMD, AD)));
        h.assertTrue(plan.recipes().stream().anyMatch(r -> r.id().equals(id)), "the rewritten recipe is kept");
        RecipePolicy.Outcome outcome = plan.result().outcome("kangaroo_meat_cutting");
        h.assertTrue(outcome.keptReplaced().contains(id), "and reported: " + outcome);
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void noRecipeLoops(GameTestHelper h) {
        var access = h.getLevel().registryAccess();
        Map<Item, Set<Item>> edges = new HashMap<>();
        for (RecipeHolder<?> holder : h.getLevel().getRecipeManager().getRecipes()) {
            Recipe<?> r = holder.value();
            List<Ingredient> ingredients = r.getIngredients().stream().filter(i -> !i.isEmpty()).toList();
            if (ingredients.size() != 1 || ingredients.get(0).getItems().length > 8) continue;
            for (ItemStack in : ingredients.get(0).getItems()) edges.computeIfAbsent(in.getItem(), k -> new HashSet<>()).add(r.getResultItem(access).getItem());
        }
        int checked = 0;
        for (RecipeHolder<?> holder : h.getLevel().getRecipeManager().getRecipes()) {
            String path = holder.id().getPath();
            if (!holder.id().getNamespace().equals(AlexsButchery.MOD_ID) || !(path.startsWith("compat/") || path.startsWith("compat_conflict/"))) continue;
            Recipe<?> r = holder.value();
            Item from = r.getIngredients().get(0).getItems()[0].getItem();
            Item to = r.getResultItem(access).getItem();
            h.assertTrue(r.getResultItem(access).getCount() == 1, holder.id() + " is 1:1");
            Deque<Item> queue = new ArrayDeque<>(List.of(to));
            Set<Item> seen = new HashSet<>(queue);
            while (!queue.isEmpty()) {
                Item next = queue.poll();
                h.assertTrue(next != from, holder.id() + " loops back from " + key(to) + " to " + key(from));
                for (Item n : edges.getOrDefault(next, Set.of())) if (seen.add(n)) queue.add(n);
            }
            checked++;
        }
        h.assertTrue((checked > 0) == (amd() || ad()), "conversions or alternates exist with an addon installed: " + checked);
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void awardedIngredientsWorkInRecipes(GameTestHelper h) {
        expectCooks(h, "alexsbutchery:raw_bear_meat", "alexsbutchery:cooked_bear_meat");
        expectCooks(h, "alexsbutchery:raw_reptile_meat", "alexsbutchery:cooked_reptile_meat");
        h.assertTrue(cutting(h, "alexsbutchery:raw_bear_meat").isPresent() == fd(), "Farmer's Delight cuts native bear meat only when installed");
        if (amd()) {
            expectCooks(h, "alexsmobsdelight:raw_bear_meat", "alexsmobsdelight:cooked_bear_meat");
            expectCut(h, "alexsmobsdelight:raw_bear_meat", "alexsmobsdelight:raw_bear_meat_slice");
            expectInRecipe(h, "alexsmobsdelight:cooking/canned_bear_meat", "alexsmobsdelight:raw_bear_meat");
            expectInRecipe(h, "alexsmobsdelight:honey_glazed_bear_meat_with_salmon", "alexsmobsdelight:cooked_bear_meat");
            expectCooks(h, "alexsmobsdelight:raw_crocodile_meat", "alexsmobsdelight:cooked_crocodile_meat");
            expectInRecipe(h, "alexsmobsdelight:crocodile_barbecue_stick", "alexsmobsdelight:cooked_crocodile_meat");
            expectInRecipe(h, "alexsmobsdelight:cooking/crocodile_stewed_with_catfish", "alexsmobsdelight:raw_crocodile_meat");
            for (String part : List.of("alexsmobsdelight:raw_crocodile_claw", "alexsmobsdelight:raw_crocodile_meat", "alexsmobsdelight:raw_crocodile_tail",
                    "alexsmobs:crocodile_chestplate")) expectInRecipe(h, "alexsmobsdelight:raw_whole_crocodile", part);
            expectCut(h, "alexsmobsdelight:raw_crocodile_claw", "alexsmobsdelight:raw_crocodile_meat");
            expectCooks(h, "alexsmobsdelight:raw_bison_meat", "alexsmobsdelight:cooked_bison_meat");
            expectCut(h, "alexsmobsdelight:raw_bison_meat", "alexsmobsdelight:raw_bison_meat_cubes");
            expectInRecipe(h, "alexsmobsdelight:bison_tartare", "alexsmobsdelight:raw_bison_meat_cubes");
            for (String colour : List.of("green", "red", "lime", "white"))
                expectCooks(h, "alexsmobsdelight:mantis_shrimp_tail_" + colour, "alexsmobsdelight:cooked_mantis_shrimp_tail");
            expectCooks(h, "alexsmobsdelight:raw_bunfungus_leg", "alexsmobsdelight:cooked_bunfungus_leg");
            expectInRecipe(h, "alexsmobsdelight:cooking/spores_bunfungus_leg_pasta", "alexsmobsdelight:raw_bunfungus_leg");
            expectCooks(h, "alexsmobsdelight:raw_emu", "alexsmobsdelight:cooked_emu");
            expectCut(h, "alexsmobsdelight:raw_emu", "alexsmobsdelight:raw_emu_leg");
        }
        if (ad()) {
            expectCooks(h, "alexsdelight:raw_bison", "alexsdelight:cooked_bison");
            expectCut(h, "alexsdelight:raw_bison", "alexsdelight:bison_mince");
            expectCooks(h, "alexsdelight:bison_mince", "alexsdelight:bison_patty");
            expectInRecipe(h, "alexsdelight:bison_burger", "alexsdelight:bison_patty");
            expectCut(h, "alexsdelight:raw_bunfungus", "alexsdelight:raw_bunfungus_drumstick");
            expectInRecipe(h, "alexsdelight:bunfungus_sandwich", "alexsdelight:cooked_bunfungus");
            if (amd()) expectInRecipe(h, "alexsdelight:bunfungus_sandwich", "alexsmobsdelight:cooked_bunfungus_leg");
        }
        if (amd() || ad()) {
            for (String whole : List.of("alexsmobs:kangaroo_meat", "alexsmobs:moose_ribs", "alexsmobs:raw_catfish")) {
                h.assertTrue(cutting(h, whole).isPresent(), whole + " can be cut on the cutting board");
            }
            if (ad()) expectInRecipe(h, "alexsdelight:cooking/kangaroo_stew", "alexsmobs:cooked_kangaroo_meat");
            if (amd()) expectInRecipe(h, "alexsmobsdelight:cooking/catfish_stew", "alexsmobs:raw_catfish");
        }
        h.succeed();
    }

    private static List<RecipeHolder<?>> clean(GameTestHelper h) {
        List<RecipeHolder<?>> clean = RecipePolicy.clean(h.getLevel().getRecipeManager());
        return clean.isEmpty() ? List.copyOf(h.getLevel().getRecipeManager().getRecipes()) : clean;
    }

    private static boolean takesOnly(Recipe<?> recipe, Item input) {
        List<Ingredient> ingredients = recipe.getIngredients().stream().filter(i -> !i.isEmpty()).toList();
        if (ingredients.size() != 1) return false;
        ItemStack[] items = ingredients.get(0).getItems();
        return items.length == 1 && items[0].is(input);
    }

    private static List<ResourceLocation> ids(List<RecipeHolder<?>> recipes) {
        return recipes.stream().map(RecipeHolder::id).toList();
    }

    private static void expectCooks(GameTestHelper h, String raw, String cooked) {
        var level = h.getLevel();
        for (RecipeType<?> type : List.of(RecipeType.SMELTING, RecipeType.SMOKING, RecipeType.CAMPFIRE_COOKING)) {
            @SuppressWarnings("unchecked")
            RecipeType<AbstractCookingRecipe> t = (RecipeType<AbstractCookingRecipe>) type;
            var recipe = level.getRecipeManager().getRecipeFor(t, new SingleRecipeInput(new ItemStack(item(raw))), level);
            h.assertTrue(recipe.isPresent() && key(recipe.get().value().getResultItem(level.registryAccess()).getItem()).equals(cooked),
                    raw + " " + BuiltInRegistries.RECIPE_TYPE.getKey(type) + " gives " + cooked + ", got "
                            + recipe.map(r -> key(r.value().getResultItem(level.registryAccess()).getItem())));
        }
    }

    private static Optional<RecipeHolder<?>> cutting(GameTestHelper h, String input) {
        Item item = item(input);
        for (RecipeHolder<?> r : h.getLevel().getRecipeManager().getRecipes()) {
            if (CUTTING.equals(BuiltInRegistries.RECIPE_TYPE.getKey(r.value().getType()))
                    && r.value().getIngredients().stream().anyMatch(i -> i.test(new ItemStack(item)))) return Optional.of(r);
        }
        return Optional.empty();
    }

    private static void expectCut(GameTestHelper h, String input, String result) {
        Optional<RecipeHolder<?>> recipe = cutting(h, input);
        h.assertTrue(recipe.isPresent(), input + " has a cutting board recipe");
        h.assertTrue(key(recipe.get().value().getResultItem(h.getLevel().registryAccess()).getItem()).equals(result), input + " cuts into " + result);
    }

    private static void expectInRecipe(GameTestHelper h, String recipeId, String ingredient) {
        Optional<RecipeHolder<?>> recipe = h.getLevel().getRecipeManager().byKey(ResourceLocation.parse(recipeId));
        h.assertTrue(recipe.isPresent(), recipeId + " is loaded");
        ItemStack stack = new ItemStack(item(ingredient));
        h.assertTrue(recipe.get().value().getIngredients().stream().anyMatch(i -> i.test(stack)), recipeId + " accepts " + ingredient);
    }
}
