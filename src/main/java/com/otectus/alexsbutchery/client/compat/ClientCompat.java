package com.otectus.alexsbutchery.client.compat;

import com.otectus.alexsbutchery.AlexsButchery;
import com.otectus.alexsbutchery.client.compat.jei.AlexsButcheryJeiPlugin;
import com.otectus.alexsbutchery.compat.CompatView;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;

/**
 * Client follow-up of the server's {@link CompatView}: JEI's Butchering tab is replaced with the new view, and the
 * creative tabs are rebuilt the next time the inventory opens (they hide our items no creature yields here).
 */
@EventBusSubscriber(modid = AlexsButchery.MOD_ID, value = Dist.CLIENT)
public final class ClientCompat {
    @Nullable private static final Field CACHED_PARAMETERS = resolveCachedParameters();

    public static void onReceived(@Nullable CompatView view) {
        if (ModList.get().isLoaded("jei")) AlexsButcheryJeiPlugin.refresh();
        invalidateCreativeTabs();
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        if (CompatView.received() == null) return;
        CompatView.setReceived(null);
        onReceived(null);
    }

    /** Vanilla rebuilds tab contents only when its cached display parameters change; forget them. */
    private static void invalidateCreativeTabs() {
        if (CACHED_PARAMETERS == null) return;
        try {
            CACHED_PARAMETERS.set(null, null);
        } catch (ReflectiveOperationException | RuntimeException e) {
            AlexsButchery.LOGGER.debug("Could not reset the creative tab cache; tabs refresh on the next world", e);
        }
    }

    @Nullable
    private static Field resolveCachedParameters() {
        try {
            Field f = CreativeModeTabs.class.getDeclaredField("CACHED_PARAMETERS");
            f.setAccessible(true);
            return f;
        } catch (ReflectiveOperationException | RuntimeException e) {
            AlexsButchery.LOGGER.debug("CreativeModeTabs.CACHED_PARAMETERS not found", e);
            return null;
        }
    }

    private ClientCompat() {}
}
