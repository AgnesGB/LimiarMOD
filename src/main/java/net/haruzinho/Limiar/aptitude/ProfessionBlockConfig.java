package net.haruzinho.Limiar.aptitude;

import com.google.gson.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Gerencia a configuração de bloqueios de itens/blocos por profissão
 */
public class ProfessionBlockConfig {
    private static final String CONFIG_FILE = "profession_blocks.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Map<String, BlockRequirement> blockRequirements = new HashMap<>();
    private static Map<String, BlockRequirement> itemRequirements = new HashMap<>();

    /**
     * Representa um requisito de profissão
     */
    public static class BlockRequirement {
        public String[] professions; // Agora suporta múltiplas (OR logic)
        public int level;
        public String message;

        public BlockRequirement(String[] professions, int level, String message) {
            this.professions = professions;
            this.level = level;
            this.message = message;
        }

        // Construtor legado para compatibilidade
        public BlockRequirement(String profession, int level, String message) {
            this.professions = new String[]{profession};
            this.level = level;
            this.message = message;
        }
    }

    /**
     * Carrega a configuração do arquivo JSON
     */
    public static void load() {
        Path configPath = FMLPaths.CONFIGDIR.get().resolve(CONFIG_FILE);

        if (!Files.exists(configPath)) {
            createDefaultConfig(configPath);
        }

        try (Reader reader = new FileReader(configPath.toFile())) {
            JsonObject root = GSON.fromJson(reader, JsonObject.class);

            // Carrega blocos
            if (root.has("blocks")) {
                JsonObject blocks = root.getAsJsonObject("blocks");
                for (Map.Entry<String, JsonElement> entry : blocks.entrySet()) {
                    String blockId = entry.getKey();
                    JsonObject req = entry.getValue().getAsJsonObject();

                    // Suporta "profession" (string) ou "professions" (array)
                    String[] professions;
                    if (req.has("professions")) {
                        JsonArray arr = req.getAsJsonArray("professions");
                        professions = new String[arr.size()];
                        for (int i = 0; i < arr.size(); i++) {
                            professions[i] = arr.get(i).getAsString();
                        }
                    } else {
                        professions = new String[]{req.get("profession").getAsString()};
                    }

                    int level = req.get("level").getAsInt();
                    String message = req.has("message") ? req.get("message").getAsString() : null;

                    blockRequirements.put(blockId, new BlockRequirement(professions, level, message));
                }
            }

            // Carrega itens
            if (root.has("items")) {
                JsonObject items = root.getAsJsonObject("items");
                for (Map.Entry<String, JsonElement> entry : items.entrySet()) {
                    String itemId = entry.getKey();
                    JsonObject req = entry.getValue().getAsJsonObject();

                    // Suporta "profession" (string) ou "professions" (array)
                    String[] professions;
                    if (req.has("professions")) {
                        JsonArray arr = req.getAsJsonArray("professions");
                        professions = new String[arr.size()];
                        for (int i = 0; i < arr.size(); i++) {
                            professions[i] = arr.get(i).getAsString();
                        }
                    } else {
                        professions = new String[]{req.get("profession").getAsString()};
                    }

                    int level = req.get("level").getAsInt();
                    String message = req.has("message") ? req.get("message").getAsString() : null;

                    itemRequirements.put(itemId, new BlockRequirement(professions, level, message));
                }
            }

            System.out.println("[Professions] Loaded " + blockRequirements.size() + " block requirements and " +
                               itemRequirements.size() + " item requirements");

        } catch (Exception e) {
            System.err.println("[Professions] Error loading config: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Cria o arquivo de configuração padrão
     */
    private static void createDefaultConfig(Path configPath) {
        JsonObject root = new JsonObject();

        // Blocos padrão
        JsonObject blocks = new JsonObject();

        JsonObject brewingStand = new JsonObject();
        brewingStand.addProperty("profession", "biologia");
        brewingStand.addProperty("level", 3);
        brewingStand.addProperty("message", "§a✖ Você não sabe como usar um Brewing Stand!");
        blocks.add("minecraft:brewing_stand", brewingStand);

        // EXEMPLO: Fornalha aceita Operações OU Engenharia
        JsonObject furnace = new JsonObject();
        JsonArray furnaceProfessions = new JsonArray();
        furnaceProfessions.add("operacoes");
        furnaceProfessions.add("engenharia");
        furnace.add("professions", furnaceProfessions);
        furnace.addProperty("level", 1);
        furnace.addProperty("message", "§6✖ Fornalha requer Operações ou Engenharia Nível 1!");
        blocks.add("minecraft:furnace", furnace);
        blocks.add("minecraft:blast_furnace", furnace);
        blocks.add("minecraft:smoker", furnace);

        JsonObject anvil = new JsonObject();
        anvil.addProperty("profession", "engenharia");
        anvil.addProperty("level", 3);
        anvil.addProperty("message", "§7✖ Apenas Engenheiros podem usar bigornas!");
        blocks.add("minecraft:anvil", anvil);
        blocks.add("minecraft:chipped_anvil", anvil);
        blocks.add("minecraft:damaged_anvil", anvil);

        JsonObject enchantingTable = new JsonObject();
        enchantingTable.addProperty("profession", "lore");
        enchantingTable.addProperty("level", 4);
        enchantingTable.addProperty("message", "§5✖ Conhecimento de Lore avançado necessário!");
        blocks.add("minecraft:enchanting_table", enchantingTable);

        root.add("blocks", blocks);

        // Itens padrão
        JsonObject items = new JsonObject();

        // EXEMPLO: Espadas aceitam Operações OU Engenharia
        JsonObject diamondSword = new JsonObject();
        JsonArray swordProfessions = new JsonArray();
        swordProfessions.add("operacoes");
        swordProfessions.add("engenharia");
        diamondSword.add("professions", swordProfessions);
        diamondSword.addProperty("level", 2);
        diamondSword.addProperty("message", "§c✖ Você não sabe empunhar esta arma! (Operações ou Engenharia Nível 2)");
        items.add("minecraft:diamond_sword", diamondSword);

        JsonObject netheriteSword = new JsonObject();
        JsonArray netheriteProfessions = new JsonArray();
        netheriteProfessions.add("operacoes");
        netheriteProfessions.add("engenharia");
        netheriteSword.add("professions", netheriteProfessions);
        netheriteSword.addProperty("level", 4);
        netheriteSword.addProperty("message", "§c✖ Arma de Netherite requer experiência! (Operações ou Engenharia Nível 4)");
        items.add("minecraft:netherite_sword", netheriteSword);

        // Netherite Armor - Helmet
        JsonObject netheriteHelmet = new JsonObject();
        JsonArray netheriteArmorProf = new JsonArray();
        netheriteArmorProf.add("operacoes");
        netheriteArmorProf.add("engenharia");
        netheriteHelmet.add("professions", netheriteArmorProf);
        netheriteHelmet.addProperty("level", 4);
        netheriteHelmet.addProperty("message", "§c✖ Armadura de Netherite requer experiência! (Operações ou Engenharia Nível 4)");
        items.add("minecraft:netherite_helmet", netheriteHelmet);

        // Netherite Armor - Chestplate
        JsonObject netheriteChestplate = new JsonObject();
        netheriteChestplate.add("professions", netheriteArmorProf);
        netheriteChestplate.addProperty("level", 4);
        netheriteChestplate.addProperty("message", "§c✖ Armadura de Netherite requer experiência! (Operações ou Engenharia Nível 4)");
        items.add("minecraft:netherite_chestplate", netheriteChestplate);

        // Netherite Armor - Leggings
        JsonObject netheriteLeggings = new JsonObject();
        netheriteLeggings.add("professions", netheriteArmorProf);
        netheriteLeggings.addProperty("level", 4);
        netheriteLeggings.addProperty("message", "§c✖ Armadura de Netherite requer experiência! (Operações ou Engenharia Nível 4)");
        items.add("minecraft:netherite_leggings", netheriteLeggings);

        // Netherite Armor - Boots
        JsonObject netheriteBoots = new JsonObject();
        netheriteBoots.add("professions", netheriteArmorProf);
        netheriteBoots.addProperty("level", 4);
        netheriteBoots.addProperty("message", "§c✖ Armadura de Netherite requer experiência! (Operações ou Engenharia Nível 4)");
        items.add("minecraft:netherite_boots", netheriteBoots);

        root.add("items", items);

        // Salva o arquivo
        try (Writer writer = new FileWriter(configPath.toFile())) {
            GSON.toJson(root, writer);
            System.out.println("[Professions] Created default config at: " + configPath);
        } catch (IOException e) {
            System.err.println("[Professions] Error creating default config: " + e.getMessage());
        }
    }

    /**
     * Verifica se um bloco requer profissão
     */
    public static BlockRequirement getBlockRequirement(ResourceLocation blockId) {
        if (blockId == null) return null;
        return blockRequirements.get(blockId.toString());
    }

    /**
     * Verifica se um item requer profissão
     */
    public static BlockRequirement getItemRequirement(ResourceLocation itemId) {
        if (itemId == null) return null;
        return itemRequirements.get(itemId.toString());
    }

    /**
     * Verifica se um item requer profissão (por string)
     */
    public static BlockRequirement getItemRequirement(String itemId) {
        if (itemId == null) return null;
        return itemRequirements.get(itemId);
    }

    /**
     * Recarrega a configuração
     */
    public static void reload() {
        blockRequirements.clear();
        itemRequirements.clear();
        load();
    }
}





