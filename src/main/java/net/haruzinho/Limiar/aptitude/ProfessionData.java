package net.haruzinho.Limiar.aptitude;

import net.minecraft.nbt.CompoundTag;
import java.util.Arrays;

/**
 * Armazena os dados de profissões de um jogador
 */
public class ProfessionData {
    private final int[] levels = new int[ProfessionType.values().length];

    public ProfessionData() {
        // Inicializa todos os níveis em 0
        Arrays.fill(levels, 0);
    }

    /**
     * Define o nível de uma profissão
     */
    public void setLevel(ProfessionType profession, int level) {
        level = Math.max(ProfessionType.MIN_LEVEL, Math.min(ProfessionType.MAX_LEVEL, level));
        levels[profession.ordinal()] = level;
    }

    /**
     * Obtém o nível de uma profissão
     */
    public int getLevel(ProfessionType profession) {
        return levels[profession.ordinal()];
    }

    /**
     * Verifica se o jogador tem o nível mínimo necessário
     */
    public boolean hasLevel(ProfessionType profession, int requiredLevel) {
        return getLevel(profession) >= requiredLevel;
    }

    /**
     * Salva os dados em NBT
     */
    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        for (ProfessionType type : ProfessionType.values()) {
            tag.putInt(type.getId(), levels[type.ordinal()]);
        }
        return tag;
    }

    /**
     * Carrega os dados do NBT
     */
    public void load(CompoundTag tag) {
        try {
            // Primeiro, reinicia todos os níveis
            Arrays.fill(levels, 0);

            // Carrega dados válidos
            for (ProfessionType type : ProfessionType.values()) {
                if (tag.contains(type.getId())) {
                    int level = tag.getInt(type.getId());
                    // Valida se o índice está dentro dos bounds
                    int ordinal = type.ordinal();
                    if (ordinal < levels.length) {
                        // Garante que o nível está dentro dos limites válidos
                        level = Math.max(ProfessionType.MIN_LEVEL, Math.min(ProfessionType.MAX_LEVEL, level));
                        levels[ordinal] = level;
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("[PROFESSION] Erro ao carregar dados de profissão do NBT: " + e.getMessage());
            // Reinicia todos os níveis em 0 em caso de erro
            Arrays.fill(levels, 0);
        }
    }

    /**
     * Obtém todos os níveis das profissões
     */
    public int[] getLevels() {
        return levels;
    }

    /**
     * Copia os dados de outro ProfessionData
     */
    public void copyFrom(ProfessionData other) {
        if (other != null) {
            System.arraycopy(other.levels, 0, this.levels, 0, this.levels.length);
        }
    }

    /**
     * Retorna uma representação em string dos dados
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ProfessionData{");
        for (ProfessionType type : ProfessionType.values()) {
            sb.append(type.getId()).append("=").append(levels[type.ordinal()]).append(", ");
        }
        if (sb.length() > 17) {
            sb.setLength(sb.length() - 2); // Remove última vírgula
        }
        sb.append("}");
        return sb.toString();
    }
}
