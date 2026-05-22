package net.haruzinho.Limiar.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.haruzinho.Limiar.item.custom.UpgradeableSword;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Comando /swordupgrade para modificar níveis de espadas upgradable
 * Uso: /swordupgrade set <jogador> attack <nível>
 *      /swordupgrade set <jogador> speed <nível>
 *      /swordupgrade set <jogador> looting <nível>
 *      /swordupgrade set <jogador> sweeping <nível>
 *      /swordupgrade setall <jogador> <ataque> <speed> <looting> <sweeping>
 *      /swordupgrade max <jogador>
 *      /swordupgrade check <jogador>
 */
public class SwordUpgradeCommand {

    private static final String ATTACK_LEVEL_TAG = "AttackLevel";
    private static final String SPEED_LEVEL_TAG = "SpeedLevel";
    private static final String LOOTING_LEVEL_TAG = "LootingLevel";
    private static final String SWEEPING_LEVEL_TAG = "SweepingLevel";
    private static final String ATTACK_KILLS_TAG = "AttackKills";
    private static final String SPEED_KILLS_TAG = "SpeedKills";
    private static final String LOOTING_KILLS_TAG = "LootingKills";
    private static final String SWEEPING_KILLS_TAG = "SweepingKills";
    private static final int MAX_LEVEL = 10;
    private static final int[] KILLS_PER_LEVEL = {100, 200, 350, 500, 750, 1000, 1500, 2000, 3000, 5000};

    /**
     * Obtém quantos kills são necessários para o nível atual
     * (Não-cumulativo - cada nível começa do zero)
     */
    private static int getKillsForLevel(int level) {
        if (level <= 0) return 0;
        if (level > MAX_LEVEL) return 0;
        return KILLS_PER_LEVEL[level - 1];
    }
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("swordupgrade")
                .requires(source -> source.hasPermission(2)) // Requer OP level 2

                // /swordupgrade set <jogador> attack <nível>
                .then(Commands.literal("set")
                    .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.literal("attack")
                            .then(Commands.argument("level", IntegerArgumentType.integer(0, MAX_LEVEL))
                                .executes(ctx -> setLevel(ctx, "attack"))
                            )
                        )
                        .then(Commands.literal("speed")
                            .then(Commands.argument("level", IntegerArgumentType.integer(0, MAX_LEVEL))
                                .executes(ctx -> setLevel(ctx, "speed"))
                            )
                        )
                        .then(Commands.literal("looting")
                            .then(Commands.argument("level", IntegerArgumentType.integer(0, MAX_LEVEL))
                                .executes(ctx -> setLevel(ctx, "looting"))
                            )
                        )
                        .then(Commands.literal("sweeping")
                            .then(Commands.argument("level", IntegerArgumentType.integer(0, MAX_LEVEL))
                                .executes(ctx -> setLevel(ctx, "sweeping"))
                            )
                        )
                    )
                )

                // /swordupgrade setall <jogador> <ataque> <speed> <looting> <sweeping>
                .then(Commands.literal("setall")
                    .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("attack", IntegerArgumentType.integer(0, MAX_LEVEL))
                            .then(Commands.argument("speed", IntegerArgumentType.integer(0, MAX_LEVEL))
                                .then(Commands.argument("looting", IntegerArgumentType.integer(0, MAX_LEVEL))
                                    .then(Commands.argument("sweeping", IntegerArgumentType.integer(0, MAX_LEVEL))
                                        .executes(SwordUpgradeCommand::setAllLevels)
                                    )
                                )
                            )
                        )
                    )
                )

                // /swordupgrade max <jogador>
                .then(Commands.literal("max")
                    .then(Commands.argument("player", EntityArgument.player())
                        .executes(SwordUpgradeCommand::setMaxLevels)
                    )
                )

                // /swordupgrade check <jogador>
                .then(Commands.literal("check")
                    .then(Commands.argument("player", EntityArgument.player())
                        .executes(SwordUpgradeCommand::checkLevels)
                    )
                )
        );
    }

    /**
     * Define um nível específico (attack, speed ou looting)
     */
    private static int setLevel(CommandContext<CommandSourceStack> context, String type) {
        try {
            ServerPlayer player = EntityArgument.getPlayer(context, "player");
            int level = IntegerArgumentType.getInteger(context, "level");

            ItemStack stack = player.getMainHandItem();

            if (!(stack.getItem() instanceof UpgradeableSword)) {
                context.getSource().sendFailure(Component.literal("§cO jogador precisa estar segurando uma Upgradeable Sword!"));
                return 0;
            }

            CompoundTag tag = stack.getOrCreateTag();

            String levelTag = switch(type) {
                case "attack" -> ATTACK_LEVEL_TAG;
                case "speed" -> SPEED_LEVEL_TAG;
                case "looting" -> LOOTING_LEVEL_TAG;
                case "sweeping" -> SWEEPING_LEVEL_TAG;
                default -> null;
            };

            String killsTag = switch(type) {
                case "attack" -> ATTACK_KILLS_TAG;
                case "speed" -> SPEED_KILLS_TAG;
                case "looting" -> LOOTING_KILLS_TAG;
                case "sweeping" -> SWEEPING_KILLS_TAG;
                default -> null;
            };

            if (levelTag == null) return 0;

            tag.putInt(levelTag, level);
            // Zera os kills quando seta manualmente (cada nível começa do zero)
            tag.putInt(killsTag, 0);

            String modeName = switch(type) {
                case "attack" -> "§cAtaque";
                case "speed" -> "§eVelocidade";
                case "looting" -> "§aSaque";
                case "sweeping" -> "§bAlcance";
                default -> type;
            };

            int killsNeeded = getKillsForLevel(level);
            String progressText = level >= MAX_LEVEL ? " §a(MAX)" : " §8(0/" + killsNeeded + ")";

            context.getSource().sendSuccess(() ->
                Component.literal("§a✓ " + modeName + " §ade §e" + player.getName().getString() +
                                  " §adefinido para §6Nível " + level + progressText),
                true
            );

            player.displayClientMessage(
                Component.literal("§aSeu nível de " + modeName + " §afoi definido para §6Nível " + level + "§a!"),
                false
            );

            return 1;
        } catch (Exception e) {
            context.getSource().sendFailure(Component.literal("§cErro: " + e.getMessage()));
            return 0;
        }
    }

    /**
     * Define todos os níveis de uma vez
     */
    private static int setAllLevels(CommandContext<CommandSourceStack> context) {
        try {
            ServerPlayer player = EntityArgument.getPlayer(context, "player");
            int attackLevel = IntegerArgumentType.getInteger(context, "attack");
            int speedLevel = IntegerArgumentType.getInteger(context, "speed");
            int lootingLevel = IntegerArgumentType.getInteger(context, "looting");
            int sweepingLevel = IntegerArgumentType.getInteger(context, "sweeping");

            ItemStack stack = player.getMainHandItem();

            if (!(stack.getItem() instanceof UpgradeableSword)) {
                context.getSource().sendFailure(Component.literal("§cO jogador precisa estar segurando uma Upgradeable Sword!"));
                return 0;
            }

            CompoundTag tag = stack.getOrCreateTag();

            tag.putInt(ATTACK_LEVEL_TAG, attackLevel);
            tag.putInt(SPEED_LEVEL_TAG, speedLevel);
            tag.putInt(LOOTING_LEVEL_TAG, lootingLevel);
            tag.putInt(SWEEPING_LEVEL_TAG, sweepingLevel);

            // Zera todos os kills
            tag.putInt(ATTACK_KILLS_TAG, 0);
            tag.putInt(SPEED_KILLS_TAG, 0);
            tag.putInt(LOOTING_KILLS_TAG, 0);
            tag.putInt(SWEEPING_KILLS_TAG, 0);

            context.getSource().sendSuccess(() ->
                Component.literal("§aNíveis da espada de §6" + player.getName().getString() +
                                  " §adefinidos: §cAtaque=" + attackLevel +
                                  " §e| Velocidade=" + speedLevel +
                                  " §a| Saque=" + lootingLevel +
                                  " §b| Alcance=" + sweepingLevel),
                true
            );

            player.displayClientMessage(
                Component.literal("§aTodos os seus níveis foram definidos: " +
                    "§cAtaque=" + attackLevel +
                    " §e| Velocidade=" + speedLevel +
                    " §a| Saque=" + lootingLevel +
                    " §b| Alcance=" + sweepingLevel),
                false
            );

            return 1;
        } catch (Exception e) {
            context.getSource().sendFailure(Component.literal("§cErro: " + e.getMessage()));
            return 0;
        }
    }

    /**
     * Define todos os níveis no máximo (10/10/10/10)
     */
    private static int setMaxLevels(CommandContext<CommandSourceStack> context) {
        try {
            ServerPlayer player = EntityArgument.getPlayer(context, "player");

            ItemStack stack = player.getMainHandItem();

            if (!(stack.getItem() instanceof UpgradeableSword)) {
                context.getSource().sendFailure(Component.literal("§cO jogador precisa estar segurando uma Upgradeable Sword!"));
                return 0;
            }

            CompoundTag tag = stack.getOrCreateTag();

            tag.putInt(ATTACK_LEVEL_TAG, MAX_LEVEL);
            tag.putInt(SPEED_LEVEL_TAG, MAX_LEVEL);
            tag.putInt(LOOTING_LEVEL_TAG, MAX_LEVEL);
            tag.putInt(SWEEPING_LEVEL_TAG, MAX_LEVEL);

            // Zera os kills quando seta manualmente (cada nível começa do zero)
            tag.putInt(ATTACK_KILLS_TAG, 0);
            tag.putInt(SPEED_KILLS_TAG, 0);
            tag.putInt(LOOTING_KILLS_TAG, 0);
            tag.putInt(SWEEPING_KILLS_TAG, 0);

            context.getSource().sendSuccess(() ->
                Component.literal("§6§l✦ Espada de §e" + player.getName().getString() + " §6§lMAXIMIZADA! ✦§r\n" +
                                  "  §cAtaque: §6§l" + MAX_LEVEL + " §a(MAX)§r\n" +
                                  "  §eVelocidade: §6§l" + MAX_LEVEL + " §a(MAX)§r\n" +
                                  "  §aSaque: §6§l" + MAX_LEVEL + " §a(MAX)§r\n" +
                                  "  §bAlcance: §6§l" + MAX_LEVEL + " §a(MAX)"),
                true
            );

            player.displayClientMessage(
                Component.literal("§6§l✦✦✦ ESPADA MAXIMIZADA ✦✦✦§r\n" +
                                  "§cAtaque: §6§l" + MAX_LEVEL + " §8| " +
                                  "§eVelocidade: §6§l" + MAX_LEVEL + " §8| " +
                                  "§aSaque: §6§l" + MAX_LEVEL + " §8| " +
                                  "§bAlcance: §6§l" + MAX_LEVEL),
                false
            );

            // Som de sucesso
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP,
                    net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);

            return 1;
        } catch (Exception e) {
            context.getSource().sendFailure(Component.literal("§cErro: " + e.getMessage()));
            return 0;
        }
    }

    /**
     * Verifica os níveis atuais da espada
     */
    private static int checkLevels(CommandContext<CommandSourceStack> context) {
        try {
            ServerPlayer player = EntityArgument.getPlayer(context, "player");

            ItemStack stack = player.getMainHandItem();

            if (!(stack.getItem() instanceof UpgradeableSword)) {
                context.getSource().sendFailure(Component.literal("§cO jogador precisa estar segurando uma Upgradeable Sword!"));
                return 0;
            }

            CompoundTag tag = stack.getOrCreateTag();

            int attackLevel = tag.getInt(ATTACK_LEVEL_TAG);
            int speedLevel = tag.getInt(SPEED_LEVEL_TAG);
            int lootingLevel = tag.getInt(LOOTING_LEVEL_TAG);
            int sweepingLevel = tag.getInt(SWEEPING_LEVEL_TAG);

            int attackKills = tag.getInt(ATTACK_KILLS_TAG);
            int speedKills = tag.getInt(SPEED_KILLS_TAG);
            int lootingKills = tag.getInt(LOOTING_KILLS_TAG);
            int sweepingKills = tag.getInt(SWEEPING_KILLS_TAG);

            context.getSource().sendSuccess(() ->
                Component.literal("§6§l=== Espada de " + player.getName().getString() + " ===§r\n" +
                                  "§cAtaque: §6Nível " + attackLevel + "§7/" + MAX_LEVEL + " §8(" + attackKills + " kills)§r\n" +
                                  "§eVelocidade: §6Nível " + speedLevel + "§7/" + MAX_LEVEL + " §8(" + speedKills + " kills)§r\n" +
                                  "§aSaque: §6Nível " + lootingLevel + "§7/" + MAX_LEVEL + " §8(" + lootingKills + " kills)§r\n" +
                                  "§bAlcance: §6Nível " + sweepingLevel + "§7/" + MAX_LEVEL + " §8(" + sweepingKills + " kills)"),
                false
            );

            return 1;
        } catch (Exception e) {
            context.getSource().sendFailure(Component.literal("§cErro: " + e.getMessage()));
            return 0;
        }
    }
}





