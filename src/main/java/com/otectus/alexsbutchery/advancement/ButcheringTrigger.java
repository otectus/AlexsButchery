package com.otectus.alexsbutchery.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.otectus.alexsbutchery.AlexsButchery;
import com.otectus.alexsbutchery.def.DeathSpawnMode;
import com.otectus.alexsbutchery.def.MobDef;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Optional;

/**
 * Criterion {@code alexsbutchery:butchering}: a player did one butchering action to one of our creatures. Every
 * field is optional, so packs can write their own advancements against it:
 * <pre>{"trigger": "alexsbutchery:butchering", "conditions": {"action": "cut_3", "mob": "void_worm", "floor": true}}</pre>
 */
public final class ButcheringTrigger extends SimpleCriterionTrigger<ButcheringTrigger.Instance> {
    public static final ResourceLocation ID = AlexsButchery.id("butchering");
    public static final ButcheringTrigger INSTANCE = new ButcheringTrigger();

    /** What the player did; the serialized name is the action's lower-case name. */
    public enum Action {
        KILL, HANG, BLEED, HEAD, SKIN, PLUCK, CUT_1, CUT_2, CUT_3, ACID;

        public static final Codec<Action> CODEC = Codec.STRING.comapFlatMap(Action::parseResult, Action::id);

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        private static DataResult<Action> parseResult(String id) {
            for (Action a : values()) if (a.id().equals(id)) return DataResult.success(a);
            return DataResult.error(() -> "Unknown butchering action " + id);
        }
    }

    private ButcheringTrigger() {}

    @Override
    public Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public void trigger(ServerPlayer player, MobDef def, Action action) {
        trigger(player, instance -> instance.matches(def, action));
    }

    public record Instance(Optional<ContextAwarePredicate> player, Optional<Action> action, Optional<String> mob,
                           Optional<Boolean> floor) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<Instance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
                Action.CODEC.optionalFieldOf("action").forGetter(Instance::action),
                Codec.STRING.optionalFieldOf("mob").forGetter(Instance::mob),
                Codec.BOOL.optionalFieldOf("floor").forGetter(Instance::floor)
        ).apply(instance, Instance::new));

        public static Criterion<Instance> of(@Nullable Action action, @Nullable String mob, @Nullable Boolean floor) {
            return INSTANCE.createCriterion(new Instance(Optional.empty(), Optional.ofNullable(action),
                    Optional.ofNullable(mob), Optional.ofNullable(floor)));
        }

        boolean matches(MobDef def, Action done) {
            // The legacy "floor" criterion describes the species table, not a mutable per-world representation override.
            return (action.isEmpty() || action.get() == done)
                    && (mob.isEmpty() || mob.get().equals(def.id()))
                    && (floor.isEmpty() || floor.get() == (def.deathSpawnMode() == DeathSpawnMode.PLACED_BLOCK));
        }
    }
}
