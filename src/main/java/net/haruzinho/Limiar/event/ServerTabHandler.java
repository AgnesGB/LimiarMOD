package net.haruzinho.Limiar.event;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = "limiarsmp", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.DEDICATED_SERVER)
public class ServerTabHandler {

    private static long lastUpdate = 0;
    private static final long UPDATE_INTERVAL = 20;

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        MinecraftServer server = event.getServer();
        if (server == null) return;

        long currentTime = System.currentTimeMillis();
        if (currentTime - lastUpdate < UPDATE_INTERVAL * 50) return;

        lastUpdate = currentTime;

        List<ServerPlayer> players = new ArrayList<>(server.getPlayerList().getPlayers());

        StringBuilder header = new StringBuilder();
        StringBuilder footer = new StringBuilder();

        // === HEADER (Topo) ===
        header.append("§8§m======================================").append("\n");
        header.append("§3§lBem Vindos ao Limiar§f").append("\n");
        header.append("§9Na imensidão de gelo...").append("\n");

        // === FOOTER (Base) ===
        footer.append("\n");
        footer.append("§9Ninguém ouvirá seus gritos.").append("\n");
        footer.append("§8§m======================================");

        Component headerComponent = Component.literal(header.toString());
        Component footerComponent = Component.literal(footer.toString());

        // Enviar o packet para todos os jogadores
        ClientboundTabListPacket packet = new ClientboundTabListPacket(headerComponent, footerComponent);
        for (ServerPlayer player : players) {
            player.connection.send(packet);
        }
    }
}






