package su.magmaworld.monstervisuals.hud.elements;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.util.math.Direction;
import su.magmaworld.monstervisuals.hud.CpsTracker;
import su.magmaworld.monstervisuals.hud.HudElement;
import su.magmaworld.monstervisuals.render.Render2DUtils;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class MetricsHudElement extends HudElement {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    public MetricsHudElement(float x, float y, boolean enabled) {
        super("metrics", x, y, enabled);
    }

    @Override
    public void render(DrawContext context, MinecraftClient client, float tickDelta, int accentColor, int bgColor, int textColor) {
        if (client.player == null) return;

        int fps = client.getCurrentFps();
        int ping = -1;
        ClientPlayNetworkHandler nh = client.getNetworkHandler();
        if (nh != null) {
            PlayerListEntry entry = nh.getPlayerListEntry(client.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }

        double dx = client.player.getX() - client.player.prevX;
        double dz = client.player.getZ() - client.player.prevZ;
        double bps = Math.sqrt(dx * dx + dz * dz) * 20.0;

        Direction dir = client.player.getHorizontalFacing();
        String coords = String.format(Locale.ROOT, "%.0f, %.0f, %.0f",
                client.player.getX(), client.player.getY(), client.player.getZ());
        String time = LocalTime.now().format(TIME_FMT);

        // Приблизительный TPS по локальному расписанию (без чит-пакетов)
        String tpsStr = client.isInSingleplayer() ? "20.0" : "~20.0";

        List<String> lines = List.of(
                "FPS: " + fps + " | CPS: " + CpsTracker.getCps(),
                "Ping: " + (ping >= 0 ? ping + "ms" : "SP") + " | TPS: " + tpsStr,
                String.format(Locale.ROOT, "Speed: %.1f b/s | %s", bps, dir.asString().toUpperCase(Locale.ROOT)),
                "XYZ: " + coords + " | " + time
        );

        int maxW = 0;
        for (String s : lines) maxW = Math.max(maxW, client.textRenderer.getWidth(s));
        int w = maxW + 12;
        int h = lines.size() * 11 + 8;
        setBounds(w, h);

        Render2DUtils.fillRoundedRect(context, 0, 0, w, h, 5, bgColor);
        context.fill(0, 0, 2, h, accentColor);

        int yPos = 4;
        for (String line : lines) {
            context.drawText(client.textRenderer, line, 6, yPos, textColor, false);
            yPos += 11;
        }
    }
}
