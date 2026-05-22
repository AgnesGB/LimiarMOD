package net.haruzinho.Limiar.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.haruzinho.Limiar.aptitude.ProfessionCapability;
import java.util.function.Supplier;

/**
 * Packet para sincronizar dados de profissão entre servidor e cliente
 */
public class ProfessionSyncPacket {
    private final CompoundTag professionData;

    public ProfessionSyncPacket(CompoundTag professionData) {
        this.professionData = professionData;
    }

    public ProfessionSyncPacket(FriendlyByteBuf buf) {
        this.professionData = buf.readNbt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeNbt(professionData);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            // Executa no thread do cliente
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                var player = net.minecraft.client.Minecraft.getInstance().player;
                if (player != null) {
                    player.getCapability(ProfessionCapability.INSTANCE).ifPresent(
                        cap -> cap.deserializeNBT(professionData)
                    );
                }
            });
        });
        return true;
    }

    public static void sendToPlayer(ServerPlayer player) {
        player.getCapability(ProfessionCapability.INSTANCE).ifPresent(cap -> {
            CompoundTag tag = cap.serializeNBT();
            ModMessages.sendToPlayer(new ProfessionSyncPacket(tag), player);
        });
    }
}





