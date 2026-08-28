package com.x4yi.lethalweaponry;
import com.x4yi.lethalweaponry.config.ConfigManager;
import com.x4yi.lethalweaponry.config.ServerConfig;
import com.x4yi.lethalweaponry.init.ModCapabilities;
import com.x4yi.lethalweaponry.network.ModNetworkHandler;
import com.x4yi.lethalweaponry.proxy.CommonProxy;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
@Mod(modid = LethalWeaponry.MODID, name = "LethalWeaponry", version = LethalWeaponry.VERSION, guiFactory = "com.x4yi.lethalweaponry.client.gui.GuiFactory", dependencies = "required-after:x4ui;after:srparasites")
public class LethalWeaponry {
    @Mod.Instance(LethalWeaponry.MODID)
    public static LethalWeaponry instance;
    public static final String MODID = "lethalweaponry";
    public static final String NAME = "LethalWeaponry";
    public static final String VERSION = "r1.0b10";
    @SidedProxy(clientSide = "com.x4yi.lethalweaponry.proxy.ClientProxy", serverSide = "com.x4yi.lethalweaponry.proxy.CommonProxy")
    public static CommonProxy proxy;
    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModCapabilities.register();
        com.x4yi.lethalweaponry.init.ModEntities.registerEntities();
        ConfigManager.init(event);
        ServerConfig.load();
        ModNetworkHandler.init();
        net.minecraftforge.fml.common.network.NetworkRegistry.INSTANCE.registerGuiHandler(this, new com.x4yi.lethalweaponry.network.ModGuiHandler());
        proxy.preInit(event);
        if (event.getSide() == net.minecraftforge.fml.relauncher.Side.CLIENT) {
            com.x4yi.lethalweaponry.util.UpdateChecker.check();
        }
    }
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
        MinecraftForge.EVENT_BUS.register(new com.x4yi.lethalweaponry.event.handler.WarHammerCombatHandler());
    }
    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
        com.x4yi.lethalweaponry.compat.BetterCombatCompat.init();
        if (com.x4yi.lethalweaponry.compat.BetterCombatCompat.isLoaded()) {
            MinecraftForge.EVENT_BUS.register(new com.x4yi.lethalweaponry.event.handler.BetterCombatEventHandler());
        }
    }
    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        proxy.serverStarting(event);
    }
}