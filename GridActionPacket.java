package ua.operationinventory.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public record GridActionPacket(int action,String container,int index,int slot,int x,int y) {
    public static void encode(GridActionPacket p,FriendlyByteBuf b){b.writeVarInt(p.action);b.writeUtf(p.container);b.writeVarInt(p.index);b.writeVarInt(p.slot);b.writeVarInt(p.x);b.writeVarInt(p.y);}
    public static GridActionPacket decode(FriendlyByteBuf b){return new GridActionPacket(b.readVarInt(),b.readUtf(32),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt());}
    public static void handle(GridActionPacket p,Supplier<NetworkEvent.Context> ctx){NetworkEvent.Context c=ctx.get();c.enqueueWork(()->{if(c.getSender() instanceof ServerPlayer player){if(p.action==3)NetworkHandler.sync(player);else NetworkHandler.action(player,p.action,p.container,p.index,p.slot,p.x,p.y);}});c.setPacketHandled(true);}
}
