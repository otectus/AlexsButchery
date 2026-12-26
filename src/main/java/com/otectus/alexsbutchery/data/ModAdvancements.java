package com.otectus.alexsbutchery.data;

import com.otectus.alexsbutchery.AlexsButchery;
import com.otectus.alexsbutchery.advancement.ButcheringTrigger;
import com.otectus.alexsbutchery.advancement.ButcheringTrigger.Action;
import com.otectus.alexsbutchery.def.MobDefs;
import com.otectus.alexsbutchery.registry.ModItems;
import com.otectus.alexsbutchery.registry.ModTags;
import net.mcreator.butchery.init.ButcheryModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Our advancements, hung under Butchery's own tree ({@code butchery:butcher}) so they show in its tab.
 */
final class ModAdvancements implements AdvancementProvider.AdvancementGenerator {
    private static final Map<String, String[]> TEXT = new LinkedHashMap<>();

    static {
        text("wild_game", "Wild Game", "Kill one of Alex's Mobs creatures with a cleaver to get its carcass");
        text("where_it_lies", "Where It Lies", "Bleed a placed-at-death carcass right where it fell");
        text("birds_of_a_feather", "Birds of a Feather", "Pluck a bird's carcass with a skinning knife");
        text("big_game_hunter", "Big Game Hunter", "Mount the head of an Alex's Mobs creature at the taxidermy table");
        text("bare_bones", "Bare Bones", "Pour a bottle of sulfuric acid on a whole carcass and wait for its skeleton");
        text("ties_the_room_together", "Really Ties the Room Together", "Lay down a pelt rug");
        text("worm_food", "Worm Food", "Butcher a Void Worm down to its last cut");
    }

    private static void text(String id, String title, String description) {
        TEXT.put(id, new String[]{title, description});
    }

    static void lang(BiConsumer<String, String> out) {
        TEXT.forEach((id, text) -> {
            out.accept(key(id, "title"), text[0]);
            out.accept(key(id, "description"), text[1]);
        });
    }

    private static String key(String id, String part) {
        return "advancements." + AlexsButchery.MOD_ID + "." + id + "." + part;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> out, ExistingFileHelper helper) {
        AdvancementHolder butcher = Advancement.Builder.advancement()
                .build(ResourceLocation.fromNamespaceAndPath("butchery", "butcher"));
        var kangaroo = ModItems.of(MobDefs.byId("kangaroo"));
        var elephant = ModItems.of(MobDefs.byId("elephant"));

        AdvancementHolder wildGame = save(out, "wild_game", butcher, kangaroo.carcass().get(), AdvancementType.TASK,
                ButcheringTrigger.Instance.of(Action.KILL, null, null));
        AdvancementHolder whereItLies = save(out, "where_it_lies", wildGame, elephant.carcass().get(), AdvancementType.TASK,
                ButcheringTrigger.Instance.of(Action.BLEED, null, true));
        save(out, "birds_of_a_feather", wildGame, ModItems.of(MobDefs.byId("roadrunner")).carcass().get(), AdvancementType.TASK,
                ButcheringTrigger.Instance.of(Action.PLUCK, null, null));
        AdvancementHolder bigGame = save(out, "big_game_hunter", wildGame, ModItems.of(MobDefs.byId("rhinoceros")).mount().get(), AdvancementType.GOAL,
                InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(ModTags.Items.HEAD_MOUNTS).build()));
        save(out, "bare_bones", wildGame, ButcheryModItems.BOTTLE_OF_SULFURIC_ACID.get(), AdvancementType.TASK,
                ButcheringTrigger.Instance.of(Action.ACID, null, null));
        save(out, "ties_the_room_together", bigGame, ModItems.of(MobDefs.byId("tiger")).rug().get(), AdvancementType.TASK,
                ItemUsedOnLocationTrigger.TriggerInstance.placedBlock(LocationCheck.checkLocation(LocationPredicate.Builder.location()
                        .setBlock(BlockPredicate.Builder.block().of(ModTags.Blocks.RUGS)))));
        save(out, "worm_food", whereItLies, ModItems.of(MobDefs.byId("void_worm")).carcass().get(), AdvancementType.CHALLENGE,
                ButcheringTrigger.Instance.of(Action.CUT_3, "void_worm", null));
    }

    private static AdvancementHolder save(Consumer<AdvancementHolder> out, String id, AdvancementHolder parent,
                                          ItemLike icon, AdvancementType frame, Criterion<?> criterion) {
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(icon, Component.translatable(key(id, "title")), Component.translatable(key(id, "description")), null, frame,
                        true, true, false)
                .addCriterion(id, criterion)
                .save(out, AlexsButchery.id(id).toString());
    }
}
