package ua.operationinventory.inventory;

/** Grid dimensions occupied by an item. */
public record ItemFootprint(int width, int height) {
    public ItemFootprint {
        if (width < 1 || height < 1) throw new IllegalArgumentException("Footprint must be positive");
    }
}
