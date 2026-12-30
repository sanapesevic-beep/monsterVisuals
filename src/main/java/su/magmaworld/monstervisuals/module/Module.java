package su.magmaworld.monstervisuals.module;

import org.lwjgl.glfw.GLFW;
import su.magmaworld.monstervisuals.setting.Setting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {
    private final String id;
    private final String nameKey;
    private final String descKey;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();

    private boolean enabled;
    private int keyBind = GLFW.GLFW_KEY_UNKNOWN;

    protected Module(String id, String nameKey, String descKey, Category category) {
        this.id = id;
        this.nameKey = nameKey;
        this.descKey = descKey;
        this.category = category;
    }

    protected <T extends Setting<?>> T addSetting(T setting) {
        settings.add(setting);
        return setting;
    }

    public String getId() { return id; }
    public String getNameKey() { return nameKey; }
    public String getDescKey() { return descKey; }
    public Category getCategory() { return category; }
    public List<Setting<?>> getSettings() { return Collections.unmodifiableList(settings); }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) onEnable();
        else onDisable();
    }
    public void toggle() { setEnabled(!enabled); }

    public int getKeyBind() { return keyBind; }
    public void setKeyBind(int keyBind) { this.keyBind = keyBind; }

    protected void onEnable() {}
    protected void onDisable() {}
}
