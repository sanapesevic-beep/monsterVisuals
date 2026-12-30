package su.magmaworld.monstervisuals.theme;

import java.util.LinkedHashMap;
import java.util.Map;

public class ThemeManager {
    private final Map<String, Theme> themes = new LinkedHashMap<>();
    private Theme active = Theme.PURPLE;
    private boolean rainbow = false;
    private boolean gradients = true;
    private int customPrimary = 0xFFC800FF;
    private int customSecondary = 0xFFFF2A1F;

    public ThemeManager() {
        themes.put(Theme.PURPLE.id(), Theme.PURPLE);
        themes.put(Theme.PINK.id(), Theme.PINK);
        themes.put(Theme.CYAN.id(), Theme.CYAN);
        rebuildCustom();
    }

    public void rebuildCustom() {
        themes.put("custom", new Theme(
                "custom", "Custom", customPrimary, customSecondary, 0xCC0D0A14, 0xE6171224, 0xFFF5F3FF
        ));
    }

    public Map<String, Theme> getThemes() { return themes; }
    public Theme getActive() { return active; }
    public void setActive(String id) {
        Theme t = themes.get(id);
        if (t != null) active = t;
    }

    public boolean isRainbow() { return rainbow; }
    public void setRainbow(boolean rainbow) { this.rainbow = rainbow; }

    public boolean isGradients() { return gradients; }
    public void setGradients(boolean gradients) { this.gradients = gradients; }

    public void setCustomColors(int primary, int secondary) {
        this.customPrimary = primary;
        this.customSecondary = secondary;
        rebuildCustom();
    }

    public int accentColor(float phaseOffset) {
        if (rainbow) {
            float hue = ((System.currentTimeMillis() % 4000L) / 4000f + phaseOffset) % 1f;
            return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.85f, 1.0f);
        }
        if (!gradients) return active.primaryArgb();
        float t = 0.5f + 0.5f * (float) Math.sin(System.currentTimeMillis() * 0.0025 + phaseOffset * Math.PI * 2);
        return lerpColor(active.primaryArgb(), active.secondaryArgb(), t);
    }

    private static int lerpColor(int a, int b, float t) {
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        int r = (int) (ar + (br - ar) * t);
        int g = (int) (ag + (bg - ag) * t);
        int bl = (int) (ab + (bb - ab) * t);
        return (0xFF << 24) | (r << 16) | (g << 8) | bl;
    }
}
