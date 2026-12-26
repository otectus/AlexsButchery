package com.otectus.alexsbutchery.data;

import com.otectus.alexsbutchery.butcher.MobDataCondition;
import com.otectus.alexsbutchery.compat.CompatYieldEntry;
import com.otectus.alexsbutchery.def.Drop;
import com.otectus.alexsbutchery.def.MobDef;
import com.otectus.alexsbutchery.def.MobDefs;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

/**
 * The butchering stage tables, {@code alexsbutchery:carcass/<mob>/<stage>}, one pool per drop as in Butchery's own
 * cut tables.
 */
final class CarcassStageLoot implements LootTableSubProvider {

    CarcassStageLoot(HolderLookup.Provider registries) {}

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> out) {
        for (MobDef def : MobDefs.all()) {
            for (Map.Entry<String, List<Drop>> stage : def.drops().entrySet()) {
                LootTable.Builder table = LootTable.lootTable();
                Set<String> groups = new HashSet<>();
                for (Drop drop : stage.getValue()) {
                    if (drop.group() == null) {
                        table.withPool(pool(def, stage.getKey(), drop));
                    } else if (groups.add(drop.group())) {
                        ResourceLocation fallback = def.nativeGroupTable(stage.getKey(), drop.group());
                        table.withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                                .add(CompatYieldEntry.yield(def.entity(), drop.group(), stage.getKey(), fallback)));
                        LootTable.Builder group = LootTable.lootTable();
                        for (Drop member : def.groupDrops(stage.getKey(), drop.group())) group.withPool(pool(def, stage.getKey(), member));
                        out.accept(ResourceKey.create(Registries.LOOT_TABLE, fallback), group);
                    }
                }
                out.accept(ResourceKey.create(Registries.LOOT_TABLE, def.stageTable(stage.getKey())), table);
            }
        }
    }

    private static LootPool.Builder pool(MobDef def, String stage, Drop drop) {
        if (!BuiltInRegistries.ITEM.containsKey(drop.item())) {
            throw new IllegalStateException(def.id() + "/" + stage + ": unknown item " + drop.item());
        }
        Item item = BuiltInRegistries.ITEM.get(drop.item());
        if (item == null || item == Items.AIR) {
            throw new IllegalStateException(def.id() + "/" + stage + ": unknown item " + drop.item());
        }
        LootItem.Builder<?> entry = LootItem.lootTableItem(item);
        entry.apply(drop.min() == drop.max() ? SetItemCountFunction.setCount(ConstantValue.exactly(drop.min()))
                : SetItemCountFunction.setCount(UniformGenerator.between(drop.min(), drop.max())));
        if (drop.item().equals(def.headId())) entry.apply(ModBlockLoot.copyMobData());
        LootPool.Builder pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(entry);
        if (drop.chance() < 1F) pool.when(LootItemRandomChanceCondition.randomChance(drop.chance()));
        if (drop.needs() != null) pool.when(MobDataCondition.unless(drop.needs(), false));
        return pool;
    }
}
