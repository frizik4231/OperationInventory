package ua.operationinventory.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;
import ua.operationinventory.OperationInventory;
import ua.operationinventory.client.gui.TacticalInventoryScreen;
import ua.operationinventory.network.GridActionPacket;
import ua.operationinventory.network.NetworkHandler;

@Mod.EventBusSubscriber(modid=OperationInventory.MOD_ID,value=Dist.CLIENT)
public final class ClientEvents {
 public static final KeyMapping OPEN_INVENTORY=new KeyMapping("key.operationinventory.open",KeyConflictContext.IN_GAME,InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_I,"key.categories.operationinventory");
 private ClientEvents(){}
 @Mod.EventBusSubscriber(modid=OperationInventory.MOD_ID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT) public static class ModBusEvents { @SubscribeEvent public static void registerKeys(RegisterKeyMappingsEvent e){e.register(OPEN_INVENTORY);} }
 @SubscribeEvent public static void onClientTick(TickEvent.ClientTickEvent e){if(e.phase!=TickEvent.Phase.END)return;Minecraft mc=Minecraft.getInstance();while(OPEN_INVENTORY.consumeClick()){if(mc.player!=null&&mc.screen==null){NetworkHandler.CHANNEL.sendToServer(new GridActionPacket(3,"vest",-1,-1,0,0));mc.setScreen(new TacticalInventoryScreen());}}}
}
