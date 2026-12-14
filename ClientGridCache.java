package ua.operationinventory.client;

import net.minecraft.nbt.CompoundTag;

public final class ClientGridCache { private static CompoundTag data=new CompoundTag(); private ClientGridCache(){} public static void set(CompoundTag value){data=value.copy();} public static CompoundTag get(){return data;} }
