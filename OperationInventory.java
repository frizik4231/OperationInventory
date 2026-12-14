package ua.operationinventory;

import net.minecraftforge.fml.common.Mod;
import ua.operationinventory.network.NetworkHandler;

@Mod(OperationInventory.MOD_ID)
public final class OperationInventory {
    public static final String MOD_ID = "operationinventory";
    public OperationInventory() { NetworkHandler.register(); }
}
