package ua.operationinventory.inventory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Logical rectangular inventory. Placement operations are atomic: a failed move changes nothing. */
public final class GridContainer {
    private final int columns;
    private final int rows;
    private final Map<String, GridEntry> entries = new LinkedHashMap<>();

    public GridContainer(int columns, int rows) {
        if (columns < 1 || rows < 1) throw new IllegalArgumentException("Grid dimensions must be positive");
        this.columns = columns;
        this.rows = rows;
    }

    public int columns() { return columns; }
    public int rows() { return rows; }
    public Collection<GridEntry> entries() { return Collections.unmodifiableCollection(entries.values()); }
    public Optional<GridEntry> get(String id) { return Optional.ofNullable(entries.get(id)); }

    public boolean isOccupied(int x, int y) {
        if (!inside(x, y)) return true;
        for (GridEntry entry : entries.values()) {
            if (contains(entry, x, y)) return true;
        }
        return false;
    }

    public Optional<GridEntry> itemAt(int x, int y) {
        return entries.values().stream().filter(entry -> contains(entry, x, y)).findFirst();
    }

    public boolean canPlace(int x, int y, ItemFootprint footprint) {
        if (!insideRect(x, y, footprint)) return false;
        for (int dy = 0; dy < footprint.height(); dy++) {
            for (int dx = 0; dx < footprint.width(); dx++) {
                if (isOccupied(x + dx, y + dy)) return false;
            }
        }
        return true;
    }

    public boolean add(String id, String displayName, ItemFootprint footprint, int x, int y) {
        if (entries.containsKey(id) || !canPlace(x, y, footprint)) return false;
        entries.put(id, new GridEntry(id, displayName, footprint, x, y));
        return true;
    }

    /** Moves an existing entry; the old position is ignored during collision checking. */
    public boolean move(String id, int newX, int newY) {
        GridEntry current = entries.get(id);
        if (current == null || !insideRect(newX, newY, current.footprint())) return false;
        entries.remove(id);
        if (!canPlace(newX, newY, current.footprint())) {
            entries.put(id, current);
            return false;
        }
        entries.put(id, current.at(newX, newY));
        return true;
    }

    public Optional<GridEntry> remove(String id) {
        return Optional.ofNullable(entries.remove(id));
    }

    public int usedCells() {
        return entries.values().stream().mapToInt(e -> e.footprint().width() * e.footprint().height()).sum();
    }

    public int capacity() { return columns * rows; }

    private boolean inside(int x, int y) {
        return x >= 0 && y >= 0 && x < columns && y < rows;
    }

    private boolean insideRect(int x, int y, ItemFootprint footprint) {
        return x >= 0 && y >= 0 && x + footprint.width() <= columns && y + footprint.height() <= rows;
    }

    private static boolean contains(GridEntry entry, int x, int y) {
        return x >= entry.x() && y >= entry.y()
                && x < entry.x() + entry.footprint().width()
                && y < entry.y() + entry.footprint().height();
    }
}
