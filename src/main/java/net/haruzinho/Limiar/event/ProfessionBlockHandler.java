package net.haruzinho.Limiar.event;

import net.haruzinho.Limiar.aptitude.ProfessionBlockConfig;
import net.haruzinho.Limiar.aptitude.ProfessionHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.server.level.ServerPlayer;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Bloqueia o uso de blocos e itens baseado na config JSON
 */
@Mod.EventBusSubscriber(modid = "limiarsmp")
public class ProfessionBlockHandler {

    // Cache para evitar verificar o mesmo jogador toda hora
    private static final Map<UUID, Long> ARMOR_CHECK_COOLDOWN = new HashMap<>();
    private static final long CHECK_INTERVAL = 10; // Ticks entre verificações

    /**
     * Bloqueia interação com blocos - PRIORIDADE MÁXIMA
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        ResourceLocation blockId = ForgeRegistries.BLOCKS.getKey(
            event.getLevel().getBlockState(event.getPos()).getBlock()
        );

        if (blockId == null) return;

        ProfessionBlockConfig.BlockRequirement requirement =
            ProfessionBlockConfig.getBlockRequirement(blockId);

        if (requirement != null) {
            // Verifica se tem QUALQUER UMA das profissões (OR logic)
            boolean hasPermission = ProfessionHelper.checkAnyRequirement(player, requirement.professions, requirement.level);

            // Bloqueia se não tiver nenhuma das profissões necessárias
            if (!hasPermission) {
                event.setCanceled(true);

                if (!event.getLevel().isClientSide) {
                    String message = requirement.message != null ? requirement.message :
                        "§cRequer uma das profissões no nível " + requirement.level;

                    player.displayClientMessage(Component.literal(message), true);
                }
            }
            // Se tiver qualquer uma das profissões, não faz nada (não mostra mensagem)
        }
    }

    /**
     * Bloqueia uso de itens (botão direito) - PRIORIDADE MÁXIMA
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(event.getItemStack().getItem());

        if (itemId == null) return;

        ProfessionBlockConfig.BlockRequirement requirement =
            ProfessionBlockConfig.getItemRequirement(itemId);

        if (requirement != null) {
            // Verifica se tem QUALQUER UMA das profissões (OR logic)
            boolean hasPermission = ProfessionHelper.checkAnyRequirement(player, requirement.professions, requirement.level);

            // Bloqueia se não tiver nenhuma das profissões necessárias
            if (!hasPermission) {
                event.setCanceled(true);

                if (!event.getEntity().level().isClientSide) {
                    String message = requirement.message != null ? requirement.message :
                        "§cRequer uma das profissões no nível " + requirement.level;

                    player.displayClientMessage(Component.literal(message), true);
                }
            }
            // Se tiver qualquer uma das profissões, não faz nada (não mostra mensagem)
        }
    }

    /**
     * Bloqueia ataque com itens (botão esquerdo) - PRIORIDADE ALTA
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttackEntity(AttackEntityEvent event) {
        Player player = event.getEntity();
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(player.getMainHandItem().getItem());

        if (itemId == null) return;

        ProfessionBlockConfig.BlockRequirement requirement =
            ProfessionBlockConfig.getItemRequirement(itemId);

        if (requirement != null) {
            // Verifica se tem QUALQUER UMA das profissões (OR logic)
            boolean hasPermission = ProfessionHelper.checkAnyRequirement(player, requirement.professions, requirement.level);

            // Bloqueia se não tiver nenhuma das profissões necessárias
            if (!hasPermission) {
                event.setCanceled(true);

                if (!player.level().isClientSide) {
                    String message = requirement.message != null ? requirement.message :
                        "§cRequer uma das profissões no nível " + requirement.level;

                    player.displayClientMessage(Component.literal(message), true);
                }
            }
        }
    }

    /**
     * Bloqueia dano causado por itens bloqueados - PRIORIDADE ALTA (sem mensagem)
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingAttack(LivingAttackEvent event) {
        if (event.getSource().getEntity() instanceof Player player) {
            ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(player.getMainHandItem().getItem());

            if (itemId == null) return;

            ProfessionBlockConfig.BlockRequirement requirement =
                ProfessionBlockConfig.getItemRequirement(itemId);

            if (requirement != null) {
                // Verifica se tem QUALQUER UMA das profissões (OR logic)
                boolean hasPermission = ProfessionHelper.checkAnyRequirement(player, requirement.professions, requirement.level);

                // Bloqueia silenciosamente se não tiver nenhuma das profissões necessárias
                if (!hasPermission) {
                    event.setCanceled(true);
                }
            }
        }
    }

    /**
     * Bloqueia dano sendo aplicado - PRIORIDADE ALTA (sem mensagem)
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof Player player) {
            ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(player.getMainHandItem().getItem());

            if (itemId == null) return;

            ProfessionBlockConfig.BlockRequirement requirement =
                ProfessionBlockConfig.getItemRequirement(itemId);

            if (requirement != null) {
                // Verifica se tem QUALQUER UMA das profissões (OR logic)
                boolean hasPermission = ProfessionHelper.checkAnyRequirement(player, requirement.professions, requirement.level);

                // Bloqueia silenciosamente se não tiver nenhuma das profissões necessárias
                if (!hasPermission) {
                    event.setCanceled(true);
                    event.setAmount(0);
                }
            }
        }
    }

    /**
     * Bloqueia clique esquerdo em blocos - PRIORIDADE MÁXIMA
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        Player player = event.getEntity();
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(player.getMainHandItem().getItem());

        if (itemId == null) return;

        ProfessionBlockConfig.BlockRequirement requirement =
            ProfessionBlockConfig.getItemRequirement(itemId);

        if (requirement != null) {
            // Verifica se tem QUALQUER UMA das profissões (OR logic)
            boolean hasPermission = ProfessionHelper.checkAnyRequirement(player, requirement.professions, requirement.level);

            if (!hasPermission) {
                event.setCanceled(true);

                if (!event.getLevel().isClientSide) {
                    String message = requirement.message != null ? requirement.message :
                        "§cRequer uma das profissões no nível " + requirement.level;

                    player.displayClientMessage(Component.literal(message), true);
                }
            }
        }
    }

    /**
     * Bloqueia início de uso de item (procedures iniciais) - PRIORIDADE MÁXIMA
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onItemUseStart(LivingEntityUseItemEvent.Start event) {
        if (event.getEntity() instanceof Player player) {
            ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(event.getItem().getItem());

            if (itemId == null) return;

            ProfessionBlockConfig.BlockRequirement requirement =
                ProfessionBlockConfig.getItemRequirement(itemId);

            if (requirement != null) {
                boolean hasPermission = ProfessionHelper.checkAnyRequirement(player, requirement.professions, requirement.level);

                if (!hasPermission) {
                    event.setCanceled(true);

                    if (!player.level().isClientSide) {
                        String message = requirement.message != null ? requirement.message :
                            "§cRequer uma das profissões no nível " + requirement.level;

                        player.displayClientMessage(Component.literal(message), true);
                    }
                }
            }
        }
    }

    /**
     * Bloqueia uso contínuo de item (procedures tick) - PRIORIDADE MÁXIMA
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onItemUseTick(LivingEntityUseItemEvent.Tick event) {
        if (event.getEntity() instanceof Player player) {
            ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(event.getItem().getItem());

            if (itemId == null) return;

            ProfessionBlockConfig.BlockRequirement requirement =
                ProfessionBlockConfig.getItemRequirement(itemId);

            if (requirement != null) {
                boolean hasPermission = ProfessionHelper.checkAnyRequirement(player, requirement.professions, requirement.level);

                if (!hasPermission) {
                    event.setCanceled(true);
                    player.stopUsingItem();
                }
            }
        }
    }

    /**
     * Bloqueia finalização de uso de item (procedures finais) - PRIORIDADE MÁXIMA
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof Player player) {
            ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(event.getItem().getItem());

            if (itemId == null) return;

            ProfessionBlockConfig.BlockRequirement requirement =
                ProfessionBlockConfig.getItemRequirement(itemId);

            if (requirement != null) {
                boolean hasPermission = ProfessionHelper.checkAnyRequirement(player, requirement.professions, requirement.level);

                if (!hasPermission) {
                    event.setCanceled(true);
                    event.setResultStack(event.getItem()); // Devolve o item sem usar
                }
            }
        }
    }

    /**
     * Bloqueia quando o jogador para de usar item - PRIORIDADE MÁXIMA
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onItemUseStop(LivingEntityUseItemEvent.Stop event) {
        if (event.getEntity() instanceof Player player) {
            ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(event.getItem().getItem());

            if (itemId == null) return;

            ProfessionBlockConfig.BlockRequirement requirement =
                ProfessionBlockConfig.getItemRequirement(itemId);

            if (requirement != null) {
                boolean hasPermission = ProfessionHelper.checkAnyRequirement(player, requirement.professions, requirement.level);

                if (!hasPermission) {
                    // Garante que o item não é usado de forma alguma
                    player.stopUsingItem();
                }
            }
        }
    }

    /**
     * Bloqueia crafting de itens bloqueados - PRIORIDADE MÁXIMA
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        Player player = event.getEntity();
        ItemStack crafted = event.getCrafting();
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(crafted.getItem());

        if (itemId == null) return;

        ProfessionBlockConfig.BlockRequirement requirement =
            ProfessionBlockConfig.getItemRequirement(itemId);

        if (requirement != null) {
            // Verifica se tem QUALQUER UMA das profissões (OR logic)
            boolean hasPermission = ProfessionHelper.checkAnyRequirement(player, requirement.professions, requirement.level);

            // Bloqueia crafting se não tiver nenhuma das profissões necessárias
            if (!hasPermission) {
                // Remove o item craftado
                crafted.shrink(crafted.getCount());

                String message = requirement.message != null ? requirement.message :
                    "§cRequer uma das profissões no nível " + requirement.level + " para craftar!";

                player.displayClientMessage(Component.literal(message), true);
            }
        }
    }

    /**
     * Monitora EQUIPAMENTO de armaduras bloqueadas - Apenas monitora (não é cancelável)
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return;
        }

        ItemStack novoItem = event.getTo();

        // Se está removendo (vazio) ou não é armadura, permite
        if (novoItem.isEmpty() || !(novoItem.getItem() instanceof ArmorItem)) {
            return;
        }

        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(novoItem.getItem());
        if (itemId == null) {
            return;
        }

        ProfessionBlockConfig.BlockRequirement requirement = ProfessionBlockConfig.getItemRequirement(itemId);

        if (requirement != null) {
            boolean hasPermission = ProfessionHelper.checkAnyRequirement(player, requirement.professions, requirement.level);

            if (!hasPermission) {
                // Marca para remover no próximo tick
                player.getPersistentData().putBoolean("limiarsmp_remove_armor_tick", true);
            }
        }
    }

    /**
     * Remove armaduras bloqueadas equipadas - OTIMIZADO COM COOLDOWN
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        long currentTick = event.getServer().getTickCount();

        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            UUID playerUUID = player.getUUID();

            // Verifica cooldown - só verifica a cada 10 ticks por jogador
            long lastCheck = ARMOR_CHECK_COOLDOWN.getOrDefault(playerUUID, 0L);
            if (currentTick - lastCheck < CHECK_INTERVAL) {
                continue; // Pula este jogador por agora
            }

            // Atualiza o timestamp de verificação
            ARMOR_CHECK_COOLDOWN.put(playerUUID, currentTick);

            // Verifica cada slot de armadura
            verificarERemoverArmaduras(player, EquipmentSlot.HEAD);
            verificarERemoverArmaduras(player, EquipmentSlot.CHEST);
            verificarERemoverArmaduras(player, EquipmentSlot.LEGS);
            verificarERemoverArmaduras(player, EquipmentSlot.FEET);
        }
    }

    /**
     * Verifica e remove armadura bloqueada de um slot específico
     */
    private static void verificarERemoverArmaduras(ServerPlayer player, EquipmentSlot slot) {
        ItemStack armadura = player.getItemBySlot(slot);

        if (armadura.isEmpty() || !(armadura.getItem() instanceof ArmorItem)) {
            return;
        }

        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(armadura.getItem());
        if (itemId == null) return;

        ProfessionBlockConfig.BlockRequirement requirement = ProfessionBlockConfig.getItemRequirement(itemId);

        if (requirement != null) {
            boolean hasPermission = ProfessionHelper.checkAnyRequirement(player, requirement.professions, requirement.level);

            if (!hasPermission) {
                // Remove do slot
                player.setItemSlot(slot, ItemStack.EMPTY);

                // Tenta devolver ao inventário
                ItemStack copy = armadura.copy();
                copy.setCount(1);

                if (!player.addItem(copy)) {
                    // Se não caber, droppa no chão
                    player.drop(copy, false);
                }

                String message = requirement.message != null ? requirement.message :
                    "§c✖ Equipamento removido! Profissão necessária: " + String.join(", ", requirement.professions) + " (Nível " + requirement.level + ")";

                player.displayClientMessage(Component.literal(message), true);
            }
        }
    }
}





