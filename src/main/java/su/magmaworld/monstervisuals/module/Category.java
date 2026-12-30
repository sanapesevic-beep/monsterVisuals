package su.magmaworld.monstervisuals.module;

import su.magmaworld.monstervisuals.i18n.LanguageManager;

public enum Category {
    COMBAT("cat.combat"),
    PLAYER("cat.player"),
    WORLD("cat.world"),
    SCREEN("cat.screen"),
    HUD("cat.hud"),
    CLIENT("cat.client");

    private final String langKey;

    Category(String langKey) {
        this.langKey = langKey;
    }

    public String displayName() {
        return LanguageManager.tr(langKey);
    }
}
