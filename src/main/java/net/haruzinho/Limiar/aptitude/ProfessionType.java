package net.haruzinho.Limiar.aptitude;

import net.minecraft.ChatFormatting;

/**
 * Tipos de profissões disponíveis
 * Cada profissão tem 5 níveis (0-5)
 */
public enum ProfessionType {
    BIOLOGIA("Biologia", "biologia", ChatFormatting.GREEN, 0x00AA00),
    CIENCIAS_FISICAS("Ciências Físicas", "ciencias_fisicas", ChatFormatting.BLUE, 0x0055FF),
    OPERACOES("Operações", "operacoes", ChatFormatting.DARK_GRAY, 0x555555),
    ENGENHARIA("Engenharia", "engenharia", ChatFormatting.GOLD, 0xFFAA00),
    SUPORTE_VIDA("Suporte à Vida", "suporte_vida", ChatFormatting.LIGHT_PURPLE, 0xFF55FF),
    LORE("Lore", "lore", ChatFormatting.YELLOW, 0xFFFF00),
    BANNED("Banned", "banned", ChatFormatting.RED, 0xFF5555);

    public static final int MAX_LEVEL = 5;
    public static final int MIN_LEVEL = 0;

    private final String displayName;
    private final String id;
    private final ChatFormatting color;
    private final int colorInt;

    ProfessionType(String displayName, String id, ChatFormatting color, int colorInt) {
        this.displayName = displayName;
        this.id = id;
        this.color = color;
        this.colorInt = colorInt;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getId() {
        return id;
    }

    public ChatFormatting getColor() {
        return color;
    }

    public int getColorInt() {
        return colorInt;
    }

    public String getColoredName() {
        return color + displayName;
    }

    public static ProfessionType fromId(String id) {
        for (ProfessionType type : values()) {
            if (type.id.equals(id)) {
                return type;
            }
        }
        return null;
    }
}





