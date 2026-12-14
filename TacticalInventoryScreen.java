package ua.operationinventory.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import ua.operationinventory.client.ClientGridCache;
import ua.operationinventory.inventory.ContainerType;
import ua.operationinventory.inventory.Footprints;
import ua.operationinventory.inventory.ItemWeight;
import ua.operationinventory.network.GridActionPacket;
import ua.operationinventory.network.NetworkHandler;

/** DayZ-inspired three-column UI. All storage changes are sent to and validated by the server. */
public final class TacticalInventoryScreen extends Screen {
    private static final int CELL = 24, GAP = 2, PLAYER_CELL = 24, PLAYER_GAP = 1;
    private ContainerType active = ContainerType.VEST;
    private int gridX, gridY, invX, invY, panelW, leftX, middleX, rightX;
    private int selectedGrid = -1, selectedVanilla = -1;
    private int selectedGridX = -1, selectedGridY = -1;

    public TacticalInventoryScreen() { super(Component.translatable("screen.operationinventory.title")); }

    private void layout() {
        panelW = Math.min(280, (width - 40) / 3);
        int total = panelW * 3 + 16;
        leftX = (width - total) / 2;
        middleX = leftX + panelW + 8;
        rightX = middleX + panelW + 8;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partialTick) {
        renderBackground(g);
        layout();
        int top = 24, panelH = height - 42;
        panel(g, leftX, top, panelW, panelH, "CORPSE / VICINITY");
        g.drawString(font, "VICINITY · DROPPED LOOT", leftX + 10, top + 30, 0xff9aa7b4, false);
        ListTag nearby = ClientGridCache.get().getList("nearby", 10);
        int lootY = top + 45;
        for (int i = 0; i < Math.min(12, nearby.size()); i++) {
            CompoundTag loot = nearby.getCompound(i);
            ItemStack stack = ItemStack.of(loot.getCompound("stack"));
            int rowY = lootY + i * 24;
            g.fill(leftX + 8, rowY, leftX + panelW - 8, rowY + 21, 0xff29333d);
            g.renderOutline(leftX + 8, rowY, panelW - 16, 21, 0xff566575);
            g.renderItem(stack, leftX + 10, rowY + 2);
            g.drawString(font, trim(stack.getHoverName().getString(), panelW - 58), leftX + 34, rowY + 7, 0xffdce3e9, false);
            g.drawString(font, "×" + stack.getCount(), leftX + panelW - 32, rowY + 7, 0xffaeb9c3, false);
        }
        if (nearby.isEmpty()) g.drawString(font, "No dropped items nearby", leftX + 10, top + 50, 0xff697785, false);
        g.drawString(font, "Click loot to store in selected gear", leftX + 10, top + panelH - 18, 0xff788795, false);

        panel(g, middleX, top, panelW, panelH, "HANDS / QUICKBAR");
        g.drawString(font, "HANDS", middleX + 12, top + 34, 0xffd6dde5, false);
        if (minecraft != null && minecraft.player != null) {
            drawEquipmentStatus(g, top + 118);
            ItemStack hand = minecraft.player.getMainHandItem();
            if (!hand.isEmpty()) {
                g.fill(middleX + 12, top + 52, middleX + 66, top + 106, 0xff303b47);
                g.renderOutline(middleX + 12, top + 52, 54, 54, 0xff758494);
                g.renderItem(hand, middleX + 29, top + 69);
                g.drawString(font, trim(hand.getHoverName().getString(), panelW - 24), middleX + 76, top + 70, 0xffffffff, false);
            } else g.drawString(font, "Empty hands", middleX + 12, top + 55, 0xff9aa7b4, false);
            g.drawString(font, "QUICKBAR", middleX + 12, height - 105, 0xffd6dde5, false);
            for (int i = 0; i < 9; i++) {
                int bx = middleX + 12 + i * 27;
                if (bx + 24 > middleX + panelW - 8) break;
                int color = minecraft.player.getInventory().selected == i ? 0xff66543a : 0xff303b47;
                g.fill(bx, height - 78, bx + 24, height - 54, color);
                g.renderOutline(bx, height - 78, 24, 24, 0xff758494);
                ItemStack stack = minecraft.player.getInventory().getItem(i);
                if (!stack.isEmpty()) { g.renderItem(stack, bx + 4, height - 74); g.renderItemDecorations(font, stack, bx + 4, height - 74); }
                g.drawString(font, Integer.toString(i + 1), bx + 1, height - 89, 0xffaeb9c3, false);
            }
        }

        panel(g, rightX, top, panelW, panelH, "INVENTORY / CLOTHING");
        int tabY = top + 27, tabW = (panelW - 20) / 3;
        ContainerType[] types = ContainerType.values();
        for (int i = 0; i < types.length; i++) {
            int tx = rightX + 10 + i * (tabW + 2);
            g.fill(tx, tabY, tx + tabW, tabY + 20, types[i] == active ? 0xff566b7c : 0xff303a45);
            g.renderOutline(tx, tabY, tabW, 20, 0xff778797);
            g.drawCenteredString(font, types[i].title, tx + tabW / 2, tabY + 6, 0xffffffff);
        }
        g.drawString(font, active.title + " · " + active.columns + "×" + active.rows,
                rightX + 10, top + 54, 0xffd5dde5, false);
        g.drawString(font, String.format(java.util.Locale.ROOT, "LOAD  %.2f kg", totalWeight()),
                rightX + 10, top + 65, 0xffc6a66a, false);
        gridX = rightX + 10; gridY = top + 82;
        drawGrid(g, mx, my);

        int invTop = gridY + active.rows * (CELL + GAP) + 15;
        g.drawString(font, "PLAYER INVENTORY", rightX + 10, invTop, 0xffd5dde5, false);
        invX = rightX + 10; invY = invTop + 14;
        drawPlayerInventory(g);
        if (selectedGrid >= 0 || selectedVanilla >= 0)
            g.drawString(font, "Selected — release over a destination", rightX + 10, height - 31, 0xffffd27a, false);
        g.drawCenteredString(font, title, width / 2, 8, 0xffffffff);
        super.render(g, mx, my, partialTick);
    }

    private void panel(GuiGraphics g, int x, int y, int w, int h, String name) {
        g.fill(x, y, x + w, y + h, 0xe51b2028);
        g.renderOutline(x, y, w, h, 0xff596675);
        g.fill(x, y, x + w, y + 20, 0xff303a46);
        g.drawString(font, name, x + 8, y + 6, 0xffffffff, false);
    }

    private void drawGrid(GuiGraphics g, int mx, int my) {
        for (int y = 0; y < active.rows; y++) for (int x = 0; x < active.columns; x++) {
            int px = gridX + x * (CELL + GAP), py = gridY + y * (CELL + GAP);
            g.fill(px, py, px + CELL, py + CELL, 0xff303a46);
            g.renderOutline(px, py, CELL, CELL, 0xff65717d);
        }
        ListTag list = ClientGridCache.get().getList(active.id, 10);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag e = list.getCompound(i);
            ItemStack stack = ItemStack.of(e.getCompound("stack"));
            int[] fp = Footprints.of(stack);
            int x = e.getInt("x"), y = e.getInt("y");
            int px = gridX + x * (CELL + GAP), py = gridY + y * (CELL + GAP);
            int w = fp[0] * CELL + (fp[0] - 1) * GAP, h = fp[1] * CELL + (fp[1] - 1) * GAP;
            g.fill(px + 1, py + 1, px + w - 1, py + h - 1, selectedGrid == i ? 0xff80613b : 0xff46596b);
            g.renderOutline(px, py, w, h, 0xff9aaaba);
            g.renderItem(stack, px + 3, py + 3);
            g.renderItemDecorations(font, stack, px + 3, py + 3);
            if (stack.isDamageableItem()) {
                int durability = Math.max(0, stack.getMaxDamage() - stack.getDamageValue());
                int barWidth = Math.max(1, w - 4);
                int fill = Math.round(barWidth * (durability / (float) stack.getMaxDamage()));
                int color = durability * 4 < stack.getMaxDamage() ? 0xffbd5148
                        : durability * 2 < stack.getMaxDamage() ? 0xffc69b4e : 0xff6caa72;
                g.fill(px + 2, py + h - 4, px + 2 + barWidth, py + h - 2, 0xff171b20);
                if (fill > 0) g.fill(px + 2, py + h - 4, px + 2 + fill, py + h - 2, color);
            }
            if (w >= 65) g.drawString(font, trim(stack.getHoverName().getString(), w - 25), px + 23, py + 8, 0xffffffff, false);
        }
        if (inside(mx, my, gridX, gridY, active.columns * (CELL + GAP), active.rows * (CELL + GAP))) {
            int x = (mx - gridX) / (CELL + GAP), y = (my - gridY) / (CELL + GAP);
            g.fill(gridX + x * (CELL + GAP), gridY + y * (CELL + GAP), gridX + x * (CELL + GAP) + CELL,
                    gridY + y * (CELL + GAP) + CELL, 0x5537b36b);
        }
    }

    private void drawEquipmentStatus(GuiGraphics g, int y) {
        g.drawString(font, "EQUIPMENT STATUS", middleX + 12, y, 0xffd6dde5, false);
        if (minecraft == null || minecraft.player == null) return;
        String[] names = {"HELMET", "VEST", "PANTS", "BOOTS"};
        int[] slots = {3, 2, 1, 0};
        int cellWidth = Math.max(48, (panelW - 24) / 4);
        for (int i = 0; i < slots.length; i++) {
            ItemStack gear = minecraft.player.getInventory().armor.get(slots[i]);
            int x = middleX + 12 + i * cellWidth;
            g.fill(x, y + 15, x + 44, y + 43, 0xff303a46);
            g.renderOutline(x, y + 15, 44, 28, 0xff65717d);
            if (!gear.isEmpty()) {
                g.renderItem(gear, x + 3, y + 20);
                if (gear.isDamageableItem()) {
                    int remaining = gear.getMaxDamage() - gear.getDamageValue();
                    g.drawString(font, remaining * 100 / gear.getMaxDamage() + "%", x + 23, y + 25, 0xffd7e0e7, false);
                }
            } else g.drawCenteredString(font, "--", x + 22, y + 25, 0xff788592);
            g.drawCenteredString(font, names[i], x + 22, y + 46, 0xffaab5bf);
        }
    }

    private void drawPlayerInventory(GuiGraphics g) {
        if (minecraft == null || minecraft.player == null) return;
        for (int i = 0; i < 36; i++) {
            int row = i < 27 ? i / 9 + 1 : 0, col = i % 9;
            int x = invX + col * (PLAYER_CELL + PLAYER_GAP), y = invY + row * (PLAYER_CELL + PLAYER_GAP);
            g.fill(x, y, x + PLAYER_CELL, y + PLAYER_CELL, selectedVanilla == i ? 0xff80613b : 0xff303a46);
            g.renderOutline(x, y, PLAYER_CELL, PLAYER_CELL, 0xff65717d);
            ItemStack stack = minecraft.player.getInventory().getItem(i);
            if (!stack.isEmpty()) { g.renderItem(stack, x + 4, y + 4); g.renderItemDecorations(font, stack, x + 4, y + 4); }
        }
    }

    private double totalWeight() {
        double total = 0;
        if (minecraft != null && minecraft.player != null) {
            for (ItemStack stack : minecraft.player.getInventory().items()) total += ItemWeight.of(stack);
            for (ContainerType type : ContainerType.values()) {
                ListTag list = ClientGridCache.get().getList(type.id, 10);
                for (int i = 0; i < list.size(); i++) total += ItemWeight.of(ItemStack.of(list.getCompound(i).getCompound("stack")));
            }
        }
        return total;
    }

    private String trim(String value, int width) { return font.plainSubstrByWidth(value, Math.max(0, width)); }
    private boolean inside(double x, double y, int bx, int by, int w, int h) { return x >= bx && y >= by && x < bx + w && y < by + h; }
    private int gridXAt(double x) { return (int) (x - gridX) / (CELL + GAP); }
    private int gridYAt(double y) { return (int) (y - gridY) / (CELL + GAP); }
    private boolean overGrid(double x, double y) { return inside(x, y, gridX, gridY, active.columns * (CELL + GAP), active.rows * (CELL + GAP)); }
    private boolean overInventory(double x, double y) { return inside(x, y, invX, invY, 9 * (PLAYER_CELL + PLAYER_GAP), 4 * (PLAYER_CELL + PLAYER_GAP)); }
    private int inventorySlot(double x, double y) {
        int col = ((int) x - invX) / (PLAYER_CELL + PLAYER_GAP), row = ((int) y - invY) / (PLAYER_CELL + PLAYER_GAP);
        return row == 0 ? 27 + col : (row - 1) * 9 + col;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        layout();
        int tabY = 51, tabW = (panelW - 20) / 3;
        if (my >= tabY && my < tabY + 20 && mx >= rightX + 10 && mx < rightX + 10 + 3 * (tabW + 2)) {
            int index = Math.min(2, Math.max(0, ((int) mx - rightX - 10) / (tabW + 2)));
            active = ContainerType.values()[index]; selectedGrid = -1; selectedVanilla = -1; selectedGridX = -1; selectedGridY = -1; return true;
        }
        if (minecraft != null && minecraft.player != null && my >= height - 78 && my < height - 54
                && mx >= middleX + 12 && mx < middleX + 12 + 9 * 27) {
            int hotbar = ((int) mx - (middleX + 12)) / 27;
            if (hotbar >= 0 && hotbar < 9) minecraft.player.getInventory().selected = hotbar;
            return true;
        }
        if (mx >= leftX + 8 && mx < leftX + panelW - 8 && my >= 69) {
            int row = ((int) my - 69) / 24;
            ListTag nearby = ClientGridCache.get().getList("nearby", 10);
            if (row >= 0 && row < nearby.size() && row < 12) {
                int entityId = nearby.getCompound(row).getInt("entity");
                NetworkHandler.CHANNEL.sendToServer(new GridActionPacket(4, active.id, entityId, -1, -1, -1));
                return true;
            }
        }
        if (overGrid(mx, my)) {
            int x = gridXAt(mx), y = gridYAt(my);
            if (selectedGrid >= 0) {
                if (x != selectedGridX || y != selectedGridY) {
                    NetworkHandler.CHANNEL.sendToServer(new GridActionPacket(2, active.id, selectedGrid, -1, x, y));
                    selectedGrid = -1; selectedGridX = -1; selectedGridY = -1;
                }
                return true;
            }
            if (selectedVanilla < 0) {
                int hit = -1;
                ListTag list = ClientGridCache.get().getList(active.id, 10);
                for (int i = 0; i < list.size(); i++) {
                    CompoundTag e = list.getCompound(i); int[] fp = Footprints.of(ItemStack.of(e.getCompound("stack")));
                    if (x >= e.getInt("x") && x < e.getInt("x") + fp[0] && y >= e.getInt("y") && y < e.getInt("y") + fp[1]) { hit = i; break; }
                }
                if (hit >= 0) {
                    selectedGrid = hit;
                    CompoundTag e = list.getCompound(hit);
                    selectedGridX = e.getInt("x"); selectedGridY = e.getInt("y");
                }
            }
            return true;
        }
        if (overInventory(mx, my) && selectedGrid < 0 && selectedVanilla < 0) {
            int slot = inventorySlot(mx, my);
            if (minecraft != null && minecraft.player != null && slot >= 0 && slot < 36
                    && !minecraft.player.getInventory().getItem(slot).isEmpty()) selectedVanilla = slot;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (button != 0) return super.mouseReleased(mx, my, button);
        if (selectedVanilla >= 0 && overGrid(mx, my)) {
            NetworkHandler.CHANNEL.sendToServer(new GridActionPacket(0, active.id, -1, selectedVanilla, gridXAt(mx), gridYAt(my)));
            selectedVanilla = -1;
        } else if (selectedGrid >= 0 && overGrid(mx, my)) {
            int x = gridXAt(mx), y = gridYAt(my);
            if (x != selectedGridX || y != selectedGridY) {
                NetworkHandler.CHANNEL.sendToServer(new GridActionPacket(2, active.id, selectedGrid, -1, x, y));
                selectedGrid = -1; selectedGridX = -1; selectedGridY = -1;
            }
        } else if (selectedGrid >= 0 && overInventory(mx, my)) {
            int slot = inventorySlot(mx, my);
            NetworkHandler.CHANNEL.sendToServer(new GridActionPacket(1, active.id, selectedGrid, slot, 0, 0));
            selectedGrid = -1; selectedGridX = -1; selectedGridY = -1;
        }
        return true;
    }

    @Override public boolean isPauseScreen() { return false; }
}
