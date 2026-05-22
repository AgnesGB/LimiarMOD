package net.haruzinho.Limiar.command;

import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "limiarsmp")
public class CommandRegistry {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        ProfessionCommand.register(event.getDispatcher());
        SwordUpgradeCommand.register(event.getDispatcher());
    }
}





