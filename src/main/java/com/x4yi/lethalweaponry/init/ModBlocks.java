package com.x4yi.lethalweaponry.init;
import com.x4yi.lethalweaponry.LethalWeaponry;
import com.x4yi.lethalweaponry.block.BlockLethalForge;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraftforge.client.model.ModelLoader;
import java.util.ArrayList;
import java.util.List;
@Mod.EventBusSubscriber(modid = LethalWeaponry.MODID)
public class ModBlocks {
    public static final List<Block> BLOCKS = new ArrayList<>();
    public static final BlockLethalForge LETHAL_FORGE = new BlockLethalForge();
    @SubscribeEvent
    public static void onBlockRegister(RegistryEvent.Register<Block> event) {
        event.getRegistry().registerAll(LETHAL_FORGE);
    }
    @SubscribeEvent
    public static void onItemRegister(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(new ItemBlock(LETHAL_FORGE).setRegistryName(LETHAL_FORGE.getRegistryName()));
    }
    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void onModelRegister(ModelRegistryEvent event) {
        ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(LETHAL_FORGE), 0, new ModelResourceLocation(LETHAL_FORGE.getRegistryName(), "inventory"));
    }
}