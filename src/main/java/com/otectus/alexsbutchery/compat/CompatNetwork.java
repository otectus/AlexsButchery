package com.otectus.alexsbutchery.compat;

import com.otectus.alexsbutchery.AlexsButchery;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** The server-to-client payload that carries the {@link CompatView}. */
public final class CompatNetwork {
    /** 2: outputs name their product group and mark what only carcasses no variant matched get (0.2.1+). */
    private static final String VERSION = "2";

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(VERSION).optional();
        registrar.playToClient(Sync.TYPE, Sync.STREAM_CODEC, Sync::handle);
    }

    public static void send(ServerPlayer player, CompatView view) {
        PacketDistributor.sendToPlayer(player, new Sync(view));
    }

    /** The server's current view, replacing whatever the client held. */
    public record Sync(CompatView view) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(AlexsButchery.id("compat"));
        public static final StreamCodec<FriendlyByteBuf, Sync> STREAM_CODEC = StreamCodec.ofMember(Sync::write, Sync::read);

        @Override
        public Type<Sync> type() {
            return TYPE;
        }

        void write(FriendlyByteBuf buf) {
            view.write(buf);
        }

        static Sync read(FriendlyByteBuf buf) {
            return new Sync(CompatView.read(buf));
        }

        void handle(IPayloadContext context) {
            context.enqueueWork(() -> CompatView.setReceived(view));
        }
    }

    private CompatNetwork() {}
}
