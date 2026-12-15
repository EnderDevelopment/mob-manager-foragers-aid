package com.enderdev.villagerworkers;

import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.bus.EventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod("villagerworkers")
public class VillagerWorkers {
    public static final String MODID = "villagerworkers";
    public static final Logger LOGGER = LogUtils.getLogger();

    public VillagerWorkers(FMLJavaModLoadingContext context) {
        EventBus modBus = context.getModEventBus();
        ModRegistry.register(modBus);
    }
}
