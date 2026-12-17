package es.romanlife.core;

import es.romanlife.core.protection.ProtectionEvents;
import es.romanlife.core.protection.command.RomanCommand;
import es.romanlife.core.protection.config.ProtectionConfig;
import es.romanlife.core.protection.item.ProtectionItems;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(RomanLifeCore.MOD_ID)
public final class RomanLifeCore {
    public static final String MOD_ID = "romanlife";

    public RomanLifeCore() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ProtectionItems.ITEMS.register(modBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ProtectionConfig.SPEC);
        MinecraftForge.EVENT_BUS.register(new ProtectionEvents());
        MinecraftForge.EVENT_BUS.register(new RomanCommand());
    }
}
