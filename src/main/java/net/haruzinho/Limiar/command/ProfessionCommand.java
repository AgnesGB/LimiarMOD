package net.haruzinho.Limiar.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.haruzinho.Limiar.aptitude.ProfessionHelper;
import net.haruzinho.Limiar.aptitude.ProfessionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Comando /profession para gerenciar profissões dos jogadores
 * Uso: /profession set <jogador> <profissão> <nível>
 *      /profession get <jogador> <profissão>
 *      /profession check <jogador>
 */
public class ProfessionCommand {

    private static final SuggestionProvider<CommandSourceStack> PROFESSION_SUGGESTIONS = (context, builder) -> {
        for (ProfessionType type : ProfessionType.values()) {
            builder.suggest(type.getId());
        }
        return builder.buildFuture();
    };

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("profession")
                .requires(source -> source.hasPermission(2)) // Requer OP level 2

                // /profession set <jogador> <profissão> <nível>
                .then(Commands.literal("set")
                    .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("profession", StringArgumentType.word())
                            .suggests(PROFESSION_SUGGESTIONS)
                            .then(Commands.argument("level", IntegerArgumentType.integer(0, 5))
                                .executes(ProfessionCommand::setLevel)
                            )
                        )
                    )
                )

                // /profession get <jogador> <profissão>
                .then(Commands.literal("get")
                    .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("profession", StringArgumentType.word())
                            .suggests(PROFESSION_SUGGESTIONS)
                            .executes(ProfessionCommand::getLevel)
                        )
                    )
                )

                // /profession check <jogador>
                .then(Commands.literal("check")
                    .then(Commands.argument("player", EntityArgument.player())
                        .executes(ProfessionCommand::checkAll)
                    )
                )

                // /profession reload - Recarrega a config
                .then(Commands.literal("reload")
                    .executes(ProfessionCommand::reloadConfig)
                )
        );
    }

    /**
     * Recarrega a configuração de bloqueios
     */
    private static int reloadConfig(CommandContext<CommandSourceStack> context) {
        try {
            net.haruzinho.Limiar.aptitude.ProfessionBlockConfig.reload();
            context.getSource().sendSuccess(() ->
                Component.literal("§a✓ Configuração de profissões recarregada!"),
                true
            );
            return 1;
        } catch (Exception e) {
            context.getSource().sendFailure(Component.literal("§cErro ao recarregar: " + e.getMessage()));
            return 0;
        }
    }

    /**
     * Define o nível de uma profissão
     */
    private static int setLevel(CommandContext<CommandSourceStack> context) {
        try {
            ServerPlayer player = EntityArgument.getPlayer(context, "player");
            String professionId = StringArgumentType.getString(context, "profession");
            int level = IntegerArgumentType.getInteger(context, "level");

            ProfessionType profession = ProfessionType.fromId(professionId);
            if (profession == null) {
                context.getSource().sendFailure(Component.literal("§cProfissão inválida!"));
                return 0;
            }

            ProfessionHelper.setLevel(player, profession, level);

            context.getSource().sendSuccess(() ->
                Component.literal("§a" + profession.getColoredName() + " §ado jogador §e" + player.getName().getString() +
                                  " §adefinido para §6Nível " + level),
                true
            );

            player.displayClientMessage(
                Component.literal("§aSua profissão " + profession.getColoredName() + " §afoi definida para §6Nível " + level),
                false
            );

            return 1;
        } catch (Exception e) {
            context.getSource().sendFailure(Component.literal("§cErro ao definir profissão: " + e.getMessage()));
            return 0;
        }
    }

    /**
     * Consulta o nível de uma profissão
     */
    private static int getLevel(CommandContext<CommandSourceStack> context) {
        try {
            ServerPlayer player = EntityArgument.getPlayer(context, "player");
            String professionId = StringArgumentType.getString(context, "profession");

            ProfessionType profession = ProfessionType.fromId(professionId);
            if (profession == null) {
                context.getSource().sendFailure(Component.literal("§cProfissão inválida!"));
                return 0;
            }

            int level = ProfessionHelper.getLevel(player, profession);

            context.getSource().sendSuccess(() ->
                Component.literal(profession.getColoredName() + " §ede §e" + player.getName().getString() +
                                  "§7: §6Nível " + level + "/" + ProfessionType.MAX_LEVEL),
                false
            );

            return level;
        } catch (Exception e) {
            context.getSource().sendFailure(Component.literal("§cErro ao consultar profissão: " + e.getMessage()));
            return 0;
        }
    }

    /**
     * Mostra todas as profissões do jogador
     */
    private static int checkAll(CommandContext<CommandSourceStack> context) {
        try {
            ServerPlayer player = EntityArgument.getPlayer(context, "player");

            context.getSource().sendSuccess(() ->
                Component.literal("§6§l=== Profissões de " + player.getName().getString() + " ==="),
                false
            );

            for (ProfessionType profession : ProfessionType.values()) {
                int level = ProfessionHelper.getLevel(player, profession);
                context.getSource().sendSuccess(() ->
                    Component.literal(profession.getColoredName() + "§7: §6Nível " + level + "/" + ProfessionType.MAX_LEVEL),
                    false
                );
            }

            return 1;
        } catch (Exception e) {
            context.getSource().sendFailure(Component.literal("§cErro ao consultar profissões: " + e.getMessage()));
            return 0;
        }
    }
}





