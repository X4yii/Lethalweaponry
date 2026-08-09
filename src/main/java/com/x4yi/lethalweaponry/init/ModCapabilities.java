package com.x4yi.lethalweaponry.init;
import com.x4yi.lethalweaponry.capability.IBleedingCapability;
import com.x4yi.lethalweaponry.capability.IBloodPactCapability;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
@Mod.EventBusSubscriber(modid = "lethalweaponry")
public class ModCapabilities {
    private static final ResourceLocation BLEEDING_CAP = new ResourceLocation("lethalweaponry", "bleeding");
    private static final ResourceLocation BLOODPACT_CAP = new ResourceLocation("lethalweaponry", "bloodpact");
    private static final ResourceLocation COMBATSTATE_CAP = new ResourceLocation("lethalweaponry", "combatstate");
    public static void register() {
        CapabilityManager.INSTANCE.register(IBleedingCapability.class, new IBleedingCapability.BleedingCapabilityStorage(), IBleedingCapability.BleedingCapability.class);
        CapabilityManager.INSTANCE.register(IBloodPactCapability.class, new IBloodPactCapability.BloodPactCapabilityStorage(), IBloodPactCapability.BloodPactCapability.class);
        CapabilityManager.INSTANCE.register(com.x4yi.lethalweaponry.capability.ICombatStateCapability.class, new com.x4yi.lethalweaponry.capability.ICombatStateCapability.CombatStateCapabilityStorage(), com.x4yi.lethalweaponry.capability.ICombatStateCapability.CombatStateCapability.class);
    }
    @SubscribeEvent
    public static void onAttachEntityCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof EntityLivingBase) {
            event.addCapability(BLEEDING_CAP, new IBleedingCapability.BleedingCapabilityProvider());
            event.addCapability(BLOODPACT_CAP, new IBloodPactCapability.BloodPactCapabilityProvider());
        }
        if (event.getObject() instanceof net.minecraft.entity.player.EntityPlayer) {
            event.addCapability(COMBATSTATE_CAP, new com.x4yi.lethalweaponry.capability.ICombatStateCapability.CombatStateCapabilityProvider());
        }
    }
}