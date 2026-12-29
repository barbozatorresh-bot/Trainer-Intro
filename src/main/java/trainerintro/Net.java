package trainerintro;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Sincronización: el servidor guarda la elección de cada jugador y la reparte. */
public class Net implements ModInitializer {
    /** Cliente -> servidor: mi animación (-1 = aleatoria). */
    public record Select(int anim) implements CustomPayload {
        public static final CustomPayload.Id<Select> ID =
            new CustomPayload.Id<>(Identifier.of("cobblemontrainerintro", "select"));
        public static final PacketCodec<RegistryByteBuf, Select> CODEC =
            PacketCodec.tuple(PacketCodecs.VAR_INT, Select::anim, Select::new);

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    /** Servidor -> cliente: la animación de un jugador. */
    public record Sync(UUID player, int anim) implements CustomPayload {
        public static final CustomPayload.Id<Sync> ID =
            new CustomPayload.Id<>(Identifier.of("cobblemontrainerintro", "sync"));
        public static final PacketCodec<RegistryByteBuf, Sync> CODEC =
            PacketCodec.tuple(Uuids.PACKET_CODEC, Sync::player, PacketCodecs.VAR_INT, Sync::anim, Sync::new);

        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
    }

    private final Map<UUID, Integer> choices = new ConcurrentHashMap<>();

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(Select.ID, Select.CODEC);
        PayloadTypeRegistry.playS2C().register(Sync.ID, Sync.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(Select.ID, (payload, context) -> {
            UUID from = context.player().getUuid();
            choices.put(from, payload.anim());
            for (ServerPlayerEntity p : context.player().getServer().getPlayerManager().getPlayerList()) {
                if (ServerPlayNetworking.canSend(p, Sync.ID)) {
                    ServerPlayNetworking.send(p, new Sync(from, payload.anim()));
                }
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (ServerPlayNetworking.canSend(handler.player, Sync.ID)) {
                choices.forEach((id, anim) -> ServerPlayNetworking.send(handler.player, new Sync(id, anim)));
            }
        });
    }
}
