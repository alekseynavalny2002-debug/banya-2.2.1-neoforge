package ru.banya;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.DistExecutor;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class Network {
    private Network() {}

    public record Heat(int temperature, boolean danger) implements CustomPacketPayload {
        public static final Type<Heat> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(Banya.MODID, "heat"));
        public static final StreamCodec<ByteBuf, Heat> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Heat::temperature,
                ByteBufCodecs.BOOL, Heat::danger,
                Heat::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(Network::registerPayloads);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(Heat.TYPE, Heat.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                                () -> () -> ClientHeat.update(payload.temperature(), payload.danger()))));
    }

    public static void sendHeat(ServerPlayer player, int temperature, boolean danger) {
        PacketDistributor.sendToPlayer(player, new Heat(temperature, danger));
    }
}
