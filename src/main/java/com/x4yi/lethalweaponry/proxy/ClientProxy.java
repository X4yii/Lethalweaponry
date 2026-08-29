package com.x4yi.lethalweaponry.proxy;
import com.x4yi.lethalweaponry.LethalWeaponry;
import com.x4yi.lethalweaponry.client.gui.GuiConfigScreen;
import com.x4yi.lethalweaponry.client.input.ModKeybinds;
import com.x4yi.lethalweaponry.client.particle.HammerParticleFactory;
import com.x4yi.lethalweaponry.command.ConfigReloadCommand;
import com.x4yi.lethalweaponry.init.ModItems;
import com.x4yi.lethalweaponry.capability.IBleedingCapability;
import com.x4yi.lethalweaponry.network.PacketBloodPactVisual;
import com.x4yi.lethalweaponry.client.particle.AOEParticleSpawner;
import com.x4yi.lethalweaponry.client.gui.overlay.GuiSkillOverlay;
import com.x4yi.lethalweaponry.config.WarHammerConfig;
import com.x4yi.lethalweaponry.config.KatanaConfig;
import com.x4yi.lethalweaponry.config.ServerConfig;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleSimpleAnimated;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.command.ICommandManager;
import net.minecraft.command.ServerCommandManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import com.x4yi.lethalweaponry.entity.EntityChainBlade;
import com.x4yi.lethalweaponry.client.render.RenderChainBlade;
import com.x4yi.lethalweaponry.entity.EntityEssenceOrb;
import com.x4yi.lethalweaponry.client.render.entity.RenderEssenceOrb;
import com.x4yi.lethalweaponry.entity.EntityHealingOrb;
import com.x4yi.lethalweaponry.client.render.entity.RenderHealingOrb;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
public class ClientProxy extends CommonProxy {
    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MinecraftForge.EVENT_BUS.register(this);
        ModKeybinds.register();
        RenderingRegistry.registerEntityRenderingHandler(EntityChainBlade.class, manager -> new RenderChainBlade(manager, ModItems.chainblade_projectile));
        RenderingRegistry.registerEntityRenderingHandler(EntityEssenceOrb.class, new RenderEssenceOrb.Factory());
        RenderingRegistry.registerEntityRenderingHandler(EntityHealingOrb.class, new RenderHealingOrb.Factory());
        try {
            java.lang.reflect.Field field;
            try {
                field = net.minecraft.client.Minecraft.class.getDeclaredField("defaultResourcePacks");
            } catch (NoSuchFieldException e) {
                field = net.minecraft.client.Minecraft.class.getDeclaredField("field_110449_ao");
            }
            field.setAccessible(true);
            java.util.List<net.minecraft.client.resources.IResourcePack> packs =
                (java.util.List<net.minecraft.client.resources.IResourcePack>) field.get(net.minecraftforge.fml.client.FMLClientHandler.instance().getClient());
            packs.add(new com.x4yi.lethalweaponry.client.resources.HammerResourcePack());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        MinecraftForge.EVENT_BUS.register(new com.x4yi.lethalweaponry.client.event.ClientRenderHandler());
        MinecraftForge.EVENT_BUS.register(new com.x4yi.lethalweaponry.client.event.ClientInputHandler());
        MinecraftForge.EVENT_BUS.register(new com.x4yi.lethalweaponry.client.event.ClientTooltipHandler());
        MinecraftForge.EVENT_BUS.register(new com.x4yi.lethalweaponry.client.event.ClientStatusEffectHandler());
        MinecraftForge.EVENT_BUS.register(new com.x4yi.lethalweaponry.client.event.ClientTickHandler());
        MinecraftForge.EVENT_BUS.register(new GuiSkillOverlay());
        MinecraftForge.EVENT_BUS.register(new com.x4yi.lethalweaponry.client.gui.overlay.GuiChainBladeCooldown());
        MinecraftForge.EVENT_BUS.register(new com.x4yi.lethalweaponry.event.MainMenuHandler());
        MinecraftForge.EVENT_BUS.register(ModKeybinds.class);
        registerParticles();
    }
    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);
    }
    @SubscribeEvent
    public void registerModels(ModelRegistryEvent event) {
        for (Item item : ModItems.WARHAMMERS.values()) {
            if (item != null) {
                String domain = item.getRegistryName().getResourceDomain();
                String path = "warhammer/" + item.getRegistryName().getResourcePath().replace("_", "");
                ModelLoader.setCustomModelResourceLocation(item, 0,
                        new ModelResourceLocation(new net.minecraft.util.ResourceLocation(domain, path), "inventory"));
            }
        }
        for (Item item : ModItems.KATANAS.values()) {
            if (item != null) {
                String domain = item.getRegistryName().getResourceDomain();
                String path = "katana/" + item.getRegistryName().getResourcePath().replace("_", "");
                ModelLoader.setCustomModelResourceLocation(item, 0,
                        new ModelResourceLocation(new net.minecraft.util.ResourceLocation(domain, path), "inventory"));
            }
        }
        for (Item item : ModItems.SCYTHES.values()) {
            if (item != null) {
                String domain = item.getRegistryName().getResourceDomain();
                String path = "scythe/" + item.getRegistryName().getResourcePath().replace("_", "");
                ModelLoader.setCustomModelResourceLocation(item, 0,
                        new ModelResourceLocation(new net.minecraft.util.ResourceLocation(domain, path), "inventory"));
            }
        }
        for (Item item : ModItems.CHAINBLADES.values()) {
            if (item != null) {
                String domain = item.getRegistryName().getResourceDomain();
                String path = "chainblade/" + item.getRegistryName().getResourcePath().replace("_", "");
                ModelLoader.setCustomModelResourceLocation(item, 0,
                        new ModelResourceLocation(new net.minecraft.util.ResourceLocation(domain, path), "inventory"));
            }
        }
        ModelLoader.setCustomModelResourceLocation(ModItems.chainblade_projectile, 0,
                new ModelResourceLocation(new net.minecraft.util.ResourceLocation(LethalWeaponry.MODID, "chainblade/chainblade_projectile_wood"), "inventory"));
        ModelLoader.setCustomModelResourceLocation(ModItems.chainblade_projectile, 1,
                new ModelResourceLocation(new net.minecraft.util.ResourceLocation(LethalWeaponry.MODID, "chainblade/chainblade_projectile_stone"), "inventory"));
        ModelLoader.setCustomModelResourceLocation(ModItems.chainblade_projectile, 2,
                new ModelResourceLocation(new net.minecraft.util.ResourceLocation(LethalWeaponry.MODID, "chainblade/chainblade_projectile_iron"), "inventory"));
        ModelLoader.setCustomModelResourceLocation(ModItems.chainblade_projectile, 3,
                new ModelResourceLocation(new net.minecraft.util.ResourceLocation(LethalWeaponry.MODID, "chainblade/chainblade_projectile_gold"), "inventory"));
        ModelLoader.setCustomModelResourceLocation(ModItems.chainblade_projectile, 4,
                new ModelResourceLocation(new net.minecraft.util.ResourceLocation(LethalWeaponry.MODID, "chainblade/chainblade_projectile_diamond"), "inventory"));
    }
    private void registerParticles() {
        net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().effectRenderer.registerParticle(
                100, new HammerParticleFactory());
    }
    @Override
    public void handleBleedingSync(int entityId, int level) {
        net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().addScheduledTask(() -> {
            if (net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().world == null) return;
            Entity entity = net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().world.getEntityByID(entityId);
            if (entity != null && entity.hasCapability(IBleedingCapability.CAPABILITY, null)) {
                IBleedingCapability cap = entity.getCapability(IBleedingCapability.CAPABILITY, null);
                if (cap != null) {
                    cap.getBleedingEffect().setLevel(level);
                }
            }
        });
    }
    @Override
    public void handleBloodPactVisual(int playerEntityId, int[] targetEntityIds, boolean active) {
        net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().addScheduledTask(() -> {
            if (active) {
                PacketBloodPactVisual.addVisual(playerEntityId, targetEntityIds);
            } else {
                PacketBloodPactVisual.removeVisual(playerEntityId);
            }
        });
    }
    @Override
    public void handleAOEParticleSpawn(double posX, double posY, double posZ, float radius, int particleCount) {
        net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().addScheduledTask(() -> {
            if (net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().world == null) return;
            Vec3d center = new Vec3d(posX, posY, posZ);
            AOEParticleSpawner.spawnAOEParticles(net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().world, center, radius, particleCount);
        });
    }
    @Override
    public void handleConfigSync(String itemsJson, String serverJson, String enchantsJson, String compatJson) {
        net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().addScheduledTask(() -> {
            try {
                JsonObject itemsObj = new JsonParser().parse(itemsJson).getAsJsonObject();
                JsonObject serverObj = new JsonParser().parse(serverJson).getAsJsonObject();
                WarHammerConfig.parse(itemsObj);
                KatanaConfig.parse(itemsObj);
                com.x4yi.lethalweaponry.config.ScytheConfig.parse(itemsObj);
                com.x4yi.lethalweaponry.config.ChainBladeConfig.parse(itemsObj);
                ServerConfig.parse(serverObj);
                if (enchantsJson != null && !enchantsJson.isEmpty()) {
                    JsonObject enchantsObj = new JsonParser().parse(enchantsJson).getAsJsonObject();
                    com.x4yi.lethalweaponry.config.EnchantmentConfig.parse(enchantsObj);
                }
                if (compatJson != null && !compatJson.isEmpty()) {
                    JsonObject compatObj = new JsonParser().parse(compatJson).getAsJsonObject();
                    com.x4yi.lethalweaponry.config.CompatConfig.loadFromJson(compatObj);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
    @Override
    public void handleFatalityVisual(int targetEntityId) {
        net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().addScheduledTask(() -> {
            net.minecraft.client.multiplayer.WorldClient world = net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().world;
            if (world == null) return;
            Entity entity = world.getEntityByID(targetEntityId);
            if (entity != null) {
                com.x4yi.lethalweaponry.client.particle.ParticleFatalitySlash slash =
                    new com.x4yi.lethalweaponry.client.particle.ParticleFatalitySlash(
                        world,
                        entity.posX,
                        entity.posY + entity.height / 2.0f,
                        entity.posZ,
                        entity.width,
                        entity.height
                    );
                net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().effectRenderer.addEffect(slash);
                world.playSound(entity.posX, entity.posY, entity.posZ, com.x4yi.lethalweaponry.init.ModSounds.FATALITY_TEAR, net.minecraft.util.SoundCategory.PLAYERS, 2.0f, 0.8f, false);
                world.playSound(entity.posX, entity.posY, entity.posZ, com.x4yi.lethalweaponry.init.ModSounds.FATALITY_TEAR, net.minecraft.util.SoundCategory.PLAYERS, 2.0f, 1.2f, false);
            }
        });
    }
    @Override
    public void handleDevolutionVisual(int targetEntityId) {
        net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().addScheduledTask(() -> {
            net.minecraft.client.multiplayer.WorldClient world = net.minecraftforge.fml.client.FMLClientHandler.instance().getClient().world;
            if (world == null) return;
            Entity entity = world.getEntityByID(targetEntityId);
            if (entity != null) {
                for (int i = 0; i < 15; i++) {
                    double offsetX = (world.rand.nextDouble() - 0.5) * entity.width;
                    double offsetY = world.rand.nextDouble() * entity.height;
                    double offsetZ = (world.rand.nextDouble() - 0.5) * entity.width;
                    world.spawnParticle(net.minecraft.util.EnumParticleTypes.SPELL_WITCH,
                        entity.posX + offsetX, entity.posY + offsetY, entity.posZ + offsetZ,
                        0.0D, 0.1D, 0.0D);
                    world.spawnParticle(net.minecraft.util.EnumParticleTypes.VILLAGER_ANGRY,
                        entity.posX + offsetX, entity.posY + offsetY + 0.5D, entity.posZ + offsetZ,
                        0.0D, 0.0D, 0.0D);
                }
                world.playSound(entity.posX, entity.posY, entity.posZ,
                    net.minecraft.init.SoundEvents.ENTITY_ZOMBIE_VILLAGER_CURE,
                    net.minecraft.util.SoundCategory.HOSTILE, 1.0f, 1.5f, false);
            }
        });
    }
}