package com.x4yi.lethalweaponry.client.input;
import com.x4yi.lethalweaponry.LethalWeaponry;
import com.x4yi.lethalweaponry.client.gui.GuiConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;
public class ModKeybinds {
    public static final KeyBinding OPEN_CONFIG = new KeyBinding(
            "key." + LethalWeaponry.MODID + ".open_config",
            Keyboard.KEY_APOSTROPHE,
            "key.category." + LethalWeaponry.MODID
    );
    public static void register() {
        ClientRegistry.registerKeyBinding(OPEN_CONFIG);
    }
    @SubscribeEvent
    public static void onKeyInput(InputEvent.KeyInputEvent event) {
        if (OPEN_CONFIG.isPressed()) {
            Minecraft mc = net.minecraftforge.fml.client.FMLClientHandler.instance().getClient();
            if (mc.currentScreen == null) {
                mc.displayGuiScreen(new GuiConfigScreen(null));
            }
        }
    }
}