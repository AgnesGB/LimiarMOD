package net.haruzinho.Limiar.item.custom;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class UpgradeableSword extends SwordItem {
    private static final String ATTACK_LEVEL_TAG = "AttackLevel";
    private static final String SPEED_LEVEL_TAG = "SpeedLevel";
    private static final String LOOTING_LEVEL_TAG = "LootingLevel";
    private static final String SWEEPING_LEVEL_TAG = "SweepingLevel";
    private static final String ATTACK_KILLS_TAG = "AttackKills";
    private static final String SPEED_KILLS_TAG = "SpeedKills";
    private static final String LOOTING_KILLS_TAG = "LootingKills";
    private static final String SWEEPING_KILLS_TAG = "SweepingKills";
    private static final String MODE_TAG = "Mode";
    private static final String MODE_CHANGE_START_TAG = "ModeChangeStart";

    private static final int MAX_LEVEL = 10;
    private static final int[] KILLS_PER_LEVEL = {100, 200, 350, 500, 750, 1000, 1500, 2000, 3000, 5000};

    private final float baseDamage;
    private final float baseSpeed;

    // Modos: 0 = Ataque, 1 = Speed, 2 = Looting, 3 = Sweeping (Alcance)
    public enum UpgradeMode {
        ATTACK(0, "Ataque", ChatFormatting.RED),
        SPEED(1, "Velocidade", ChatFormatting.YELLOW),
        LOOTING(2, "Saque", ChatFormatting.GREEN),
        SWEEPING(3, "Alcance", ChatFormatting.AQUA);

        private final int id;
        private final String name;
        private final ChatFormatting color;

        UpgradeMode(int id, String name, ChatFormatting color) {
            this.id = id;
            this.name = name;
            this.color = color;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public ChatFormatting getColor() { return color; }

        public static UpgradeMode fromId(int id) {
            for (UpgradeMode mode : values()) {
                if (mode.id == id) return mode;
            }
            return ATTACK;
        }

        public UpgradeMode next() {
            return values()[(this.ordinal() + 1) % values().length];
        }
    }

    public UpgradeableSword(Tier pTier, int pAttackDamageModifier, float pAttackSpeedModifier, Properties pProperties) {
        super(pTier, pAttackDamageModifier, pAttackSpeedModifier, pProperties);
        this.baseDamage = pAttackDamageModifier + pTier.getAttackDamageBonus();
        this.baseSpeed = pAttackSpeedModifier;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Só funciona se Ctrl estiver pressionado
        if (!player.isCrouching()) {
            return InteractionResultHolder.pass(stack);
        }

        if (!level.isClientSide) {
            CompoundTag tag = stack.getOrCreateTag();
            long currentTime = level.getGameTime();

            // Inicia o carregamento (sem cooldown)
            if (!tag.contains(MODE_CHANGE_START_TAG)) {
                tag.putLong(MODE_CHANGE_START_TAG, currentTime);
                player.displayClientMessage(
                    Component.literal("§eCarregando troca de modo..."),
                    true
                );
            }
        }

        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseTicks) {
        if (entity instanceof Player player) {
            CompoundTag tag = stack.getOrCreateTag();
            if (tag.contains(MODE_CHANGE_START_TAG)) {
                long chargeTime = level.getGameTime() - tag.getLong(MODE_CHANGE_START_TAG);

                if (level.isClientSide) {
                    // Feedback visual a cada 10 ticks (0.5s)
                    if (chargeTime % 10 == 0 && chargeTime > 0 && chargeTime < 40) {
                        float progress = (float) chargeTime / 40.0f;
                        int percentage = (int) (progress * 100);
                        player.displayClientMessage(
                            Component.literal("§6Carregando... " + percentage + "%"),
                            true
                        );
                    }
                }

                // Quando completa 2 segundos (40 ticks), muda automaticamente
                if (chargeTime >= 40 && !level.isClientSide) {
                    UpgradeMode currentMode = getCurrentMode(stack);
                    UpgradeMode nextMode = currentMode.next();

                    tag.putInt(MODE_TAG, nextMode.getId());
                    tag.remove(MODE_CHANGE_START_TAG);

                    // Adiciona cooldown visual de 2 segundos (40 ticks) na hotbar
                    player.getCooldowns().addCooldown(this, 40);

                    // Feedback de conclusão
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 1.0F, 1.2F);
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5F, 1.5F);

                    player.displayClientMessage(
                        Component.literal("§a✓ Modo alterado para: " + nextMode.getColor() + "§l" + nextMode.getName()),
                        true
                    );

                    // Partículas de troca
                    if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                        for (int i = 0; i < 20; i++) {
                            double offsetX = (level.random.nextDouble() - 0.5) * 1.0;
                            double offsetY = level.random.nextDouble() * 1.5;
                            double offsetZ = (level.random.nextDouble() - 0.5) * 1.0;
                            serverLevel.sendParticles(
                                    net.minecraft.core.particles.ParticleTypes.ENCHANT,
                                    player.getX() + offsetX, player.getY() + offsetY, player.getZ() + offsetZ,
                                    1, 0, 0.1, 0, 0.05
                            );
                        }
                    }

                    // Para de usar o item
                    player.stopUsingItem();
                }
            }
        }
        super.onUseTick(level, entity, stack, remainingUseTicks);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (entity instanceof Player player && !level.isClientSide) {
            CompoundTag tag = stack.getOrCreateTag();
            if (tag.contains(MODE_CHANGE_START_TAG)) {
                long chargeTime = level.getGameTime() - tag.getLong(MODE_CHANGE_START_TAG);
                tag.remove(MODE_CHANGE_START_TAG);

                // Só cancela se soltou antes do tempo
                if (chargeTime < 40) {
                    player.displayClientMessage(
                        Component.literal("§cCarregamento cancelado"),
                        true
                    );
                }
            }
        }
        super.releaseUsing(stack, level, entity, timeLeft);
    }

    @Override
    public net.minecraft.world.item.UseAnim getUseAnimation(ItemStack pStack) {
        return net.minecraft.world.item.UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000; // Permite segurar por muito tempo
    }

    @Override
    public boolean hurtEnemy(ItemStack pStack, LivingEntity pTarget, LivingEntity pAttacker) {
        if (!pTarget.isAlive() && pAttacker instanceof Player player) {
            addKill(pStack, player);
        }
        return super.hurtEnemy(pStack, pTarget, pAttacker);
    }

    private void addKill(ItemStack stack, Player player) {
        CompoundTag tag = stack.getOrCreateTag();
        UpgradeMode mode = getCurrentMode(stack);

        // Incrementa kills do modo atual
        String killsTag = getKillsTagForMode(mode);
        String levelTag = getLevelTagForMode(mode);

        int kills = tag.getInt(killsTag);
        int level = tag.getInt(levelTag);

        kills++;
        tag.putInt(killsTag, kills);

        // Verifica se upou de nível no modo atual
        if (level < MAX_LEVEL && kills >= getKillsForNextLevel(level)) {
            level++;
            tag.putInt(levelTag, level);
            // ZERA os kills ao upar de nível
            tag.putInt(killsTag, 0);
            player.displayClientMessage(
                Component.literal("§6§l[" + mode.getName() + " Evoluído!] §eNível " + level + " alcançado!"),
                true
            );
        }
    }

    private String getKillsTagForMode(UpgradeMode mode) {
        return switch (mode) {
            case ATTACK -> ATTACK_KILLS_TAG;
            case SPEED -> SPEED_KILLS_TAG;
            case LOOTING -> LOOTING_KILLS_TAG;
            case SWEEPING -> SWEEPING_KILLS_TAG;
        };
    }

    private String getLevelTagForMode(UpgradeMode mode) {
        return switch (mode) {
            case ATTACK -> ATTACK_LEVEL_TAG;
            case SPEED -> SPEED_LEVEL_TAG;
            case LOOTING -> LOOTING_LEVEL_TAG;
            case SWEEPING -> SWEEPING_LEVEL_TAG;
        };
    }

    private int getKillsForNextLevel(int currentLevel) {
        if (currentLevel >= MAX_LEVEL) return Integer.MAX_VALUE;
        return KILLS_PER_LEVEL[currentLevel];
    }


    private UpgradeMode getCurrentMode(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        return UpgradeMode.fromId(tag.getInt(MODE_TAG));
    }

    private int getLevel(ItemStack stack) {
        UpgradeMode mode = getCurrentMode(stack);
        String levelTag = getLevelTagForMode(mode);
        return stack.getOrCreateTag().getInt(levelTag);
    }

    private int getLevelForMode(ItemStack stack, UpgradeMode mode) {
        String levelTag = getLevelTagForMode(mode);
        return stack.getOrCreateTag().getInt(levelTag);
    }

    private int getKillsForMode(ItemStack stack, UpgradeMode mode) {
        String killsTag = getKillsTagForMode(mode);
        return stack.getOrCreateTag().getInt(killsTag);
    }

    private float getAttackDamageBonus(ItemStack stack) {
        int level = getLevelForMode(stack, UpgradeMode.ATTACK);
        UpgradeMode mode = getCurrentMode(stack);

        if (mode == UpgradeMode.ATTACK) {
            // Dano começa em 20 e vai até 50 no nível 10
            // Base: 20 + (nível * 3) = 20 a 50
            return 20.0f + (level * 3.0f) - baseDamage;
        }
        return 0;
    }

    private float getAttackSpeedBonus(ItemStack stack) {
        int level = getLevelForMode(stack, UpgradeMode.SPEED);
        UpgradeMode mode = getCurrentMode(stack);

        if (mode == UpgradeMode.SPEED) {
            // Cada nível adiciona 0.2 de velocidade de ataque
            return level * 0.2f;
        }
        return 0;
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot == EquipmentSlot.MAINHAND) {
            ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();

            // Dano base + bônus
            float damageBonus = getAttackDamageBonus(stack);
            builder.put(Attributes.ATTACK_DAMAGE,
                new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier",
                    baseDamage + damageBonus, AttributeModifier.Operation.ADDITION));

            // Velocidade base + bônus
            float speedBonus = getAttackSpeedBonus(stack);
            builder.put(Attributes.ATTACK_SPEED,
                new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier",
                    baseSpeed + speedBonus, AttributeModifier.Operation.ADDITION));

            return builder.build();
        }
        return super.getAttributeModifiers(slot, stack);
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
        CompoundTag tag = pStack.getOrCreateTag();
        UpgradeMode mode = getCurrentMode(pStack);

        // Níveis de cada modo
        int attackLevel = tag.getInt(ATTACK_LEVEL_TAG);
        int speedLevel = tag.getInt(SPEED_LEVEL_TAG);
        int lootingLevel = tag.getInt(LOOTING_LEVEL_TAG);
        int sweepingLevel = tag.getInt(SWEEPING_LEVEL_TAG);

        // Kills de cada modo
        int attackKills = tag.getInt(ATTACK_KILLS_TAG);
        int speedKills = tag.getInt(SPEED_KILLS_TAG);
        int lootingKills = tag.getInt(LOOTING_KILLS_TAG);
        int sweepingKills = tag.getInt(SWEEPING_KILLS_TAG);

        pTooltip.add(Component.literal(""));
        pTooltip.add(Component.literal("§6§lNíveis das Habilidades:"));

        // Ataque
        pTooltip.add(Component.literal("  §c⚔ Ataque: §e" + attackLevel + "/" + MAX_LEVEL +
            (mode == UpgradeMode.ATTACK ? " §a[ATIVO]" : "")));
        if (attackLevel < MAX_LEVEL) {
            pTooltip.add(Component.literal("    §7" + attackKills + "/" + getKillsForNextLevel(attackLevel) + " abates"));
        }

        // Velocidade
        pTooltip.add(Component.literal("  §e⚡ Velocidade: §e" + speedLevel + "/" + MAX_LEVEL +
            (mode == UpgradeMode.SPEED ? " §a[ATIVO]" : "")));
        if (speedLevel < MAX_LEVEL) {
            pTooltip.add(Component.literal("    §7" + speedKills + "/" + getKillsForNextLevel(speedLevel) + " abates"));
        }

        // Saque
        pTooltip.add(Component.literal("  §a💎 Saque: §e" + lootingLevel + "/" + MAX_LEVEL +
            (mode == UpgradeMode.LOOTING ? " §a[ATIVO]" : "")));
        if (lootingLevel < MAX_LEVEL) {
            pTooltip.add(Component.literal("    §7" + lootingKills + "/" + getKillsForNextLevel(lootingLevel) + " abates"));
        }

        // Alcance (Sweeping)
        pTooltip.add(Component.literal("  §b🌀 Alcance: §e" + sweepingLevel + "/" + MAX_LEVEL +
            (mode == UpgradeMode.SWEEPING ? " §a[ATIVO]" : "")));
        if (sweepingLevel < MAX_LEVEL) {
            pTooltip.add(Component.literal("    §7" + sweepingKills + "/" + getKillsForNextLevel(sweepingLevel) + " abates"));
        }

        pTooltip.add(Component.literal(""));
        pTooltip.add(Component.literal("§6Modo Atual: " + mode.getColor() + "§l" + mode.getName()));
        pTooltip.add(Component.literal(""));

        // Mostrar bônus ATIVOS de cada modo
        pTooltip.add(Component.literal("§6§lBônus Ativos:"));

        // Ataque
        if (mode == UpgradeMode.ATTACK && attackLevel > 0) {
            float totalDamage = 20.0f + (attackLevel * 3.0f);
            pTooltip.add(Component.literal("  §c⚔ Dano: " + String.format("%.0f", totalDamage) + " §7(+" + (attackLevel * 3) + ")"));
        } else if (attackLevel > 0) {
            pTooltip.add(Component.literal("  §8⚔ Dano: Inativo"));
        }

        // Velocidade
        if (mode == UpgradeMode.SPEED && speedLevel > 0) {
            float bonus = speedLevel * 0.2f;
            pTooltip.add(Component.literal("  §e⚡ Velocidade: +" + String.format("%.1f", bonus)));
        } else if (speedLevel > 0) {
            pTooltip.add(Component.literal("  §8⚡ Velocidade: Inativo"));
        }

        // Saque
        if (mode == UpgradeMode.LOOTING && lootingLevel > 0) {
            pTooltip.add(Component.literal("  §a💎 Saque: +" + lootingLevel));
        } else if (lootingLevel > 0) {
            pTooltip.add(Component.literal("  §8💎 Saque: Inativo"));
        }

        // Alcance (Sweeping)
        if (mode == UpgradeMode.SWEEPING && sweepingLevel > 0) {
            float range = 3.0f + (sweepingLevel * 0.2f); // 3.0 base + 0.2 por nível = max 5.0
            pTooltip.add(Component.literal("  §b🌀 Alcance: " + String.format("%.1f", range) + " blocos §7(+" + String.format("%.1f", sweepingLevel * 0.2f) + ")"));
        } else if (sweepingLevel > 0) {
            pTooltip.add(Component.literal("  §8🌀 Alcance: Inativo"));
        }

        pTooltip.add(Component.literal(""));
        pTooltip.add(Component.literal("§7Segure §eShift + Botão Direito §7(2s)"));
        pTooltip.add(Component.literal("§7para trocar de modo"));
        pTooltip.add(Component.literal("§8Cooldown: 2s"));

        super.appendHoverText(pStack, pLevel, pTooltip, pFlag);
    }

    public int getLootingLevel(ItemStack stack) {
        UpgradeMode mode = getCurrentMode(stack);
        if (mode == UpgradeMode.LOOTING) {
            return getLevelForMode(stack, UpgradeMode.LOOTING);
        }
        return 0;
    }

    public int getSweepingLevel(ItemStack stack) {
        UpgradeMode mode = getCurrentMode(stack);
        if (mode == UpgradeMode.SWEEPING) {
            return getLevelForMode(stack, UpgradeMode.SWEEPING);
        }
        return 0;
    }
}





