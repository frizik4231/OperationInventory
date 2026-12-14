package ua.operationinventory.inventory;

import java.util.Objects;

/** One item placed in a tactical grid. The item id is a stable logical key, not a registry id. */
public record GridEntry(String id, String displayName, ItemFootprint footprint, int x, int y) {
    public GridEntry {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(displayName, "displayName");
        Objects.requireNonNull(footprint, "footprint");
        if (id.isBlank() || displayName.isBlank()) throw new IllegalArgumentException("Item id/name cannot be blank");
        if (x < 0 || y < 0) throw new IllegalArgumentException("Grid position cannot be negative");
    }

    public GridEntry at(int newX, int newY) {
        return new GridEntry(id, displayName, footprint, newX, newY);
    }
}
