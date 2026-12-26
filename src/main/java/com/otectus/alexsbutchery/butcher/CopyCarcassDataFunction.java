package com.otectus.alexsbutchery.butcher;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.otectus.alexsbutchery.block.entity.CarcassBlockEntity;
import com.otectus.alexsbutchery.registry.ModBlockEntities;
import com.otectus.alexsbutchery.registry.ModLootEntries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;
import java.util.Set;

/**
 * {@code {"function": "alexsbutchery:copy_carcass_data", "process": false|true}}: copies bounded carcass appearance
 * (and, when {@code process} is true, active bleeding/acid progress) from the context {@link CarcassBlockEntity} into
 * the dropped stack's canonical 1.21.1 {@code minecraft:block_entity_data} component.
 */
public final class CopyCarcassDataFunction extends LootItemConditionalFunction {
    public static final MapCodec<CopyCarcassDataFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            commonFields(instance).and(
                    Codec.BOOL.optionalFieldOf("process", false).forGetter(CopyCarcassDataFunction::includeProcess)
            ).apply(instance, CopyCarcassDataFunction::new));

    private final boolean includeProcess;

    private CopyCarcassDataFunction(List<LootItemCondition> conditions, boolean includeProcess) {
        super(conditions);
        this.includeProcess = includeProcess;
    }

    public boolean includeProcess() {
        return includeProcess;
    }

    public static LootItemConditionalFunction.Builder<?> mobDataOnly() {
        return simpleBuilder(conditions -> new CopyCarcassDataFunction(conditions, false));
    }

    public static LootItemConditionalFunction.Builder<?> mobDataAndProcess() {
        return simpleBuilder(conditions -> new CopyCarcassDataFunction(conditions, true));
    }

    @Override
    public LootItemFunctionType<CopyCarcassDataFunction> getType() {
        return ModLootEntries.COPY_CARCASS_DATA.get();
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.BLOCK_ENTITY);
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        if (!(context.getParamOrNull(LootContextParams.BLOCK_ENTITY) instanceof CarcassBlockEntity carcass)) {
            return stack;
        }
        CompoundTag out = new CompoundTag();
        if (includeProcess) {
            PortableCarcass.save(carcass, out);
        } else if (!carcass.mobData().isEmpty()) {
            out.put(PortableCarcass.MOB_DATA, carcass.mobData().copy());
        }
        if (!out.isEmpty()) {
            BlockItem.setBlockEntityData(stack, ModBlockEntities.CARCASS.get(), out);
        }
        return stack;
    }
}
