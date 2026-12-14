package ua.operationinventory.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import ua.operationinventory.OperationInventory;
import ua.operationinventory.inventory.ContainerType;
import ua.operationinventory.inventory.PlayerGridData;

public final class NetworkHandler {
    private static final String VERSION="1";
    public static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation(OperationInventory.MOD_ID,"main"),()->VERSION,VERSION::equals,VERSION::equals);
    private static boolean registered=false; private NetworkHandler() {}
    public static void register() { if(registered)return; registered=true; int id=0;
        CHANNEL.messageBuilder(GridActionPacket.class,id++).encoder(GridActionPacket::encode).decoder(GridActionPacket::decode).consumerMainThread(GridActionPacket::handle).add();
        CHANNEL.messageBuilder(GridSyncPacket.class,id++).encoder(GridSyncPacket::encode).decoder(GridSyncPacket::decode).consumerMainThread(GridSyncPacket::handle).add();
    }
    public static void sync(ServerPlayer player) { CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new GridSyncPacket(PlayerGridData.snapshot(player))); }
    public static void action(ServerPlayer player, int action, String container, int index, int slot, int x, int y) {
        ContainerType type=ContainerType.byId(container);
        boolean badIndex = action == 4 ? index < 0 : (index < -1 || index > 512);
        if (type == null || x < -1 || x > 64 || y < -1 || y > 64 || slot < -1 || slot >= 36 || badIndex) {
            sync(player);
            return;
        }
        switch(action) {
            case 0 -> PlayerGridData.putFromPlayer(player,type,slot,x,y);
            case 1 -> PlayerGridData.takeToPlayer(player,type,index,slot);
            case 2 -> PlayerGridData.move(player,type,index,x,y);
            case 4 -> PlayerGridData.takeNearbyItem(player,type,index);
            default -> { }
        }
        sync(player);
    }
}
