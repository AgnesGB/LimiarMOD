package net.haruzinho.Limiar.aptitude;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * Helper para acessar e modificar profissões dos jogadores
 */
public class ProfessionHelper {

    /**
     * Obtém os dados de profissão de um jogador
     */
    public static ProfessionData getData(Player player) {
        return player.getCapability(ProfessionCapability.INSTANCE)
                .map(ProfessionCapability::getData)
                .orElse(new ProfessionData());
    }

    /**
     * Define o nível de uma profissão
     */
    public static void setLevel(Player player, ProfessionType profession, int level) {
        player.getCapability(ProfessionCapability.INSTANCE).ifPresent(cap -> {
            cap.getData().setLevel(profession, level);
        });
    }

    /**
     * Obtém o nível de uma profissão
     */
    public static int getLevel(Player player, ProfessionType profession) {
        return getData(player).getLevel(profession);
    }

    /**
     * Verifica se o jogador tem o nível necessário
     */
    public static boolean hasLevel(Player player, ProfessionType profession, int requiredLevel) {
        return getData(player).hasLevel(profession, requiredLevel);
    }

    /**
     * Verifica se tem o nível e mostra mensagem de erro caso não tenha
     */
    public static boolean checkRequirement(Player player, ProfessionType profession, int requiredLevel) {
        int currentLevel = getLevel(player, profession);

        if (currentLevel < requiredLevel) {
            player.displayClientMessage(
                Component.literal("§cRequer " + profession.getColoredName() + " §cNível " + requiredLevel +
                                  " §7(Atual: " + currentLevel + ")"),
                true
            );
            return false;
        }
        return true;
    }

    /**
     * Verifica se o jogador tem qualquer uma das profissões no nível requerido (OR logic)
     * Retorna true se tiver pelo menos UMA das profissões no nível
     */
    public static boolean checkAnyRequirement(Player player, String[] professionIds, int requiredLevel) {
        for (String profId : professionIds) {
            ProfessionType profession = ProfessionType.fromId(profId);
            if (profession != null) {
                int currentLevel = getLevel(player, profession);
                if (currentLevel >= requiredLevel) {
                    return true; // Tem pelo menos uma profissão no nível!
                }
            }
        }
        return false; // Não tem nenhuma das profissões no nível
    }

    /**
     * Obtém o nível com cores formatadas
     */
    public static String getFormattedLevel(Player player, ProfessionType profession) {
        int level = getLevel(player, profession);
        return profession.getColor() + "Nível " + level + "/" + ProfessionType.MAX_LEVEL;
    }
}





