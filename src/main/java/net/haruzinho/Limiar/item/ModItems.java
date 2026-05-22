package net.haruzinho.Limiar.item;

import net.haruzinho.Limiar.LimiarMod;
import net.minecraft.world.item.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, LimiarMod.MOD_ID);

    public static Item.Properties defaultProperties() {
        //historically used to add to occultism tab
        return new Item.Properties();
    }

    //items



    public static void register(IEventBus eventBus){
        ITEMS.register(eventBus);
    }



}




