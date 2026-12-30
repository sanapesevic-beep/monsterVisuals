package su.magmaworld.monstervisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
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

        registerPlaceholders();
        CONFIG_MANAGER.load("default", MODULE_MANAGER, THEME_MANAGER);

        HudRenderCallback.EVENT.register((context, tickCounter) ->
                HUD_MANAGER.renderAll(context, MinecraftClient.getInstance(),
                        tickCounter.getTickDelta(true)));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGuiScreen());
                }
            }
        });
    }

    private void registerPlaceholders() {
        // HUD
        MODULE_MANAGER.register(stub("hud_editor", Category.HUD));
        MODULE_MANAGER.register(stub("watermark", Category.HUD));
        MODULE_MANAGER.register(stub("array_list", Category.HUD));
        MODULE_MANAGER.register(stub("metrics", Category.HUD));
        MODULE_MANAGER.register(stub("armor", Category.HUD));
        MODULE_MANAGER.register(stub("effects", Category.HUD));
        MODULE_MANAGER.register(stub("cooldowns", Category.HUD));
        MODULE_MANAGER.register(stub("target_hud", Category.HUD));
        MODULE_MANAGER.register(stub("totem_counter", Category.HUD));
        MODULE_MANAGER.register(stub("key_strokes", Category.HUD));
        MODULE_MANAGER.register(stub("inventory", Category.HUD));
        MODULE_MANAGER.register(stub("notifications", Category.HUD));
        MODULE_MANAGER.register(stub("dynamic_island", Category.HUD));
        MODULE_MANAGER.register(stub("custom_hotbar", Category.HUD));
        MODULE_MANAGER.register(stub("custom_scoreboard", Category.HUD));
        MODULE_MANAGER.register(stub("custom_bossbar", Category.HUD));

        // Бой (только визуалы)
        MODULE_MANAGER.register(stub("target_esp", Category.COMBAT));
        MODULE_MANAGER.register(stub("hit_particles", Category.COMBAT));
        MODULE_MANAGER.register(stub("hit_bubbles", Category.COMBAT));
        MODULE_MANAGER.register(stub("hit_color", Category.COMBAT));
        MODULE_MANAGER.register(stub("hit_sound", Category.COMBAT));
        MODULE_MANAGER.register(stub("kill_effect", Category.COMBAT));
        MODULE_MANAGER.register(stub("damage_numbers", Category.COMBAT));

        // Игрок
        MODULE_MANAGER.register(stub("jump_circle", Category.PLAYER));
        MODULE_MANAGER.register(stub("trails", Category.PLAYER));
        MODULE_MANAGER.register(stub("china_hat", Category.PLAYER));
        MODULE_MANAGER.register(stub("wings", Category.PLAYER));
        MODULE_MANAGER.register(stub("halo", Category.PLAYER));
        MODULE_MANAGER.register(stub("swing_animation", Category.PLAYER));
        MODULE_MANAGER.register(stub("view_model", Category.PLAYER));
        MODULE_MANAGER.register(stub("small_shield", Category.PLAYER));
        MODULE_MANAGER.register(stub("low_fire", Category.PLAYER));

        // Мир
        MODULE_MANAGER.register(stub("time_changer", Category.WORLD));
        MODULE_MANAGER.register(stub("custom_fog", Category.WORLD));
        MODULE_MANAGER.register(stub("sky_color", Category.WORLD));
        MODULE_MANAGER.register(stub("world_snow", Category.WORLD));
        MODULE_MANAGER.register(stub("block_overlay", Category.WORLD));
        MODULE_MANAGER.register(stub("item_physics", Category.WORLD));

        // Экран
        MODULE_MANAGER.register(stub("custom_crosshair", Category.SCREEN));
        MODULE_MANAGER.register(stub("zoom", Category.SCREEN));
        MODULE_MANAGER.register(stub("aspect_ratio", Category.SCREEN));
        MODULE_MANAGER.register(stub("full_bright", Category.SCREEN));
        MODULE_MANAGER.register(stub("no_hurt_cam", Category.SCREEN));
        MODULE_MANAGER.register(stub("no_water_fog", Category.SCREEN));
        MODULE_MANAGER.register(stub("clean_overlays", Category.SCREEN));

        // Клиент
        MODULE_MANAGER.register(stub("winter_menu", Category.CLIENT));
    }

    private static Module stub(String id, Category category) {
        return new Module(id, "mod." + id + ".name", "mod." + id + ".desc", category) {};
    }

    public static ModuleManager modules() { return MODULE_MANAGER; }
    public static ThemeManager themes() { return THEME_MANAGER; }
    public static ConfigManager configs() { return CONFIG_MANAGER; }
    public static HudManager hud() { return HUD_MANAGER; }
    public static NotificationManager notifications() { return NOTIFICATION_MANAGER; }
}
