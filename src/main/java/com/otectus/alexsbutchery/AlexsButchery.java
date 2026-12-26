package com.otectus.alexsbutchery;

import com.mojang.logging.LogUtils;
import com.otectus.alexsbutchery.butcher.CarcassPolicyNetwork;
import com.otectus.alexsbutchery.compat.ButcheryHooks;
import com.otectus.alexsbutchery.compat.CompatNetwork;
import com.otectus.alexsbutchery.config.ClientConfig;
import com.otectus.alexsbutchery.config.ServerConfig;
import com.otectus.alexsbutchery.registry.ModBlockEntities;
import com.otectus.alexsbutchery.registry.ModBlocks;
import com.otectus.alexsbutchery.registry.ModItems;
import com.otectus.alexsbutchery.registry.ModLootEntries;
import com.otectus.alexsbutchery.registry.ModRecipeSerializers;
import com.otectus.alexsbutchery.registry.ModTriggers;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

@Mod(AlexsButchery.MOD_ID)
public class AlexsButchery {
    public static final String MOD_ID = "alexsbutchery";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AlexsButchery(IEventBus modBus, ModContainer container) {
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModLootEntries.ENTRIES.register(modBus);
        ModLootEntries.CONDITIONS.register(modBus);
        ModLootEntries.FUNCTIONS.register(modBus);
        ModRecipeSerializers.SERIALIZERS.register(modBus);
        ModTriggers.TRIGGERS.register(modBus);

        modBus.addListener(AlexsButchery::commonSetup);
        modBus.addListener(CompatNetwork::register);
        modBus.addListener(CarcassPolicyNetwork::register);

        container.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        ButcheryHooks.resolveOptionalConfig();
        ButcheryHooks.verifyTaxidermyBridge();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
