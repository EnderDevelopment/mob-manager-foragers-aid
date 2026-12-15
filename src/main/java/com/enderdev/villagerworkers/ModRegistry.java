package com.enderdev.villagerworkers;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.bus.EventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRegistry {
    private ModRegistry() {}

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, VillagerWorkers.MODID);

    public static final RegistryObject<Item> CAPTURE_NET = ITEMS.register("capture_net",
            () -> new CaptureNetItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> MINER_CONTRACT = ITEMS.register("miner_contract",
            () -> new JobContractItem(Job.MINER, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> LUMBERJACK_CONTRACT = ITEMS.register("lumberjack_contract",
            () -> new JobContractItem(Job.LUMBERJACK, new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> FARMER_CONTRACT = ITEMS.register("farmer_contract",
            () -> new JobContractItem(Job.FARMER, new Item.Properties().stacksTo(16)));

    public static void register(EventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
                e.accept(CAPTURE_NET.get());
            } else if (e.getTabKey() == CreativeModeTabs.INGREDIENTS) {
                e.accept(MINER_CONTRACT.get());
                e.accept(LUMBERJACK_CONTRACT.get());
                e.accept(FARMER_CONTRACT.get());
            }
        });
        modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(WorkerEvents::registerCallbacks));
    }
}
