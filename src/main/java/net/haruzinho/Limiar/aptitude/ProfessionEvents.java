package net.haruzinho.Limiar.aptitude;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.haruzinho.Limiar.network.ProfessionSyncPacket;

/**
 * Gerencia eventos relacionados às profissões
 */
@Mod.EventBusSubscriber(modid = "limiarsmp")
public class ProfessionEvents {

    /**
     * Carrega a config na inicialização
     */
    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ProfessionBlockConfig::load);
    }

    /**
     * Carrega a config quando o servidor inicia
     */
    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        ProfessionBlockConfig.reload();
    }

    /**
     * Registra a capability
     */
    @SubscribeEvent
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.register(ProfessionCapability.class);
    }

    /**
     * Anexa a capability aos jogadores
     */
    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            ProfessionCapability.Provider provider = new ProfessionCapability.Provider();
            event.addCapability(ResourceLocation.fromNamespaceAndPath("limiarsmp", "professions"), provider);
        }
    }

    /**
     * Clona os dados quando o jogador morre ou retorna do End
     * Carrega do backup persistente se a capability estiver vazia
     */
    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        ServerPlayer original = (ServerPlayer) event.getOriginal();
        ServerPlayer newPlayer = (ServerPlayer) event.getEntity();

        // Tenta carregar dados do backup persistente
        CompoundTag backupData = original.getPersistentData().getCompound("limiarsmp_professions");

        original.getCapability(ProfessionCapability.INSTANCE).ifPresent(oldCap ->
            newPlayer.getCapability(ProfessionCapability.INSTANCE).ifPresent(newCap -> {
                if (!backupData.isEmpty()) {
                    // Carrega do backup persistente
                    newCap.deserializeNBT(backupData);
                    System.out.println("[PROFESSION] Dados restaurados do backup persistente na morte");
                } else {
                    // Copia da capability anterior
                    newCap.getData().copyFrom(oldCap.getData());
                    System.out.println("[PROFESSION] Dados copiados da capability anterior");
                }
                // Sincroniza com o novo jogador
                newPlayer.server.submit(() -> syncProfessionData(newPlayer));
            })
        );
    }

    /**
     * Sincroniza quando o jogador faz login
     */
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            System.out.println("[PROFESSION] Jogador logou: " + serverPlayer.getName().getString());
            syncProfessionData(serverPlayer);
        }
    }

    /**
     * Sincroniza os dados de profissão para o cliente
     * Restaura do backup persistente se necessário
     */
    private static void syncProfessionData(ServerPlayer player) {
        player.getCapability(ProfessionCapability.INSTANCE).ifPresent(cap -> {
            CompoundTag playerData = player.getPersistentData();

            // Se tem backup persistente, carrega dele
            if (playerData.contains("limiarsmp_professions")) {
                CompoundTag backupData = playerData.getCompound("limiarsmp_professions");
                cap.deserializeNBT(backupData);
                System.out.println("[PROFESSION] Dados carregados do backup persistente");
            }

            // Salva os dados atuais como backup
            CompoundTag profData = cap.serializeNBT();
            playerData.put("limiarsmp_professions", profData);

            // Sincroniza com o cliente
            ProfessionSyncPacket.sendToPlayer(player);
            System.out.println("[PROFESSION] Dados sincronizados para o cliente e salvos como backup");
        });
    }

    /**
     * Salva os dados de profissão quando o jogador sai do servidor
     */
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            System.out.println("[PROFESSION] Jogador deslogou: " + serverPlayer.getName().getString());

            serverPlayer.getCapability(ProfessionCapability.INSTANCE).ifPresent(cap -> {
                CompoundTag profData = cap.serializeNBT();
                CompoundTag playerData = serverPlayer.getPersistentData();
                playerData.put("limiarsmp_professions", profData);
                System.out.println("[PROFESSION] Dados salvos no logout: " + profData.toString());
            });
        }
    }

    /**
     * Sincroniza os dados de profissão quando o jogador respawna
     */
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            System.out.println("[PROFESSION] Jogador respawnou: " + serverPlayer.getName().getString());
            serverPlayer.server.submit(() -> syncProfessionData(serverPlayer));
        }
    }
}




