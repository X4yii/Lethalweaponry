package com.x4yi.lethalweaponry.event.handler;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ScytheCombatHandler {

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (!event.getEntityLiving().world.isRemote && event.getSource().getTrueSource() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getSource().getTrueSource();
            net.minecraft.item.ItemStack stack = player.getHeldItemMainhand();
            if (!stack.isEmpty() && stack.getItem() instanceof com.x4yi.lethalweaponry.item.scythe.ScytheItem) {
                com.x4yi.lethalweaponry.config.ScytheConfig.ScytheMaterialEntry entry = com.x4yi.lethalweaponry.config.ScytheConfig.getMaterial(((com.x4yi.lethalweaponry.item.scythe.ScytheItem) stack.getItem()).getMaterialName());
                if (entry != null && com.x4yi.lethalweaponry.config.ServerConfig.scytheEnableEssence) {
                    com.x4yi.lethalweaponry.entity.EntityEssenceOrb orb = new com.x4yi.lethalweaponry.entity.EntityEssenceOrb(
                            player.world, 
                            event.getEntityLiving().posX, 
                            event.getEntityLiving().posY + event.getEntityLiving().height / 2.0, 
                            event.getEntityLiving().posZ, 
                            entry.scythe.essencePerHit * 3 // Bonus for killing!
                    );
                    player.world.spawnEntity(orb);
                }
            }
        }
    }

    @SubscribeEvent
    public void onLivingKnockBack(LivingKnockBackEvent event) {
        if (event.getAttacker() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getAttacker();
            net.minecraft.item.ItemStack stack = player.getHeldItemMainhand();
            if (!stack.isEmpty() && stack.getItem() instanceof com.x4yi.lethalweaponry.item.scythe.ScytheItem) {
                com.x4yi.lethalweaponry.item.scythe.ScytheItem scythe = (com.x4yi.lethalweaponry.item.scythe.ScytheItem) stack.getItem();
                com.x4yi.lethalweaponry.config.ScytheConfig.ScytheMaterialEntry entry = com.x4yi.lethalweaponry.config.ScytheConfig.getMaterial(scythe.getMaterialName());
                float mult = entry != null ? entry.scythe.knockbackMultiplier : 0.0f;
                mult *= com.x4yi.lethalweaponry.config.ServerConfig.scytheKnockbackMultiplier;
                
                if (mult <= 0.001f) {
                    event.setCanceled(true);
                } else {
                    event.setStrength(event.getStrength() * mult);
                }
            }
        }
    }
}
