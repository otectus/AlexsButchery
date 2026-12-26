package com.otectus.alexsbutchery.compat;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.otectus.alexsbutchery.AlexsButchery;
import com.otectus.alexsbutchery.def.CompatDefs;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.connection.ConnectionType;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Function;

/**
 * The server's recipe adjustments for the supported cooking addons, applied to the loaded recipe manager before the
 * recipe list is sent to players.
 */
public final class RecipePolicy {
    private static final ResourceLocation CUTTING = ResourceLocation.fromNamespaceAndPath("farmersdelight", "cutting");
    private static final ResourceLocation COOKING = ResourceLocation.fromNamespaceAndPath("farmersdelight", "cooking");
    private static final ResourceLocation SMELTING = ResourceLocation.withDefaultNamespace("smelting");
    private static final ResourceLocation SMOKING = ResourceLocation.withDefaultNamespace("smoking");
    private static final ResourceLocation CAMPFIRE = ResourceLocation.withDefaultNamespace("campfire_cooking");

    public record KnownRecipe(String provider, ResourceLocation id, ResourceLocation type, ResourceLocation result, int count) {}

    public record Conflict(String name, ResourceLocation input, List<KnownRecipe> recipes, Alternate alternate) {}

    public enum Alternate {
        CUT_FROM_OWNER_CUT,
        COOKING_POT
    }

    public static final List<Conflict> KNOWN = List.of(
            cutting("kangaroo_meat_cutting", "alexsmobs:kangaroo_meat",
                    "alexsmobsdelight:cutting/raw_kangaroo_meat_slice", "alexsmobsdelight:raw_kangaroo_meat_slice",
                    "alexsdelight:cutting/kangaroo_shank", "alexsdelight:kangaroo_shank"),
            cutting("moose_ribs_cutting", "alexsmobs:moose_ribs",
                    "alexsmobsdelight:cutting/raw_moose_rib_piece", "alexsmobsdelight:raw_moose_rib_piece",
                    "alexsdelight:cutting/loose_moose_rib", "alexsdelight:loose_moose_rib"),
            cutting("catfish_cutting", "alexsmobs:raw_catfish",
                    "alexsmobsdelight:cutting/raw_catfish_slice", "alexsmobsdelight:raw_catfish_slice",
                    "alexsdelight:cutting/raw_catfish_slice", "alexsdelight:raw_catfish_slice"),
            new Conflict("centipede_leg_cooking", ResourceLocation.parse("alexsmobs:centipede_leg"), List.of(
                    known(CompatDefs.AMD, "alexsmobsdelight:smelting/cooked_centipede_leg", SMELTING, "alexsmobsdelight:cooked_centipede_leg", 1),
                    known(CompatDefs.AMD, "alexsmobsdelight:smoking/cooked_centipede_leg", SMOKING, "alexsmobsdelight:cooked_centipede_leg", 1),
                    known(CompatDefs.AMD, "alexsmobsdelight:campfire_cooking/cooked_centipede_leg", CAMPFIRE, "alexsmobsdelight:cooked_centipede_leg", 1),
                    known(CompatDefs.AD, "alexsdelight:smelting/centipede_leg_cook", SMELTING, "alexsdelight:cooked_centipede_leg", 1),
                    known(CompatDefs.AD, "alexsdelight:smelting/centipede_leg_smoke", SMOKING, "alexsdelight:cooked_centipede_leg", 1),
                    known(CompatDefs.AD, "alexsdelight:smelting/centipede_leg_campfire", CAMPFIRE, "alexsdelight:cooked_centipede_leg", 1)),
                    Alternate.COOKING_POT));

    public record Outcome(String conflict, Status status, @Nullable String owner, List<ResourceLocation> removed,
                          List<ResourceLocation> keptReplaced, List<ResourceLocation> alternates, String detail) {}

    public enum Status {
        NOT_PRESENT,
        RESOLVED,
        REPORTED,
        UNRESOLVED
    }

    public record Result(List<Outcome> outcomes, List<ResourceLocation> removedConversions, List<String> errors) {
        public static final Result NONE = new Result(List.of(), List.of(), List.of());

        public Result {
            outcomes = List.copyOf(outcomes);
            removedConversions = List.copyOf(removedConversions);
            errors = List.copyOf(errors);
        }

        @Nullable
        public Outcome outcome(String conflict) {
            for (Outcome o : outcomes) if (o.conflict().equals(conflict)) return o;
            return null;
        }
    }

    private static final Map<RecipeManager, List<RecipeHolder<?>>> CLEAN = new WeakHashMap<>();

    public static synchronized Result apply(RecipeManager manager, RegistryAccess access, CompatPolicy policy) {
        List<RecipeHolder<?>> clean = CLEAN.computeIfAbsent(manager, m -> List.copyOf(m.getRecipes()));
        Plan plan = plan(clean, access, policy);
        Set<ResourceLocation> ids = new HashSet<>();
        for (RecipeHolder<?> recipe : plan.recipes) {
            if (!ids.add(recipe.id())) throw new IllegalStateException("Recipe policy produced two recipes " + recipe.id());
        }
        manager.replaceRecipes(plan.recipes);
        return plan.result;
    }

    public static synchronized List<RecipeHolder<?>> clean(RecipeManager manager) {
        return CLEAN.getOrDefault(manager, List.of());
    }

    public record Plan(List<RecipeHolder<?>> recipes, Result result) {}

    public static Plan plan(Collection<RecipeHolder<?>> clean, RegistryAccess access, CompatPolicy policy) {
        return plan(clean, access, policy, known -> shipped(known, access));
    }

    public static Plan plan(Collection<RecipeHolder<?>> clean, RegistryAccess access, CompatPolicy policy,
                            Function<KnownRecipe, RecipeHolder<?>> references) {
        Map<ResourceLocation, RecipeHolder<?>> current = new LinkedHashMap<>();
        for (RecipeHolder<?> recipe : clean) current.put(recipe.id(), recipe);
        List<Outcome> outcomes = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (Conflict conflict : KNOWN) {
            Map<String, List<KnownRecipe>> present = new LinkedHashMap<>();
            Set<String> loaded = new LinkedHashSet<>();
            List<ResourceLocation> keptReplaced = new ArrayList<>();
            for (KnownRecipe known : conflict.recipes()) {
                RecipeHolder<?> holder = current.get(known.id());
                if (holder == null) continue;
                loaded.add(known.provider());
                if (matches(holder.value(), known, conflict.input(), access, references)) {
                    present.computeIfAbsent(known.provider(), k -> new ArrayList<>()).add(known);
                } else {
                    keptReplaced.add(known.id());
                }
            }
            String replacedNote = keptReplaced.isEmpty() ? "" : "a pack replaced " + keptReplaced + "; left as written";
            if (loaded.size() < 2) {
                outcomes.add(new Outcome(conflict.name(), Status.NOT_PRESENT, null, List.of(), keptReplaced, List.of(), replacedNote));
                continue;
            }
            if (!keptReplaced.isEmpty()) {
                outcomes.add(new Outcome(conflict.name(), Status.REPORTED, null, List.of(), keptReplaced, List.of(),
                        replacedNote + "; the conflict's other recipes are kept too"));
                continue;
            }
            String owner = owner(present.keySet(), policy);
            if (!policy.resolveConflicts() || owner == null) {
                outcomes.add(new Outcome(conflict.name(), Status.REPORTED, null, List.of(), keptReplaced, List.of(), policy.resolveConflicts()
                        ? "no provider order decides between " + present.keySet() : "compat.resolveKnownRecipeConflicts=false; both recipes kept"));
                continue;
            }
            List<ResourceLocation> removed = new ArrayList<>();
            List<ResourceLocation> alternates = new ArrayList<>();
            List<RecipeHolder<?>> additions = new ArrayList<>();
            List<String> notes = new ArrayList<>();
            String problem = null;
            for (Map.Entry<String, List<KnownRecipe>> loser : present.entrySet()) {
                if (loser.getKey().equals(owner)) continue;
                for (KnownRecipe known : loser.getValue()) removed.add(known.id());
                ResourceLocation id = alternateId(conflict, loser.getKey(), present.get(loser.getKey()).get(0));
                RecipeHolder<?> existing = current.get(id);
                if (existing != null) {
                    if (!givesRoute(existing.value(), conflict, present.get(owner).get(0), present.get(loser.getKey()).get(0), access)) {
                        problem = "a pack's recipe " + id + " uses the alternate's id for something else";
                        break;
                    }
                    alternates.add(id);
                    notes.add("the pack's " + id + " already gives the route");
                    continue;
                }
                RecipeHolder<?> alternate = alternate(id, conflict, owner, loser.getKey(), present, current, access);
                if (alternate == null) {
                    problem = "alternate " + id + " could not be built";
                    break;
                }
                additions.add(alternate);
                alternates.add(id);
            }
            if (problem == null) {
                Map<ResourceLocation, RecipeHolder<?>> trial = new LinkedHashMap<>(current);
                removed.forEach(trial::remove);
                for (RecipeHolder<?> alternate : additions) trial.put(alternate.id(), alternate);
                for (RecipeHolder<?> alternate : additions) {
                    Item from = single(alternate.value());
                    Item to = alternate.value().getResultItem(access).getItem();
                    if (from != null && reaches(trial.values(), access, to, from)) {
                        problem = "alternate " + alternate.id() + " would form a loop from " + key(to) + " back to " + key(from);
                        break;
                    }
                }
                if (problem == null) {
                    current = trial;
                    String detail = String.join("; ", notes);
                    if (!replacedNote.isEmpty()) detail = detail.isEmpty() ? replacedNote : detail + "; " + replacedNote;
                    outcomes.add(new Outcome(conflict.name(), Status.RESOLVED, owner, removed, keptReplaced, alternates, detail));
                    continue;
                }
            }
            errors.add(conflict.name() + ": " + problem + "; both recipes kept");
            outcomes.add(new Outcome(conflict.name(), Status.UNRESOLVED, owner, List.of(), keptReplaced, List.of(), problem + "; both recipes kept"));
        }

        List<ResourceLocation> removedConversions = new ArrayList<>();
        for (ResourceLocation id : current.keySet()) {
            String provider = CompatDefs.providerOfEquivalenceRecipe(id);
            if (provider != null && (!policy.preferExternal() || !policy.enabled(provider))) removedConversions.add(id);
        }
        removedConversions.forEach(current::remove);
        return new Plan(new ArrayList<>(current.values()), new Result(outcomes, removedConversions, errors));
    }

    @Nullable
    private static String owner(Collection<String> providers, CompatPolicy policy) {
        for (String provider : policy.providerPriority()) if (providers.contains(provider) && policy.enabled(provider)) return provider;
        List<String> enabled = providers.stream().filter(policy::enabled).toList();
        return enabled.size() == 1 ? enabled.get(0) : null;
    }

    public static ResourceLocation alternateId(Conflict conflict, String loser, KnownRecipe loserRecipe) {
        return AlexsButchery.id("compat_conflict/" + conflict.name() + "/" + loser + "_" + loserRecipe.result().getPath());
    }

    @Nullable
    private static RecipeHolder<?> alternate(ResourceLocation id, Conflict conflict, String owner, String loser,
                                             Map<String, List<KnownRecipe>> present, Map<ResourceLocation, RecipeHolder<?>> byId,
                                             RegistryAccess access) {
        KnownRecipe ownerRecipe = present.get(owner).get(0);
        KnownRecipe loserRecipe = present.get(loser).get(0);
        JsonObject json = new JsonObject();
        JsonArray ingredients = new JsonArray();
        if (conflict.alternate() == Alternate.CUT_FROM_OWNER_CUT) {
            json.addProperty("type", CUTTING.toString());
            ingredients.add(ingredientItem(ownerRecipe.result()));
            json.add("ingredients", ingredients);
            JsonObject tool = new JsonObject();
            tool.addProperty("tag", "c:tools/knife");
            json.add("tool", tool);
            JsonArray result = new JsonArray();
            JsonObject entry = new JsonObject();
            entry.add("item", resultStack(loserRecipe.result(), 1));
            result.add(entry);
            json.add("result", result);
        } else {
            RecipeHolder<?> loserHolder = byId.get(loserRecipe.id());
            float experience = loserHolder != null && loserHolder.value() instanceof AbstractCookingRecipe cooking
                    ? cooking.getExperience() : 0.35F;
            json.addProperty("type", COOKING.toString());
            ingredients.add(ingredientItem(conflict.input()));
            json.add("ingredients", ingredients);
            json.add("result", resultStack(loserRecipe.result(), 1));
            json.addProperty("recipe_book_tab", "meals");
            json.addProperty("experience", experience);
            json.addProperty("cookingtime", 200);
        }
        return parseJson(id, json, access);
    }

    @Nullable
    public static RecipeHolder<?> parseJson(ResourceLocation id, JsonObject json, RegistryAccess access) {
        try {
            Recipe<?> recipe = Recipe.CODEC.parse(access.createSerializationContext(JsonOps.INSTANCE), json)
                    .getOrThrow(IllegalArgumentException::new);
            return new RecipeHolder<>(id, recipe);
        } catch (RuntimeException e) {
            AlexsButchery.LOGGER.debug("Recipe {} could not be parsed", id, e);
            return null;
        }
    }

    private static boolean givesRoute(Recipe<?> recipe, Conflict conflict, KnownRecipe ownerRecipe, KnownRecipe loserRecipe, RegistryAccess access) {
        ResourceLocation type = BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType());
        ResourceLocation input = conflict.alternate() == Alternate.CUT_FROM_OWNER_CUT ? ownerRecipe.result() : conflict.input();
        if (!(conflict.alternate() == Alternate.CUT_FROM_OWNER_CUT ? CUTTING : COOKING).equals(type)) return false;
        Item from = single(recipe);
        return from != null && input.equals(BuiltInRegistries.ITEM.getKey(from))
                && loserRecipe.result().equals(BuiltInRegistries.ITEM.getKey(recipe.getResultItem(access).getItem()));
    }

    static boolean matches(Recipe<?> recipe, KnownRecipe known, ResourceLocation input, RegistryAccess access,
                           Function<KnownRecipe, RecipeHolder<?>> references) {
        ResourceLocation type = BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType());
        if (!known.type().equals(type)) return false;
        List<Ingredient> ingredients = recipe.getIngredients().stream().filter(i -> !i.isEmpty()).toList();
        if (ingredients.size() != 1) return false;
        ItemStack[] items = ingredients.get(0).getItems();
        if (items.length != 1 || !input.equals(BuiltInRegistries.ITEM.getKey(items[0].getItem()))) return false;
        ItemStack result = recipe.getResultItem(access);
        if (!known.result().equals(BuiltInRegistries.ITEM.getKey(result.getItem())) || result.getCount() != known.count()) return false;
        RecipeHolder<?> reference;
        try {
            reference = references.apply(known);
        } catch (RuntimeException e) {
            AlexsButchery.LOGGER.debug("Cannot read the shipped recipe {}", known.id(), e);
            return false;
        }
        return reference != null && sameRecipe(recipe, reference.value(), access);
    }

    static boolean sameRecipe(Recipe<?> a, Recipe<?> b, RegistryAccess access) {
        if (a.getSerializer() != b.getSerializer()) return false;
        byte[] x = network(a, access), y = network(b, access);
        return x != null && y != null && Arrays.equals(x, y);
    }

    @Nullable
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static byte[] network(Recipe<?> recipe, RegistryAccess access) {
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), access, ConnectionType.NEOFORGE);
        try {
            ((RecipeSerializer) recipe.getSerializer()).streamCodec().encode(buf, recipe);
            byte[] out = new byte[buf.readableBytes()];
            buf.readBytes(out);
            return out;
        } catch (RuntimeException e) {
            AlexsButchery.LOGGER.debug("Cannot serialize recipe {}", recipe, e);
            return null;
        } finally {
            buf.release();
        }
    }

    @Nullable
    public static RecipeHolder<?> shipped(KnownRecipe known, RegistryAccess access) {
        JsonObject json = shippedJson(known.provider(), known.id());
        return json == null ? null : parseJson(known.id(), json, access);
    }

    @Nullable
    public static JsonObject shippedJson(String modId, ResourceLocation id) {
        var file = ModList.get().getModFileById(modId);
        if (file == null) return null;
        Path path = file.getFile().findResource("data", id.getNamespace(), "recipe", id.getPath() + ".json");
        if (!Files.isRegularFile(path)) {
            path = file.getFile().findResource("data", id.getNamespace(), "recipes", id.getPath() + ".json");
        }
        if (!Files.isRegularFile(path)) return null;
        try {
            return GsonHelper.parse(Files.readString(path, StandardCharsets.UTF_8));
        } catch (java.io.IOException | RuntimeException e) {
            AlexsButchery.LOGGER.debug("Cannot read {} from {}", id, modId, e);
            return null;
        }
    }

    @Nullable
    private static Item single(Recipe<?> recipe) {
        List<Ingredient> ingredients = recipe.getIngredients().stream().filter(i -> !i.isEmpty()).toList();
        if (ingredients.size() != 1) return null;
        ItemStack[] items = ingredients.get(0).getItems();
        return items.length == 1 ? items[0].getItem() : null;
    }

    private static boolean reaches(Collection<RecipeHolder<?>> recipes, RegistryAccess access, Item from, Item target) {
        Map<Item, Set<Item>> edges = new HashMap<>();
        for (RecipeHolder<?> holder : recipes) {
            Recipe<?> recipe = holder.value();
            List<Ingredient> ingredients = recipe.getIngredients().stream().filter(i -> !i.isEmpty()).toList();
            if (ingredients.size() != 1) continue;
            ItemStack[] items = ingredients.get(0).getItems();
            if (items.length == 0 || items.length > 8) continue;
            Item out = recipe.getResultItem(access).getItem();
            for (ItemStack in : items) edges.computeIfAbsent(in.getItem(), k -> new HashSet<>()).add(out);
        }
        Deque<Item> queue = new ArrayDeque<>(List.of(from));
        Set<Item> seen = new HashSet<>(queue);
        for (int steps = 0; !queue.isEmpty() && steps < 512; steps++) {
            Item item = queue.poll();
            if (item == target) return true;
            for (Item next : edges.getOrDefault(item, Set.of())) if (seen.add(next)) queue.add(next);
        }
        return false;
    }

    private static Conflict cutting(String name, String input, String amdId, String amdResult, String adId, String adResult) {
        return new Conflict(name, ResourceLocation.parse(input), List.of(
                known(CompatDefs.AMD, amdId, CUTTING, amdResult, 2), known(CompatDefs.AD, adId, CUTTING, adResult, 2)), Alternate.CUT_FROM_OWNER_CUT);
    }

    private static KnownRecipe known(String provider, String id, ResourceLocation type, String result, int count) {
        return new KnownRecipe(provider, ResourceLocation.parse(id), type, ResourceLocation.parse(result), count);
    }

    private static JsonObject ingredientItem(ResourceLocation id) {
        JsonObject o = new JsonObject();
        o.addProperty("item", id.toString());
        return o;
    }

    private static JsonObject resultStack(ResourceLocation id, int count) {
        JsonObject o = new JsonObject();
        o.addProperty("id", id.toString());
        o.addProperty("count", count);
        return o;
    }

    private static String key(Item item) {
        return String.valueOf(BuiltInRegistries.ITEM.getKey(item));
    }

    private RecipePolicy() {}
}
