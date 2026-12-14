package ua.operationinventory.inventory;

public enum ContainerType {
    VEST("vest", "UK ASSAULT VEST", 6, 4),
    BACKPACK("backpack", "BACKPACK", 6, 5),
    PANTS("pants", "CARGO PANTS", 4, 3);
    public final String id, title; public final int columns, rows;
    ContainerType(String id, String title, int columns, int rows) { this.id=id; this.title=title; this.columns=columns; this.rows=rows; }
    public static ContainerType byId(String id) { for (ContainerType t: values()) if(t.id.equals(id)) return t; return null; }
}
