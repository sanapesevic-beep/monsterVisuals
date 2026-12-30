package su.magmaworld.monstervisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import su.magmaworld.monstervisuals.config.ConfigManager;
import su.magmaworld.monstervisuals.gui.ClickGuiScreen;
import su.magmaworld.monstervisuals.hud.HudManager;
import su.magmaworld.monstervisuals.hud.NotificationManager;
import su.magmaworld.monstervisuals.module.Category;
import su.magmaworld.monstervisuals.module.Module;
import su.magmaworld.monstervisuals.module.ModuleManager;
import su.magmaworld.monstervisuals.theme.ThemeManager;

public class MonsterVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "monstervisuals";

    private static final ModuleManager MODULE_MANAGER = new ModuleManager();
    private static final ThemeManager THEME_MANAGER = new ThemeManager();
    private static final ConfigManager CONFIG_MANAGER = new ConfigManager();
    private static final HudManager HUD_MANAGER = new HudManager();
    private static final NotificationManager NOTIFICATION_MANAGER = new NotificationManager();

    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.monstervisuals.clickgui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.monstervisuals.main"
        ));

        MODULE_MANAGER.register(new Module("hud_editor", "mod.hud_editor.name", "mod.hud_editor.desc", Category.HUD) {});
        CONFIG_MANAGER.load("default", MODULE_MANAGER, THEME_MANAGER);

        HudRenderCallback.EVENT.register((context, tickCounter) ->
                HUD_MANAGER.renderAll(context, net.minecraft.client.MinecraftClient.getInstance(),
                        tickCounter.getTickDelta(true)));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGuiScreen());
                }
            }
        });
    }

    public static ModuleManager modules() { return MODULE_MANAGER; }
    public static ThemeManager themes() { return THEME_MANAGER; }
    public static ConfigManager configs() { return CONFIG_MANAGER; }
    public static HudManager hud() { return HUD_MANAGER; }
    public static NotificationManager notifications() { return NOTIFICATION_MANAGER; }
}
