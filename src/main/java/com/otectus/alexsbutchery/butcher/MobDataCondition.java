package com.otectus.alexsbutchery.butcher;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.otectus.alexsbutchery.block.entity.CarcassBlockEntity;
import com.otectus.alexsbutchery.registry.ModLootEntries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

/**
 * {@code {"condition": "alexsbutchery:mob_data", "key": "Tusked", "unless": false}}: passes unless the carcass's mob
 * snapshot records the boolean {@code key} as {@code unless}. A stage yields an anatomical part only from a creature that
 * had it (an elephant's tusks, a moose's antlers); a carcass whose snapshot does not record it (one saved before the
 * snapshot kept it, or made by a command) yields it as before, at the stage's own chance.
 */
public record MobDataCondition(String key, boolean unless) implements LootItemCondition {
    public static final MapCodec<MobDataCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("key").forGetter(MobDataCondition::key),
            Codec.BOOL.fieldOf("unless").forGetter(MobDataCondition::unless)
    ).apply(instance, MobDataCondition::new));

    public static LootItemCondition.Builder unless(String key, boolean value) {
        return () -> new MobDataCondition(key, value);
    }

    @Override
    public LootItemConditionType getType() {
        return ModLootEntries.MOB_DATA.get();
    }

    @Override
    public boolean test(LootContext context) {
        CompoundTag data = context.getParamOrNull(LootContextParams.BLOCK_ENTITY) instanceof CarcassBlockEntity carcass ? carcass.mobData() : null;
        if (data == null || !data.contains(key, Tag.TAG_ANY_NUMERIC)) return true;
        return data.getBoolean(key) != unless;
    }
}
