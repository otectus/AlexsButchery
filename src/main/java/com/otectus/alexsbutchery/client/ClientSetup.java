package com.otectus.alexsbutchery.client;

import com.otectus.alexsbutchery.AlexsButchery;
import com.otectus.alexsbutchery.block.RugBlock;
import com.otectus.alexsbutchery.client.compat.ClientCompat;
import com.otectus.alexsbutchery.client.gui.FloorHintOverlay;
import com.otectus.alexsbutchery.client.pose.PoseProfiles;
import com.otectus.alexsbutchery.client.render.CarcassModels;
import com.otectus.alexsbutchery.client.render.CarcassRenderer;
import com.otectus.alexsbutchery.client.render.MobItemClientExtensions;
import com.otectus.alexsbutchery.client.render.SkinRackRenderer;
import com.otectus.alexsbutchery.compat.CompatView;
import com.otectus.alexsbutchery.def.MobDef;
import com.otectus.alexsbutchery.item.TrophyData;
import com.otectus.alexsbutchery.registry.ModBlockEntities;
import com.otectus.alexsbutchery.registry.ModItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import java.util.ArrayList;
import java.util.List;

/** Client-only mod entrypoint and mod-bus registration; never loaded on a dedicated server. */
@Mod(value = AlexsButchery.MOD_ID, dist = Dist.CLIENT)
public final class ClientSetup {

    public ClientSetup(IEventBus modBus) {
        modBus.addListener(ClientSetup::onClientSetup);
        modBus.addListener(ClientSetup::onRegisterRenderers);
        modBus.addListener(ClientSetup::onRegisterReloadListeners);
        modBus.addListener(ClientSetup::onRegisterGuiLayers);
        modBus.addListener(ClientSetup::onRegisterClientExtensions);
        CompatView.setClientListener(ClientCompat::onReceived);
        CarcassModels.init();
    }

    /** A rug item made from a white tiger's head shows the white pelt (item model override {@code coat_variant}). */
    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (ModItems.Entries e : ModItems.all()) {
                if (e.rug() == null || e.def().rugCoat() == null) continue;
                MobDef def = e.def();
                ItemProperties.register(e.rug().get(), AlexsButchery.id("coat_variant"),
                        (stack, level, entity, seed) -> RugBlock.coat(def, TrophyData.appearance(stack)) ? 1F : 0F);
            }
        });
    }

    private static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        List<Item> mobItems = new ArrayList<>();
        for (ModItems.Entries e : ModItems.all()) {
            mobItems.add(e.carcass().get());
            if (e.drained() != null) mobItems.add(e.drained().get());
            if (e.head() != null) mobItems.add(e.head().get());
            if (e.mount() != null) mobItems.add(e.mount().get());
            if (e.skeleton() != null) mobItems.add(e.skeleton().get());
        }
        event.registerItem(MobItemClientExtensions.INSTANCE, mobItems.toArray(Item[]::new));
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.CARCASS.get(), CarcassRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SKIN_RACK.get(), SkinRackRenderer::new);
    }

    private static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(PoseProfiles.INSTANCE);
    }

    private static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(AlexsButchery.id("carcass_hint"), new FloorHintOverlay());
    }
}
