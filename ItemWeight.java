package ua.operationinventory.inventory;

import net.minecraft.world.item.ItemStack;

/** Approximate gameplay mass in kilograms; configurable item overrides can be added later. */
public final class ItemWeight {
    private ItemWeight() {}
    public static double of(ItemStack stack) {
        if (stack.isEmpty()) return 0.0;
        String id = stack.getItem().builtInRegistryHolder().key().location().toString();
        double unit = 0.25;
        if (id.contains("sword") || id.contains("axe") || id.contains("pickaxe") || id.contains("trident")) unit = 1.2;
        else if (id.contains("bow") || id.contains("crossbow") || id.contains("shield")) unit = 1.5;
        else if (id.contains("armor") || id.contains("helmet") || id.contains("chestplate") || id.contains("leggings") || id.contains("boots")) unit = 2.0;
        else if (id.contains("bucket")) unit = 1.0;
        else if (id.contains("potion")) unit = 0.5;
        else if (id.contains("arrow") || id.contains("snowball") || id.contains("egg")) unit = 0.03;
        else if (stack.isEdible()) unit = 0.2;
        return Math.round(unit * stack.getCount() * 100.0) / 100.0;
    }
}
