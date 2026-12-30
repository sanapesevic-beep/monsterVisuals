package su.magmaworld.monstervisuals.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public abstract class HudElement {
    private final String id;
    private float x;
    private float y;
    private float scale = 1.0f;
    private boolean enabled;
    private int width = 80;
    private int height = 20;

    protected HudElement(String id, float x, float y, boolean enabled) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.enabled = enabled;
    }

    public String getId() { return id; }
    public float getX() { return x; }
    public float getY() { return y; }
    public float getScale() { return scale; }
    public boolean isEnabled() { return enabled; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void setScale(float scale) {
        this.scale = Math.max(0.5f, Math.min(2.5f, scale));
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    protected void setBounds(int width, int height) {
        this.width = Math.max(16, width);
        this.height = Math.max(10, height);
    }

    public boolean isHovered(double mouseX, double mouseY) {
        float w = width * scale;
        float h = height * scale;
        return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
    }

    public abstract void render(DrawContext context, MinecraftClient client, float tickDelta, int accentColor, int bgColor, int textColor);
}
