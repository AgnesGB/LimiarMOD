package net.haruzinho.Limiar.event;

import net.haruzinho.Limiar.LimiarMod;
import net.haruzinho.Limiar.item.custom.UpgradeableSword;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = LimiarMod.MOD_ID)
public class UpgradeableSwordHandler {

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.getLastHurtByMob() instanceof net.minecraft.world.entity.player.Player player) {
            ItemStack weapon = player.getMainHandItem();

            if (weapon.getItem() instanceof UpgradeableSword upgradeableSword) {
                int lootingLevel = upgradeableSword.getLootingLevel(weapon);

                if (lootingLevel > 0) {
                    // Sistema de Looting melhorado e mais poderoso
                    event.getDrops().forEach(itemEntity -> {
                        ItemStack drop = itemEntity.getItem();
                        int currentCount = drop.getCount();

                        // Fórmula melhorada:
                        // - Cada nível garante pelo menos 1 item extra (50% de chance)
                        // - Cada nível adiciona um multiplicador de 10% de chance de duplicar
                        // - Nível 10 = 100% de chance de duplicar + bônus extra

                        int guaranteedBonus = 0;

                        // 50% de chance por nível de adicionar 1 item
                        for (int i = 0; i < lootingLevel; i++) {
                            if (entity.level().random.nextFloat() < 0.5f) {
                                guaranteedBonus++;
                            }
                        }

                        // Multiplicador progressivo (10% por nível)
                        float multiplierChance = lootingLevel * 0.1f; // 10% = 0.1, 100% = 1.0
                        if (entity.level().random.nextFloat() < multiplierChance) {
                            // Duplica os drops
                            guaranteedBonus += currentCount;
                        }

                        // Bônus extra para nível 10 (máximo)
                        if (lootingLevel >= 10) {
                            guaranteedBonus += 2; // +2 itens garantidos no nível 10
                        }

                        drop.setCount(currentCount + guaranteedBonus);
                    });
                }
            }
        }
    }

    /**
     * Evento de Sweeping Edge - Dano em Área
     */
    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        if (event.getEntity() instanceof net.minecraft.world.entity.player.Player) {
            net.minecraft.world.entity.player.Player player = (net.minecraft.world.entity.player.Player) event.getEntity();
            ItemStack weapon = player.getMainHandItem();

            if (weapon.getItem() instanceof UpgradeableSword upgradeableSword) {
                int sweepingLevel = upgradeableSword.getSweepingLevel(weapon);

                if (sweepingLevel > 0 && event.getTarget() instanceof LivingEntity mainTarget) {
                    // Alcance reduzido: 3.0 base + 0.2 por nível (max 5.0 no nível 10)
                    double range = 3.0 + (sweepingLevel * 0.2);

                    // Dano do sweep: 30% do dano base + 5% por nível
                    float sweepDamage = (player.getAttackStrengthScale(0.5f) * 3.0f) * (0.3f + (sweepingLevel * 0.05f));

                    // Busca entidades ao redor do alvo principal
                    AABB area = mainTarget.getBoundingBox().inflate(range);
                    List<LivingEntity> nearbyEntities = player.level().getEntitiesOfClass(
                        LivingEntity.class,
                        area,
                        entity -> entity != mainTarget &&
                                 entity != player &&
                                 entity.distanceTo(mainTarget) <= range &&
                                 player.hasLineOfSight(entity)
                    );

                    // Aplica dano em área
                    DamageSource damageSource = player.level().damageSources().playerAttack(player);
                    for (LivingEntity entity : nearbyEntities) {
                        entity.hurt(damageSource, sweepDamage);
                        entity.knockback(
                            0.4 + (sweepingLevel * 0.05), // Knockback aumenta com nível
                            player.getX() - entity.getX(),
                            player.getZ() - entity.getZ()
                        );

                        // Partículas de sweep
                        if (player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                            serverLevel.sendParticles(
                                net.minecraft.core.particles.ParticleTypes.SWEEP_ATTACK,
                                entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(),
                                1, 0, 0, 0, 0
                            );
                        }
                    }

                    // Som de sweep se atingiu algo
                    if (!nearbyEntities.isEmpty()) {
                        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                            net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP,
                            net.minecraft.sounds.SoundSource.PLAYERS,
                            1.0F, 1.0F);
                    }
                }
            }
        }
    }
}




