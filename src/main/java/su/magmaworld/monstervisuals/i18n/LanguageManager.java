package su.magmaworld.monstervisuals.i18n;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LanguageManager {
    private static String currentLang = "ru";
    private static final Map<String, String[]> DICT = new ConcurrentHashMap<>();

    static {
        put("cat.combat", "Бой", "Combat");
        put("cat.player", "Игрок", "Player");
        put("cat.world", "Мир", "World");
        put("cat.screen", "Экран", "Screen");
        put("cat.hud", "HUD", "HUD");
        put("cat.client", "Клиент", "Client");

        put("mod.clickgui.name", "ClickGUI", "ClickGUI");
        put("mod.clickgui.desc", "Меню настроек визуалов", "Visuals settings menu");
        put("mod.hud_editor.name", "Редактор HUD", "HUD Editor");
        put("mod.hud_editor.desc", "Перетаскивание и масштаб элементов", "Drag, snap and scale HUD");

        put("ui.search", "Поиск...", "Search...");
        put("ui.configs", "Конфиги", "Configs");
        put("ui.themes", "Темы", "Themes");
        put("ui.rainbow", "Радуга", "Rainbow");
        put("ui.lang", "Язык", "Language");
        put("ui.bind", "Клавиша", "Keybind");
        put("ui.save", "Сохранить", "Save");
        put("ui.load", "Загрузить", "Load");
    }

    private static void put(String key, String ru, String en) {
        DICT.put(key, new String[]{ru, en});
    }

    public static void setLang(String lang) {
        if ("en".equalsIgnoreCase(lang) || "ru".equalsIgnoreCase(lang)) {
            currentLang = lang.toLowerCase();
        }
    }

    public static String getLang() {
        return currentLang;
    }

    public static String tr(String key) {
        String[] pair = DICT.get(key);
        if (pair == null) return key;
        return "en".equals(currentLang) ? pair[1] : pair[0];
    }
}
