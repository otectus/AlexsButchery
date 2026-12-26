package com.otectus.alexsbutchery.butcher;

import com.otectus.alexsbutchery.AlexsButchery;
import com.otectus.alexsbutchery.config.ServerConfig;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** Keeps the immutable policy aligned with NeoForge's per-world, server-to-client synchronized SERVER config. */
@EventBusSubscriber(modid = AlexsButchery.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class CarcassPolicyEvents {
    @SubscribeEvent
    public static void onConfigLoading(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == ServerConfig.SPEC) CarcassPolicy.reloadFromConfig();
    }

    @SubscribeEvent
    public static void onConfigReloading(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() != ServerConfig.SPEC) return;
        if (ServerLifecycleHooks.getCurrentServer() == null && !CarcassPolicy.hasAuthoritativeSnapshot()) CarcassPolicy.reloadFromConfig();
        else AlexsButchery.LOGGER.warn("Carcass policy config changed; worldRestart settings keep the running world's policy until restart");
    }

    @SubscribeEvent
    public static void onConfigUnloading(ModConfigEvent.Unloading event) {
        if (event.getConfig().getSpec() == ServerConfig.SPEC) CarcassPolicy.reset();
    }

    private CarcassPolicyEvents() {}
}
