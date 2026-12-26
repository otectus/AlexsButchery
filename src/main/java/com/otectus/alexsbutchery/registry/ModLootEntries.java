package com.otectus.alexsbutchery.registry;

import com.otectus.alexsbutchery.AlexsButchery;
import com.otectus.alexsbutchery.butcher.CopyCarcassDataFunction;
import com.otectus.alexsbutchery.butcher.MobDataCondition;
import com.otectus.alexsbutchery.compat.CompatYieldEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The {@code alexsbutchery:compat_yield} loot entry, {@code mob_data} condition, and {@code copy_carcass_data} function. */
public final class ModLootEntries {
    public static final DeferredRegister<LootPoolEntryType> ENTRIES =
            DeferredRegister.create(Registries.LOOT_POOL_ENTRY_TYPE, AlexsButchery.MOD_ID);

    public static final DeferredHolder<LootPoolEntryType, LootPoolEntryType> COMPAT_YIELD =
            ENTRIES.register("compat_yield", () -> new LootPoolEntryType(CompatYieldEntry.CODEC));

    public static final DeferredRegister<LootItemConditionType> CONDITIONS =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, AlexsButchery.MOD_ID);

    public static final DeferredHolder<LootItemConditionType, LootItemConditionType> MOB_DATA =
            CONDITIONS.register("mob_data", () -> new LootItemConditionType(MobDataCondition.CODEC));

    public static final DeferredRegister<LootItemFunctionType<?>> FUNCTIONS =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, AlexsButchery.MOD_ID);

    public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<CopyCarcassDataFunction>> COPY_CARCASS_DATA =
            FUNCTIONS.register("copy_carcass_data", () -> new LootItemFunctionType<>(CopyCarcassDataFunction.CODEC));

    private ModLootEntries() {}
}
