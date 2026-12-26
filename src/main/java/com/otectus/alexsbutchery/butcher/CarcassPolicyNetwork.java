package com.otectus.alexsbutchery.butcher;

import com.otectus.alexsbutchery.AlexsButchery;
import com.otectus.alexsbutchery.def.DeathSpawnMode;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** Sends the server's frozen world-load policy after NeoForge's SERVER-config handshake. */
@EventBusSubscriber(modid = AlexsButchery.MOD_ID)
public final class CarcassPolicyNetwork {
    private static final String VERSION = "1";
    private static final int MAX_SPECIES = 256;

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(VERSION).optional();
        registrar.playToClient(Sync.TYPE, Sync.STREAM_CODEC, Sync::handle);
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, new Sync(CarcassPolicy.current().snapshot()));
        }
    }

    public record Sync(CarcassPolicy.Snapshot snapshot) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(AlexsButchery.id("carcass_policy"));
        public static final StreamCodec<FriendlyByteBuf, Sync> STREAM_CODEC = StreamCodec.ofMember(Sync::write, Sync::read);

        @Override
        public Type<Sync> type() {
            return TYPE;
        }

        void write(FriendlyByteBuf buf) {
            buf.writeVarInt(snapshot.deathModes().size());
            snapshot.deathModes().forEach((id, mode) -> {
                buf.writeResourceLocation(id);
                buf.writeEnum(mode);
            });
            buf.writeVarInt(snapshot.groundBleeding().size());
            snapshot.groundBleeding().forEach(buf::writeResourceLocation);
        }

        static Sync read(FriendlyByteBuf buf) {
            int modes = boundedCount(buf);
            Map<ResourceLocation, DeathSpawnMode> deathModes = new LinkedHashMap<>();
            for (int i = 0; i < modes; i++) deathModes.put(buf.readResourceLocation(), buf.readEnum(DeathSpawnMode.class));
            int grounds = boundedCount(buf);
            Set<ResourceLocation> groundBleeding = new LinkedHashSet<>();
            for (int i = 0; i < grounds; i++) groundBleeding.add(buf.readResourceLocation());
            return new Sync(new CarcassPolicy.Snapshot(deathModes, groundBleeding));
        }

        void handle(IPayloadContext context) {
            context.enqueueWork(() -> CarcassPolicy.acceptSnapshot(snapshot));
        }

        private static int boundedCount(FriendlyByteBuf buf) {
            int count = buf.readVarInt();
            if (count < 0 || count > MAX_SPECIES) throw new IllegalArgumentException("Invalid carcass policy species count " + count);
            return count;
        }
    }

    private CarcassPolicyNetwork() {}
}
