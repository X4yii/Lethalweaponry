package com.x4yi.lethalweaponry.compat;
import net.minecraftforge.fml.common.Loader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
public class BetterCombatCompat {
    private static boolean isLoaded = false;
    private static Field randomCritsField = null;
    private static net.minecraftforge.common.capabilities.Capability<?> tutoCap = null;
    private static Method getOffhandCooldownMethod = null;
    private static Method setOffhandCooldownMethod = null;
    private static Method syncMethod = null;
    private static Method onMouseRightClickMethod = null;
    public static void init() {
        if (Loader.isModLoaded("bettercombatmod")) {
            isLoaded = true;
            try {
                Class<?> cfgClass = Class.forName("bettercombat.mod.util.ConfigurationHandler");
                randomCritsField = cfgClass.getDeclaredField("randomCrits");
                Field whiteArrayField = cfgClass.getDeclaredField("itemClassWhiteArray");
                whiteArrayField.setAccessible(true);
                Class<?>[] oldArray = (Class<?>[]) whiteArrayField.get(null);
                boolean hammerAdded = false;
                boolean scytheAdded = false;
                boolean katanaAdded = false;
                for (Class<?> clazz : oldArray) {
                    if (clazz == com.x4yi.lethalweaponry.item.base.ItemHammer.class) {
                        hammerAdded = true;
                    }
                    if (clazz == com.x4yi.lethalweaponry.item.scythe.ScytheItem.class) {
                        scytheAdded = true;
                    }
                    if (clazz == com.x4yi.lethalweaponry.item.katana.KatanaItem.class) {
                        katanaAdded = true;
                    }
                }
                int toAdd = (hammerAdded ? 0 : 1) + (scytheAdded ? 0 : 1) + (katanaAdded ? 0 : 1);
                if (toAdd > 0) {
                    Class<?>[] newArray = new Class<?>[oldArray.length + toAdd];
                    System.arraycopy(oldArray, 0, newArray, 0, oldArray.length);
                    int idx = oldArray.length;
                    if (!hammerAdded) {
                        newArray[idx++] = com.x4yi.lethalweaponry.item.base.ItemHammer.class;
                    }
                    if (!scytheAdded) {
                        newArray[idx++] = com.x4yi.lethalweaponry.item.scythe.ScytheItem.class;
                    }
                    if (!katanaAdded) {
                        newArray[idx++] = com.x4yi.lethalweaponry.item.katana.KatanaItem.class;
                    }
                    whiteArrayField.set(null, newArray);
                }
                Class<?> ehClass = Class.forName("bettercombat.mod.handler.EventHandlers");
                Field capField = ehClass.getDeclaredField("TUTO_CAP");
                capField.setAccessible(true);
                tutoCap = (net.minecraftforge.common.capabilities.Capability<?>) capField.get(null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    public static boolean isLoaded() {
        return isLoaded;
    }
    public static boolean isRandomCritsEnabled() {
        if (isLoaded && randomCritsField != null) {
            try {
                return randomCritsField.getBoolean(null);
            } catch (Exception e) {
                return false;
            }
        }
        return false;
    }
    private static void cacheCapMethods(Object capInstance) {
        if (getOffhandCooldownMethod == null && capInstance != null) {
            try {
                Class<?> clazz = capInstance.getClass();
                getOffhandCooldownMethod = clazz.getMethod("getOffhandCooldown");
                setOffhandCooldownMethod = clazz.getMethod("setOffhandCooldown", int.class);
                syncMethod = clazz.getMethod("sync");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    public static int getOffhandCooldown(net.minecraft.entity.player.EntityPlayer player) {
        if (isLoaded && tutoCap != null && player.hasCapability(tutoCap, null)) {
            try {
                Object capInstance = player.getCapability(tutoCap, null);
                if (capInstance != null) {
                    cacheCapMethods(capInstance);
                    if (getOffhandCooldownMethod != null) {
                        return (int) getOffhandCooldownMethod.invoke(capInstance);
                    }
                }
            } catch (Exception e) {
            }
        }
        return 0;
    }
    public static void setOffhandCooldown(net.minecraft.entity.player.EntityPlayer player, int ticks) {
        if (isLoaded && tutoCap != null && player.hasCapability(tutoCap, null)) {
            try {
                Object capInstance = player.getCapability(tutoCap, null);
                if (capInstance != null) {
                    cacheCapMethods(capInstance);
                    if (setOffhandCooldownMethod != null && syncMethod != null) {
                        setOffhandCooldownMethod.invoke(capInstance, ticks);
                        if (!player.world.isRemote) {
                            syncMethod.invoke(capInstance);
                        }
                    }
                }
            } catch (Exception e) {
            }
        }
    }
    @net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
    public static void invokeOffhandAttack() {
        if (isLoaded) {
            try {
                if (onMouseRightClickMethod == null) {
                    Class<?> clazz = Class.forName("bettercombat.mod.client.handler.EventHandlersClient");
                    onMouseRightClickMethod = clazz.getMethod("onMouseRightClick");
                }
                onMouseRightClickMethod.invoke(null);
            } catch (Exception e) {
            }
        }
    }
}