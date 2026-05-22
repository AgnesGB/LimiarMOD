package net.haruzinho.Limiar.network;

import net.haruzinho.Limiar.LimiarMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Gerenciador de mensagens de rede do mod
 */
public class ModMessages {
    private static SimpleChannel INSTANCE;
    private static int packetId = 0;

    public static void register() {
        SimpleChannel net = NetworkRegistry.ChannelBuilder
                .named(ResourceLocation.fromNamespaceAndPath(LimiarMod.MOD_ID, "messages"))
                .networkProtocolVersion(() -> "1.0")
                .clientAcceptedVersions(a -> true)
                .serverAcceptedVersions(a -> true)
                .simpleChannel();

        INSTANCE = net;

        net.messageBuilder(ProfessionSyncPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(ProfessionSyncPacket::new)
                .encoder(ProfessionSyncPacket::toBytes)
                .consumerMainThread(ProfessionSyncPacket::handle)
                .add();
    }

    public static void sendToPlayer(ProfessionSyncPacket message, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
}





