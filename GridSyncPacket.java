package ua.operationinventory.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import ua.operationinventory.client.ClientGridCache;
import java.util.function.Supplier;

public record GridSyncPacket(CompoundTag data) {
    public static void encode(GridSyncPacket p,FriendlyByteBuf b){b.writeNbt(p.data);}
    public static GridSyncPacket decode(FriendlyByteBuf b){CompoundTag n=b.readNbt();return new GridSyncPacket(n==null?new CompoundTag():n);}
    public static void handle(GridSyncPacket p,Supplier<NetworkEvent.Context> ctx){NetworkEvent.Context c=ctx.get();c.enqueueWork(()->ClientGridCache.set(p.data));c.setPacketHandled(true);}
}
