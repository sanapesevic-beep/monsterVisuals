package su.magmaworld.monstervisuals.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import su.magmaworld.monstervisuals.MonsterVisualsClient;
import su.magmaworld.monstervisuals.i18n.LanguageManager;
import su.magmaworld.monstervisuals.render.Render2DUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WinterMenuScreen extends Screen {
    private static class Snowflake {
        float x, y, speed, size, drift, phase;
        int alpha;

        Snowflake(float x, float y, float speed, float size, float drift, float phase, int alpha) {
            this.x = x;
            this.y = y;
            this.speed = speed;
            this.size = size;
            this.drift = drift;
            this.phase = phase;
            this.alpha = alpha;
        }
    }

    private final List<Snowflake> snow = new ArrayList<>();
    private final Random random = new Random();
    private long lastFrameNs = System.nanoTime();

    public WinterMenuScreen() {
        super(Text.literal("MonsterVisuals Winter Menu"));
    }

    @Override
    protected void init() {
        snow.clear();
        int count = Math.max(70, Math.min(140, (this.width * this.height) / 5000));
        for (int i = 0; i < count; i++) {
            snow.add(new Snowflake(
                    random.nextFloat() * this.width,
                    random.nextFloat() * this.height,
                    22f + random.nextFloat() * 48f,
                    1.2f + random.nextFloat() * 2.6f,
                    6f + random.nextFloat() * 14f,
                    random.nextFloat() * (float) (Math.PI * 2),
                    120 + random.nextInt(135)
            ));
        }
        lastFrameNs = System.nanoTime();
    }

    private int btnW() {
        return Math.max(150, Math.min(220, this.width / 3));
    }

    private int btnH() {
        return 26;
    }

    private int btnX() {
        return (this.width - btnW()) / 2;
    }

    private int btnStartY() {
        return Math.max(84, this.height / 2 - 22);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        long nowNs = System.nanoTime();
        float dt = Math.min(0.05f, Math.max(0.001f, (nowNs - lastFrameNs) / 1_000_000_000f));
        lastFrameNs = nowNs;
        float time = nowNs / 1_000_000_000f;

        // Зимний ночной градиент с лёгким фиолетовым оттенком
        context.fillGradient(0, 0, this.width, this.height, 0xFF0A0D1A, 0xFF1A102B);
        context.fillGradient(0, this.height / 2, this.width, this.height, 0x001A102B, 0xAA0C1324);

        // Мягкое зимнее свечение (луна / северное сияние)
        int glowColor = 0x229D00FF;
        Render2DUtils.fillRoundedRect(context, this.width / 2 - 140, -40, 280, 120, 60, glowColor);

        // Мемный жирный трёхцветный кот на фоне (справа или снизу по центру)
        drawChonkyCalicoCat(context, time);

        // Снег
        updateAndDrawSnow(context, dt, time);

        // Заголовок
        int accent = MonsterVisualsClient.themes().accentColor(0f);
        String title = "MONSTER VISUALS";
        int titleX = (this.width - this.textRenderer.getWidth(title)) / 2;
        int titleY = Math.max(24, btnStartY() - 52);
        context.drawText(this.textRenderer, title, titleX, titleY, accent, false);

        String subtitle = "en".equals(LanguageManager.getLang())
                ? "Winter Edition  •  1.21.4"
                : "Зимний сезон  •  1.21.4";
        int subX = (this.width - this.textRenderer.getWidth(subtitle)) / 2;
        context.drawText(this.textRenderer, subtitle, subX, titleY + 14, 0xFFD8D0F0, false);

        // Кнопки меню
        boolean en = "en".equals(LanguageManager.getLang());
        String[] labels = {
                en ? "Singleplayer" : "Одиночная игра",
                en ? "Multiplayer" : "Сетевая игра",
                en ? "Options" : "Настройки",
                en ? "Quit Game" : "Выход"
        };

        int bx = btnX();
        int bw = btnW();
        int bh = btnH();
        int by = btnStartY();

        for (int i = 0; i < labels.length; i++) {
            boolean hovered = hit(mouseX, mouseY, bx, by, bw, bh);
            int bg = hovered ? 0xDD281842 : 0xB8110D1E;
            int border = hovered ? accent : 0x55FFFFFF;

            Render2DUtils.fillRoundedRect(context, bx - 1, by - 1, bw + 2, bh + 2, 8, border);
            Render2DUtils.fillRoundedRect(context, bx, by, bw, bh, 7, bg);

            int tx = bx + (bw - this.textRenderer.getWidth(labels[i])) / 2;
            context.drawText(this.textRenderer, labels[i], tx, by + 9, hovered ? 0xFFFFFFFF : 0xFFEAE4FF, false);
            by += bh + 7;
        }

        // Компактная кнопка ClickGUI в правом нижнем углу
        String guiLabel = "ClickGUI";
        int gw = 72;
        int gh = 20;
        int gx = this.width - gw - 12;
        int gy = this.height - gh - 12;
        boolean gHover = hit(mouseX, mouseY, gx, gy, gw, gh);
        Render2DUtils.fillRoundedRect(context, gx, gy, gw, gh, 6, gHover ? accent : 0xB8140F24);
        context.drawText(this.textRenderer, guiLabel, gx + (gw - this.textRenderer.getWidth(guiLabel)) / 2, gy + 6, 0xFFFFFFFF, false);
    }

    private void drawChonkyCalicoCat(DrawContext ctx, float time) {
        // Лёгкое «дыхание» жирного кота
        int breathe = Math.round((float) Math.sin(time * 2.2f) * 2f);
        int cx = Math.min(this.width - 78, Math.max(this.width / 2 + 120, this.width - 96));
        int cy = this.height - 62 + breathe;

        // Если экран совсем узкий (телефон в маленьком масштабе), сажаем кота в правый угол компактнее
        if (this.width < 360) {
            cx = this.width - 56;
            cy = this.height - 48 + breathe;
        }

        int white = 0xF2F7F4F0;
        int ginger = 0xF2F28C28;
        int dark = 0xF21E1B24;
        int pink = 0xF2FF9BB3;
        int shadow = 0x44000000;

        // Тень под котом
        Render2DUtils.fillRoundedRect(ctx, cx - 54, cy + 38 - breathe, 108, 12, 6, shadow);

        // Хвост (трёхцветный)
        Render2DUtils.fillRoundedRect(ctx, cx + 34, cy + 8, 22, 12, 6, dark);
        Render2DUtils.fillRoundedRect(ctx, cx + 44, cy + 6, 12, 10, 5, ginger);

        // Жирное тело (очень пухлое)
        Render2DUtils.fillRoundedRect(ctx, cx - 48, cy - 12, 96, 56, 26, white);
        // Рыжее пятно на боку
        Render2DUtils.fillRoundedRect(ctx, cx - 42, cy - 2, 34, 28, 13, ginger);
        // Чёрное пятно на спине/боку
        Render2DUtils.fillRoundedRect(ctx, cx + 10, cy + 4, 32, 26, 12, dark);

        // Пухлая голова
        Render2DUtils.fillRoundedRect(ctx, cx - 34, cy - 44, 68, 46, 20, white);

        // Левое ухо (рыжее) и правое ухо (чёрное)
        Render2DUtils.fillRoundedRect(ctx, cx - 30, cy - 58, 18, 20, 5, ginger);
        Render2DUtils.fillRoundedRect(ctx, cx - 26, cy - 53, 10, 12, 3, pink);

        Render2DUtils.fillRoundedRect(ctx, cx + 12, cy - 58, 18, 20, 5, dark);
        Render2DUtils.fillRoundedRect(ctx, cx + 16, cy - 53, 10, 12, 3, pink);

        // Пятна на лбу (классический трёхцветный окрас)
        Render2DUtils.fillRoundedRect(ctx, cx - 28, cy - 42, 20, 14, 6, dark);
        Render2DUtils.fillRoundedRect(ctx, cx + 8, cy - 42, 20, 14, 6, ginger);

        // Мемные сонные глаза
        ctx.fill(cx - 18, cy - 25, cx - 8, cy - 22, dark);
        ctx.fill(cx + 8, cy - 25, cx + 18, cy - 22, dark);
        // Блик/зрачок
        ctx.fill(cx - 14, cy - 22, cx - 10, cy - 19, dark);
        ctx.fill(cx + 10, cy - 22, cx + 14, cy - 19, dark);

        // Розовый носик и мемный ротик «w»
        Render2DUtils.fillRoundedRect(ctx, cx - 3, cy - 16, 6, 4, 2, pink);
        ctx.fill(cx - 7, cy - 11, cx - 1, cy - 10, dark);
        ctx.fill(cx + 1, cy - 11, cx + 7, cy - 10, dark);

        // Пухлые щёчки (румянец)
        Render2DUtils.fillRoundedRect(ctx, cx - 24, cy - 16, 8, 4, 2, 0x88FF9BB3);
        Render2DUtils.fillRoundedRect(ctx, cx + 16, cy - 16, 8, 4, 2, 0x88FF9BB3);

        // Усы
        ctx.fill(cx - 38, cy - 17, cx - 24, cy - 16, 0xCCFFFFFF);
        ctx.fill(cx - 36, cy - 12, cx - 24, cy - 11, 0xCCFFFFFF);
        ctx.fill(cx + 24, cy - 17, cx + 38, cy - 16, 0xCCFFFFFF);
        ctx.fill(cx + 24, cy - 12, cx + 36, cy - 11, 0xCCFFFFFF);

        // Лапки
        Render2DUtils.fillRoundedRect(ctx, cx - 28, cy + 36, 18, 10, 5, white);
        Render2DUtils.fillRoundedRect(ctx, cx + 10, cy + 36, 18, 10, 5, white);
    }

    private void updateAndDrawSnow(DrawContext ctx, float dt, float time) {
        for (Snowflake f : snow) {
            f.y += f.speed * dt;
            f.x += (float) Math.sin(time * 1.4f + f.phase) * f.drift * dt;

            if (f.y > this.height + 6) {
                f.y = -6f;
                f.x = random.nextFloat() * this.width;
            }
            if (f.x < -6) f.x = this.width + 6;
            if (f.x > this.width + 6) f.x = -6;

            int color = (f.alpha << 24) | 0xFFFFFF;
            int s = Math.max(1, Math.round(f.size));
            int ix = Math.round(f.x);
            int iy = Math.round(f.y);
            ctx.fill(ix, iy, ix + s, iy + s, color);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || this.client == null) return super.mouseClicked(mouseX, mouseY, button);

        int bx = btnX();
        int bw = btnW();
        int bh = btnH();
        int by = btnStartY();

        if (hit(mouseX, mouseY, bx, by, bw, bh)) {
            this.client.setScreen(new SelectWorldScreen(this));
            return true;
        }
        by += bh + 7;
        if (hit(mouseX, mouseY, bx, by, bw, bh)) {
            this.client.setScreen(new MultiplayerScreen(this));
            return true;
        }
        by += bh + 7;
        if (hit(mouseX, mouseY, bx, by, bw, bh)) {
            this.client.setScreen(new OptionsScreen(this, this.client.options));
            return true;
        }
        by += bh + 7;
        if (hit(mouseX, mouseY, bx, by, bw, bh)) {
            this.client.scheduleStop();
            return true;
        }

        // ClickGUI
        int gw = 72;
        int gh = 20;
        int gx = this.width - gw - 12;
        int gy = this.height - gh - 12;
        if (hit(mouseX, mouseY, gx, gy, gw, gh)) {
            this.client.setScreen(new ClickGuiScreen());
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
