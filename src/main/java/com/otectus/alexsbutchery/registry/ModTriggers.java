package com.otectus.alexsbutchery.registry;

import com.otectus.alexsbutchery.AlexsButchery;
import com.otectus.alexsbutchery.advancement.ButcheringTrigger;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModTriggers {
    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
            DeferredRegister.create(Registries.TRIGGER_TYPE, AlexsButchery.MOD_ID);

    public static final DeferredHolder<CriterionTrigger<?>, ButcheringTrigger> BUTCHERING =
            TRIGGERS.register("butchering", () -> ButcheringTrigger.INSTANCE);

    private ModTriggers() {}
}
