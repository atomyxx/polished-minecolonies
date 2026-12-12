package dev.afana.minecoloniesbeauty.network;

import java.util.*;
import java.util.function.*;
import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class PayloadGroup {
    public enum Flow { CLIENT, SERVER }
    private static final List<PayloadGroup> groups = new ArrayList<>();
    private final Map<Class<?>, Message<?>> messages = new LinkedHashMap<>();
    private final ResourceLocation name;
    private final String version;

    public PayloadGroup(ResourceLocation name, String version) {
        this.name = name;
        this.version = version;
        groups.add(this);
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        for (var group : groups) {
            var registrar = event.registrar(group.version).optional();
            group.messages.values().forEach(m -> m.register(registrar));
        }
    }

    public boolean isRemotePresent(Connection connection) {
        return !messages.isEmpty() && messages.values().stream()
            .allMatch(m -> NetworkRegistry.hasChannel(connection, ConnectionProtocol.PLAY, m.type.id()));
    }

    public <T> Message<T> messageBuilder(Class<T> key, int id, Flow flow) {
        return new Message<>(key, name.withSuffix("/" + id), flow);
    }

    private record Packet<T>(CustomPacketPayload.Type<Packet<T>> type, T value) implements CustomPacketPayload {}

    public void send(ServerPlayer player, Object value) {
        PacketDistributor.sendToPlayer(player, messages.get(value.getClass()).wrap(value));
    }

    public void sendToServer(Object value) {
        PacketDistributor.sendToServer(messages.get(value.getClass()).wrap(value));
    }

    public final class Message<T> {
        private final Class<T> key;
        private final CustomPacketPayload.Type<Packet<T>> type;
        private final Flow flow;
        private BiConsumer<T, RegistryFriendlyByteBuf> write;
        private Function<RegistryFriendlyByteBuf, T> read;
        private BiConsumer<T, IPayloadContext> handle;
        private Message(Class<T> key, ResourceLocation id, Flow flow) {
            this.key = key;
            this.type = new CustomPacketPayload.Type<>(id);
            this.flow = flow;
        }
        public Message<T> encoder(BiConsumer<T, RegistryFriendlyByteBuf> fn) { write = fn; return this; }
        public Message<T> decoder(Function<RegistryFriendlyByteBuf, T> fn) { read = fn; return this; }
        public Message<T> consumerMainThread(BiConsumer<T, IPayloadContext> fn) { handle = fn; return this; }
        public void add() {
            if (messages.putIfAbsent(key, this) != null) throw new IllegalStateException(key.getName());
        }
        private Packet<T> wrap(Object value) { return new Packet<>(type, key.cast(value)); }
        private void register(PayloadRegistrar registrar) {
            StreamCodec<RegistryFriendlyByteBuf, Packet<T>> codec = StreamCodec.of(
                (buf, packet) -> write.accept(packet.value(), buf), buf -> wrap(read.apply(buf)));
            if (flow == Flow.SERVER) registrar.playToServer(type, codec, (p, ctx) -> handle.accept(p.value(), ctx));
            else registrar.playToClient(type, codec, (p, ctx) -> handle.accept(p.value(), ctx));
        }
    }
}
