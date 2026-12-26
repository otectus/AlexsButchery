package com.otectus.alexsbutchery.compat;

import com.otectus.alexsbutchery.AlexsButchery;
import com.otectus.alexsbutchery.compat.CompatState.Diagnostic;
import com.otectus.alexsbutchery.compat.CompatState.Severity;
import com.otectus.alexsbutchery.compat.profile.ProfileLoader;
import com.otectus.alexsbutchery.compat.profile.ProfileSet;
import com.otectus.alexsbutchery.config.ServerConfig;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The compatibility rules' lifecycle on a server.
 */
@EventBusSubscriber(modid = AlexsButchery.MOD_ID)
public final class CompatEvents {
    @Nullable private static MinecraftServer server;
    private static CompatPolicy policy = CompatPolicy.DEFAULTS;
    @Nullable private static ProfileSet lastValid;
    private static boolean started;

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new ProfileLoader(event.getServerResources()));
    }

    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        server = event.getServer();
        policy = CompatPolicy.fromConfig();
        lastValid = null;
        started = false;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onServerStarting(ServerStartingEvent event) {
        if (event.getServer() != server) return;
        rebuild(event.getServer(), "start");
        started = true;
    }

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        if (event.getUpdateCause() != TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD || !started) return;
        MinecraftServer current = ServerLifecycleHooks.getCurrentServer();
        if (current != null && current == server) rebuild(current, "reload");
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        CompatState.clear(event.getServer());
        if (event.getServer() == server) {
            server = null;
            lastValid = null;
            started = false;
        }
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        CompatState state = CompatState.get(event.getPlayerList().getServer());
        if (state == null) return;
        event.getRelevantPlayers().forEach(player -> CompatNetwork.send(player, state.view()));
    }

    public static CompatPolicy policy() {
        return policy;
    }

    public static CompatState rebuild(MinecraftServer server, String cause) {
        return rebuild(server, ProfileLoader.loaded(server.getServerResources().managers()), cause);
    }

    public static CompatState rebuild(MinecraftServer server, @Nullable ProfileSet loaded, String cause) {
        List<Diagnostic> carried = new ArrayList<>();
        ProfileSet use;
        boolean degraded = false;
        if (loaded == null) {
            carried.add(new Diagnostic(Severity.ERROR, "profiles", "the profile reload listener did not run for these resources"));
            use = lastValid != null ? lastValid : ProfileSet.EMPTY;
            degraded = lastValid == null;
        } else if (loaded.malformed()) {
            for (String error : loaded.errors()) carried.add(new Diagnostic(Severity.ERROR, "profiles", error));
            if (lastValid != null) {
                use = lastValid;
                carried.add(new Diagnostic(Severity.ERROR, "profiles", "this reload's profile files were rejected; the previous rules stay in force"));
            } else {
                use = ProfileSet.EMPTY;
                degraded = true;
            }
        } else {
            use = loaded;
            lastValid = loaded;
        }
        RecipePolicy.Result recipes = RecipePolicy.apply(server.getRecipeManager(), server.registryAccess(), policy);
        CompatState state = CompatResolver.build(server, use, policy, recipes, carried, degraded);
        CompatState.publish(server, state);
        report(state, cause);
        return state;
    }

    private static void report(CompatState state, String cause) {
        StringBuilder providers = new StringBuilder();
        for (CompatState.ProviderStatus p : state.providers().values()) {
            if (providers.length() > 0) providers.append(", ");
            providers.append(p.provider()).append(' ');
            if (!p.installed()) providers.append("not installed");
            else if (!p.enabled()) providers.append(p.version()).append(" disabled");
            else providers.append(p.version()).append(" (").append(p.activeProfiles()).append(" active profiles)");
        }
        long conflicts = state.recipes().outcomes().stream().filter(o -> o.status() != RecipePolicy.Status.NOT_PRESENT).count();
        AlexsButchery.LOGGER.info("Compatibility rules ({}): {}; {} profile files, {} errors, {} warnings; {} recipe conflicts; {}; view {}",
                cause, providers, state.profiles().files(), state.count(Severity.ERROR), state.count(Severity.WARNING), conflicts,
                state.policy().describe(), state.view().digest());
        for (Diagnostic d : state.diagnostics()) {
            if (d.severity() == Severity.ERROR) AlexsButchery.LOGGER.error("Compatibility: {}", d);
            else if (d.severity() == Severity.WARNING) AlexsButchery.LOGGER.warn("Compatibility: {}", d);
        }
        if (ServerConfig.DEBUG_LOGGING.get()) {
            int lines = 0;
            for (Map.Entry<CompatState.Key, CompatState.Resolution> e : state.resolutions().entrySet()) {
                if (++lines > 400) break;
                AlexsButchery.LOGGER.info("Compatibility rule {} -> {}", e.getKey(), describe(e.getValue()));
            }
        }
    }

    static String describe(CompatState.Resolution resolution) {
        List<String> links = new ArrayList<>();
        for (CompatState.Choice c : resolution.chain()) {
            if (c instanceof CompatState.Provided p) links.add(p.provider() + "(" + p.profile() + (p.conditional() ? ", by " + p.spec().variants().nbt() : "") + ")");
            else links.add("native");
        }
        return String.join(" > ", links);
    }

    @EventBusSubscriber(modid = AlexsButchery.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
    public static final class ConfigWatch {
        @SubscribeEvent
        public static void onConfigReloading(ModConfigEvent.Reloading event) {
            if (event.getConfig().getSpec() != ServerConfig.SPEC || server == null) return;
            CompatPolicy edited = CompatPolicy.fromConfig();
            if (!edited.equals(policy)) AlexsButchery.LOGGER.warn("Compatibility settings changed to {}; they take effect when the server restarts "
                    + "(running with {})", edited.describe(), policy.describe());
        }

        private ConfigWatch() {}
    }

    private CompatEvents() {}
}
