package ua.operationinventory.inventory;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import ua.operationinventory.OperationInventory;

/** Default footprint rules. Datapack item tags can override these defaults. */
public final class Footprints {
    private Footprints() {}
    public static int[] of(ItemStack stack) {
        if (stack.isEmpty()) return new int[]{1,1};
        String id = stack.getItem().builtInRegistryHolder().key().location().toString();
        if (stack.getTags().anyMatch(t -> t.location().equals(new ResourceLocation(OperationInventory.MOD_ID, "footprint_2x2")))) return new int[]{2,2};
        if (stack.getTags().anyMatch(t -> t.location().equals(new ResourceLocation(OperationInventory.MOD_ID, "footprint_2x1")))) return new int[]{2,1};
        if (stack.getTags().anyMatch(t -> t.location().equals(new ResourceLocation(OperationInventory.MOD_ID, "footprint_1x2")))) return new int[]{1,2};
        if (id.contains("bow") || id.contains("crossbow") || id.contains("trident")) return new int[]{2,2};
        if (id.contains("sword") || id.contains("pickaxe") || id.contains("axe") || id.contains("shovel") || id.contains("hoe") || id.contains("potion")) return new int[]{1,2};
        if (id.contains("shield") || id.contains("bucket") || id.contains("spyglass")) return new int[]{2,1};
        return new int[]{1,1};
    }
}
