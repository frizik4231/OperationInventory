package ua.operationinventory.client;

import java.lang.reflect.Method;
import java.util.Optional;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ua.operationinventory.OperationInventory;

/** Compact DayZ-inspired compass and survival readout. Optional integrations are reflection-only. */
@Mod.EventBusSubscriber(modid = OperationInventory.MOD_ID, value = Dist.CLIENT)
public final class TacticalHud {
    private TacticalHud() {}

    @SubscribeEvent
    public static void render(RenderGuiOverlayEvent.Post event) {
        if (!event.getOverlay().id().equals(VanillaGuiOverlay.HOTBAR.id())) return;
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui) return;
        GuiGraphics g = event.getGuiGraphics();
        int sw = event.getWindow().getGuiScaledWidth();
        int sh = event.getWindow().getGuiScaledHeight();
        drawCompass(g, player, sw);
        drawSurvival(g, player, 10, sh - 48);
    }

    private static void drawCompass(GuiGraphics g, Player player, int sw) {
        int center = sw / 2;
        int y = 12;
        int half = Math.min(145, sw / 3);
        g.fill(center - half - 5, y - 5, center + half + 5, y + 25, 0x990b1118);
        g.fill(center, y + 2, center + 1, y + 17, 0xffe0bd67);
        float yaw = player.getYRot();
        for (int offset = -90; offset <= 90; offset += 5) {
            int x = center + Math.round(offset * half / 90f);
            float absolute = wrap(yaw + offset);
            boolean major = Math.floorMod(Math.round(absolute), 15) == 0;
            int bottom = y + (major ? 14 : 9);
            g.fill(x, y + 2, x + 1, bottom, major ? 0xffd4dbe2 : 0xff7e8b98);
            if (major) {
                String label = cardinal(Math.floorMod((int) Math.round(absolute / 45f), 8));
                g.drawCenteredString(Minecraft.getInstance().font, label, x, y + 15, 0xffe6ebef);
            }
        }
        int azimuth = Math.floorMod(Math.round(yaw), 360);
        g.drawCenteredString(Minecraft.getInstance().font, String.format("%03d°", azimuth), center, y - 1, 0xffffd27a);
    }

    private static float wrap(float a) {
        while (a > 180) a -= 360;
        while (a < -180) a += 360;
        return a;
    }

    private static String cardinal(int index) {
        return switch (index) {
            case 0 -> "N"; case 1 -> "NE"; case 2 -> "E"; case 3 -> "SE";
            case 4 -> "S"; case 5 -> "SW"; case 6 -> "W"; default -> "NW";
        };
    }

    private static void drawSurvival(GuiGraphics g, Player p, int x, int y) {
        g.fill(x - 5, y - 5, x + 148, y + 42, 0x990b1118);
        bar(g, x, y, 100, p.getHealth() / Math.max(1f, p.getMaxHealth()), 0xffb84b45, "HP");
        bar(g, x, y + 13, 100, p.getFoodData().getFoodLevel() / 20f, 0xffc49b45, "FOOD");
        Float stamina = stamina();
        if (stamina != null) bar(g, x, y + 26, 100, stamina, 0xff6b9f70, "STA");
        else bar(g, x, y + 26, 100, p.getFoodData().getSaturationLevel() / 20f, 0xff6b9f70, "SAT");
        Integer thirst = thirst(p);
        if (thirst != null) {
            int bx = x + 108;
            g.fill(bx, y, bx + 30, y + 38, 0xff26323c);
            g.fill(bx + 2, y + 36 - Math.round(34 * Math.max(0, Math.min(1, thirst / 20f))), bx + 28, y + 36, 0xff4d9fc4);
            g.drawCenteredString(Minecraft.getInstance().font, "H2O", bx + 15, y + 1, 0xffdbe6ed);
        }
    }

    private static void bar(GuiGraphics g, int x, int y, int width, float value, int color, String label) {
        g.fill(x, y, x + width, y + 8, 0xff26323c);
        int fill = Math.round(width * Math.max(0f, Math.min(1f, value)));
        if (fill > 0) g.fill(x, y, x + fill, y + 8, color);
        g.drawString(Minecraft.getInstance().font, label, x + width + 5, y, 0xffe1e7ec, false);
    }

    /** Reads J3v's client mirror without linking against the optional mod. */
    private static Float stamina() {
        try {
            Class<?> state = Class.forName("deadzone.stamina.client.ClientState");
            if (!state.getField("received").getBoolean(null)) return null;
            float value = state.getField("value").getFloat(null);
            float max = state.getField("max").getFloat(null);
            return max <= 0 ? null : value / max;
        } catch (ReflectiveOperationException | LinkageError ex) { return null; }
    }

    /** Reads Thirst Was Reclaimed's player capability through reflection. */
    private static Integer thirst(Player player) {
        try {
            Class<?> caps = Class.forName("cn.mlus.thirst.foundation.common.capability.ModCapabilities");
            Object capability = caps.getField("PLAYER_THIRST").get(null);
            Method getCapability = player.getClass().getMethod("getCapability",
                    Class.forName("net.minecraftforge.common.capabilities.Capability"));
            Object optional = getCapability.invoke(player, capability);
            if (!(optional instanceof Optional<?> opt) || opt.isEmpty()) return null;
            return (Integer) opt.get().getClass().getMethod("getThirst").invoke(opt.get());
        } catch (ReflectiveOperationException | LinkageError ex) { return null; }
    }
}
