package su.magmaworld.monstervisuals.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import su.magmaworld.monstervisuals.MonsterVisualsClient;
import su.magmaworld.monstervisuals.hud.elements.ArmorHudElement;
import su.magmaworld.monstervisuals.hud.elements.ArrayListHudElement;
import su.magmaworld.monstervisuals.hud.elements.CooldownsHudElement;
import su.magmaworld.monstervisuals.hud.elements.CustomBossBarHudElement;
import su.magmaworld.monstervisuals.hud.elements.CustomHotbarHudElement;
import su.magmaworld.monstervisuals.hud.elements.CustomScoreboardHudElement;
import su.magmaworld.monstervisuals.hud.elements.DynamicIslandHudElement;
import su.magmaworld.monstervisuals.hud.elements.EffectsHudElement;
import su.magmaworld.monstervisuals.hud.elements.InventoryHudElement;
import su.magmaworld.monstervisuals.hud.elements.KeyStrokesHudElement;
import su.magmaworld.monstervisuals.hud.elements.MetricsHudElement;
import su.magmaworld.monstervisuals.hud.elements.NotificationsHudElement;
import su.magmaworld.monstervisuals.hud.elements.TargetHudElement;
import su.magmaworld.monstervisuals.hud.elements.TotemCounterHudElement;
import su.magmaworld.monstervisuals.hud.elements.WatermarkHudElement;
import su.magmaworld.monstervisuals.theme.Theme;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HudManager {
    private final List<HudElement> elements = new ArrayList<>();
    private final float snapThreshold = 6.0f;

    private HudElement dragging = null;
    private float dragOffsetX = 0f;
    private float dragOffsetY = 0f;

    public HudManager() {
        elements.add(new WatermarkHudElement(8, 8, true));
        elements.add(new DynamicIslandHudElement(180, 6, false));
        elements.add(new ArrayListHudElement(420, 8, true));
        elements.add(new MetricsHudElement(8, 120, true));
        elements.add(new ArmorHudElement(220, 220, false));
        elements.add(new EffectsHudElement(8, 200, false));
        elements.add(new CooldownsHudElement(320, 140, false));
        elements.add(new TargetHudElement(240, 170, false));
        elements.add(new TotemCounterHudElement(360, 220, false));
        elements.add(new KeyStrokesHudElement(8, 250, false));
        elements.add(new InventoryHudElement(140, 220, false));
        elements.add(new NotificationsHudElement(360, 40, true));
        elements.add(new CustomHotbarHudElement(160, 310, false));
        elements.add(new CustomScoreboardHudElement(430, 140, false));
        elements.add(new CustomBossBarHudElement(160, 32, false));
    }

    public List<HudElement> getElements() {
        return Collections.unmodifiableList(elements);
    }

    public void renderAll(DrawContext context, MinecraftClient client, float tickDelta) {
        if (client.player == null || client.options.hudHidden) return;
        Theme theme = MonsterVisualsClient.themes().getActive();
        int accent = MonsterVisualsClient.themes().accentColor(0f);

        for (HudElement el : elements) {
            if (!el.isEnabled()) continue;
            context.getMatrices().push();
            context.getMatrices().translate(el.getX(), el.getY(), 0f);
            context.getMatrices().scale(el.getScale(), el.getScale(), 1.0f);
            el.render(context, client, tickDelta, accent, theme.backgroundArgb(), theme.textArgb());
            context.getMatrices().pop();
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return false;
        for (int i = elements.size() - 1; i >= 0; i--) {
            HudElement el = elements.get(i);
            if (!el.isEnabled()) continue;
            if (el.isHovered(mouseX, mouseY)) {
                dragging = el;
                dragOffsetX = (float) (mouseX - el.getX());
                dragOffsetY = (float) (mouseY - el.getY());
                return true;
            }
        }
        return false;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int screenWidth, int screenHeight) {
        if (dragging == null) return false;
        float nx = (float) mouseX - dragOffsetX;
        float ny = (float) mouseY - dragOffsetY;

        float w = dragging.getWidth() * dragging.getScale();
        float h = dragging.getHeight() * dragging.getScale();

        if (Math.abs(nx - 4f) <= snapThreshold) nx = 4f;
        if (Math.abs((nx + w) - (screenWidth - 4f)) <= snapThreshold) nx = screenWidth - 4f - w;
        if (Math.abs((nx + w / 2f) - (screenWidth / 2f)) <= snapThreshold) nx = screenWidth / 2f - w / 2f;

        if (Math.abs(ny - 4f) <= snapThreshold) ny = 4f;
        if (Math.abs((ny + h) - (screenHeight - 4f)) <= snapThreshold) ny = screenHeight - 4f - h;

        nx = Math.max(0f, Math.min(screenWidth - w, nx));
        ny = Math.max(0f, Math.min(screenHeight - h, ny));

        dragging.setPosition(nx, ny);
        return true;
    }

    public boolean mouseReleased() {
        if (dragging == null) return false;
        dragging = null;
        return true;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        for (int i = elements.size() - 1; i >= 0; i--) {
            HudElement el = elements.get(i);
            if (el.isEnabled() && el.isHovered(mouseX, mouseY)) {
                el.setScale(el.getScale() + (amount > 0 ? 0.1f : -0.1f));
                return true;
            }
        }
        return false;
    }
}
