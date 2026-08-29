package com.x4yi.lethalweaponry.proxy;
import com.x4yi.lethalweaponry.event.handler.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
public class CommonProxy {
    public void preInit(FMLPreInitializationEvent event) {
    }
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new StatusEffectHandler());
        MinecraftForge.EVENT_BUS.register(new ScytheCombatHandler());
        MinecraftForge.EVENT_BUS.register(new ChainBladeCombatHandler());
        MinecraftForge.EVENT_BUS.register(new SkybreakerCombatHandler());
        MinecraftForge.EVENT_BUS.register(new KatanaCombatHandler());
        MinecraftForge.EVENT_BUS.register(new com.x4yi.lethalweaponry.event.handler.EnchantmentClampHandler());
        if (net.minecraftforge.fml.common.Loader.isModLoaded("srparasites")) {
            MinecraftForge.EVENT_BUS.register(new EnchantmentCombatHandler());
        }
    }
    public void postInit(FMLPostInitializationEvent event) {
        com.x4yi.lethalweaponry.crafting.HammerRecipeManager.loadRecipes();
    }
    public void serverStarting(FMLServerStartingEvent event) {
        net.minecraft.command.ServerCommandManager manager = (net.minecraft.command.ServerCommandManager) event.getServer().getCommandManager();
        manager.registerCommand(new com.x4yi.lethalweaponry.command.ConfigReloadCommand());
    }
    public void handleBleedingSync(int entityId, int level) {
    }
    public void handleBloodPactVisual(int playerEntityId, int[] targetEntityIds, boolean active) {
    }
    public void handleAOEParticleSpawn(double posX, double posY, double posZ, float radius, int particleCount) {
    }
    public void handleConfigSync(String itemsJson, String serverJson, String enchantsJson, String compatJson) {
    }
    public void handleFatalityVisual(int targetEntityId) {
    }
    public void handleDevolutionVisual(int targetEntityId) {
    }
}