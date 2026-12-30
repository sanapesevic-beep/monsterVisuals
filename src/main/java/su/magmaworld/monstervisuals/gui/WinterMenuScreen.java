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

    private static class Star {
        float xNorm, yNorm, phase;
        int size;

        Star(float xNorm, float yNorm, float phase, int size) {
            this.xNorm = xNorm;
            this.yNorm = yNorm;
            this.phase = phase;
            this.size = size;
        }
    }

    private static class Spark {
        float xNorm, yNorm, phase, speed;

        Spark(float xNorm, float yNorm, float phase, float speed) {
            this.xNorm = xNorm;
            this.yNorm = yNorm;
            this.phase = phase;
            this.speed = speed;
        }
    }

    private final List<Snowflake> snow = new ArrayList<>();
    private final List<Star> stars = new ArrayList<>();
    private final List<Spark> sparks = new ArrayList<>();
    private final Random random = new Random();
    private long lastFrameNs = System.nanoTime();

    public WinterMenuScreen() {
        super(Text.literal("MonsterVisuals Winter Menu"));
    }

    @Override
    protected void init() {
        snow.clear();
        stars.clear();
        sparks.clear();

        int snowCount = Math.max(80, Math.min(160, (this.width * this.height) / 4500));
        for (int i = 0; i < snowCount; i++) {
            snow.add(new Snowflake(
                    random.nextFloat() * this.width,
                    random.nextFloat() * this.height,
                    20f + random.nextFloat() * 42f,
                    1.0f + random.nextFloat() * 2.1f,
                    6f + random.nextFloat() * 14f,
                    random.nextFloat() * (float) (Math.PI * 2),
                    115 + random.nextInt(135)
            ));
        }

        for (int i = 0; i < 65; i++) {
            stars.add(new Star(
                    random.nextFloat(),
                    random.nextFloat() * 0.62f,
                    random.nextFloat() * (float) (Math.PI * 2),
                    random.nextBoolean() ? 1 : 2
            ));
        }

        for (int i = 0; i < 28; i++) {
            sparks.add(new Spark(
                    0.06f + random.nextFloat() * 0.88f,
                    0.56f + random.nextFloat() * 0.38f,
                    random.nextFloat() * (float) (Math.PI * 2),
                    1.5f + random.nextFloat() * 2.3f
            ));
        }

        lastFrameNs = System.nanoTime();
    }

    private int btnW() {
        return Math.max(150, Math.min(220, this.width / 3));
    }

    private int btnH() {
        return 25;
    }

    private int btnX() {
        return (this.width - btnW()) / 2;
    }

    private int btnStartY() {
        return Math.max(80, this.height / 2 - 28);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        long nowNs = System.nanoTime();
        float dt = Math.min(0.05f, Math.max(0.001f, (nowNs - lastFrameNs) / 1_000_000_000f));
        lastFrameNs = nowNs;
        float time = nowNs / 1_000_000_000f;

        drawSkyAndAurora(context, time);
        drawPlanetAndMoon(context);
        drawFloatingIslands(context, time);
        drawMountainsAndSnow(context);
        drawIceCrystals(context);
        drawCalicoCatWithScarf(context, time);
        drawSparks(context, time);
        updateAndDrawSnow(context, dt, time);

        // Лёгкое затемнение по центру, чтобы кнопки не терялись
        context.fillGradient(0, 0, this.width, this.height, 0x26080614, 0x4A080614);

        int accent = MonsterVisualsClient.themes().accentColor(0f);
        String title = "MONSTER VISUALS";
        int titleX = (this.width - this.textRenderer.getWidth(title)) / 2;
        int titleY = Math.max(16, btnStartY() - 42);
        Render2DUtils.fillRoundedRect(context, titleX - 10, titleY - 4, this.textRenderer.getWidth(title) + 20, 16, 6, 0x990A0716);
        context.drawText(this.textRenderer, title, titleX, titleY, accent, false);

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

        for (String label : labels) {
            boolean hovered = hit(mouseX, mouseY, bx, by, bw, bh);
            int bg = hovered ? 0xE82A1647 : 0xC4120D22;
            int border = hovered ? accent : 0x88D9C7FF;

            Render2DUtils.fillRoundedRect(context, bx - 1, by - 1, bw + 2, bh + 2, 8, border);
            Render2DUtils.fillRoundedRect(context, bx, by, bw, bh, 7, bg);

            int tx = bx + (bw - this.textRenderer.getWidth(label)) / 2;
            context.drawText(this.textRenderer, label, tx, by + 9, hovered ? 0xFFFFFFFF : 0xFFF3EEFF, false);
            by += bh + 7;
        }

        String guiLabel = "ClickGUI";
        int gw = 72;
        int gh = 20;
        int gx = this.width - gw - 12;
        int gy = this.height - gh - 12;
        boolean gHover = hit(mouseX, mouseY, gx, gy, gw, gh);
        Render2DUtils.fillRoundedRect(context, gx, gy, gw, gh, 6, gHover ? accent : 0xCC140E26);
        context.drawText(this.textRenderer, guiLabel, gx + (gw - this.textRenderer.getWidth(guiLabel)) / 2, gy + 6, 0xFFFFFFFF, false);
    }

    private void drawSkyAndAurora(DrawContext ctx, float time) {
        ctx.fillGradient(0, 0, this.width, this.height, 0xFF140C2E, 0xFF6B2378);
        ctx.fillGradient(0, (int) (this.height * 0.45f), this.width, this.height, 0x006B2378, 0xFF28194A);

        int bands = 4;
        for (int b = 0; b < bands; b++) {
            int baseY = (int) (this.height * (0.14f + b * 0.09f));
            int color = (b % 2 == 0) ? 0x332CD4C9 : 0x33C84B9A;
            for (int x = 0; x < this.width; x += 12) {
                int wave = Math.round((float) Math.sin(time * 0.8f + x * 0.015f + b) * 14f);
                ctx.fill(x, baseY + wave, x + 12, baseY + wave + 24, color);
            }
        }

        for (Star s : stars) {
            float twinkle = 0.45f + 0.55f * (float) Math.sin(time * 2.5f + s.phase);
            int alpha = Math.round(twinkle * 220f);
            int sx = Math.round(s.xNorm * this.width);
            int sy = Math.round(s.yNorm * this.height);
            ctx.fill(sx, sy, sx + s.size, sy + s.size, (alpha << 24) | 0xFFFFFF);
        }
    }

    private void drawPlanetAndMoon(DrawContext ctx) {
        int moonX = (int) (this.width * 0.14f);
        int moonY = (int) (this.height * 0.18f);
        Render2DUtils.fillRoundedRect(ctx, moonX - 18, moonY - 18, 36, 36, 18, 0x338CF7FF);
        Render2DUtils.fillRoundedRect(ctx, moonX - 11, moonY - 11, 22, 22, 11, 0xE6B8FBFF);

        int px = (int) (this.width * 0.78f);
        int py = (int) (this.height * 0.25f);
        int r = Math.max(24, Math.min(48, this.width / 14));

        // Кольцо планеты (задняя и передняя дуга)
        for (int i = -r * 2; i <= r * 2; i += 3) {
            float norm = i / (float) (r * 2);
            int rx = px + i;
            int ry = py + Math.round(norm * 10f) + Math.round((float) Math.sqrt(Math.max(0f, 1f - norm * norm)) * 6f);
            ctx.fill(rx, ry, rx + 4, ry + 3, 0x88E5B8F5);
        }

        Render2DUtils.fillRoundedRect(ctx, px - r, py - r, r * 2, r * 2, r, 0xEEB688E8);

        for (int i = -r * 2; i <= r * 2; i += 3) {
            float norm = i / (float) (r * 2);
            if (Math.abs(norm) > 0.95f) continue;
            int rx = px + i;
            int ry = py + Math.round(norm * 10f) - Math.round((float) Math.sqrt(Math.max(0f, 1f - norm * norm)) * 6f);
            ctx.fill(rx, ry, rx + 4, ry + 3, 0xCCF5D6FF);
        }
    }

    private void drawFloatingIslands(DrawContext ctx, float time) {
        drawIsland(ctx, (int) (this.width * 0.24f), (int) (this.height * 0.44f + Math.sin(time * 1.3f) * 4f), 1.0f);
        drawIsland(ctx, (int) (this.width * 0.54f), (int) (this.height * 0.33f + Math.cos(time * 1.1f) * 3f), 0.72f);
        drawIsland(ctx, (int) (this.width * 0.88f), (int) (this.height * 0.56f + Math.sin(time * 1.5f + 1f) * 3f), 0.65f);
    }

    private void drawIsland(DrawContext ctx, int cx, int cy, float s) {
        int w = Math.round(66 * s);
        int h = Math.round(14 * s);
        Render2DUtils.fillRoundedRect(ctx, cx - w / 2, cy, w, h, Math.max(4, Math.round(7 * s)), 0xE6D8E8FF);
        int coneW = Math.round(w * 0.78f);
        int coneH = Math.round(24 * s);
        for (int i = 0; i < coneH; i++) {
            float t = i / (float) coneH;
            int rw = Math.max(2, Math.round(coneW * (1f - t)));
            ctx.fill(cx - rw / 2, cy + h + i, cx + rw / 2, cy + h + i + 1, 0xE63D2E66);
        }
        // Мини-ёлочки
        for (int tIdx = -1; tIdx <= 1; tIdx++) {
            int tx = cx + Math.round(tIdx * 16 * s);
            int th = Math.round((tIdx == 0 ? 22 : 16) * s);
            for (int y = 0; y < th; y++) {
                int rw = Math.max(2, Math.round((12 * s) * (1f - y / (float) th)));
                ctx.fill(tx - rw / 2, cy - y, tx + rw / 2, cy - y + 1, 0xFF69A8D9);
            }
        }
    }

    private void drawMountainsAndSnow(DrawContext ctx) {
        int baseY = (int) (this.height * 0.78f);
        int[] peaksX = {
                Math.round(this.width * 0.10f),
                Math.round(this.width * 0.28f),
                Math.round(this.width * 0.50f),
                Math.round(this.width * 0.74f),
                Math.round(this.width * 0.92f)
        };
        int[] peaksH = {90, 120, 82, 108, 76};

        for (int i = 0; i < peaksX.length; i++) {
            int px = peaksX[i];
            int ph = peaksH[i];
            for (int y = 0; y < ph; y++) {
                float t = y / (float) ph;
                int halfW = Math.max(2, Math.round(ph * 1.15f * t));
                int color = (y < ph * 0.28f) ? 0xFFE8F4FF : 0xFF472C7A;
                ctx.fill(px - halfW, baseY - ph + y, px + halfW, baseY - ph + y + 1, color);
            }
        }

        // Сугробы
        ctx.fillGradient(0, baseY - 12, this.width, this.height, 0xFFE9E2FF, 0xFFD8D0F5);
        Render2DUtils.fillRoundedRect(ctx, -20, baseY - 6, this.width + 40, this.height - baseY + 30, 32, 0xFFF3EEFF);
    }

    private void drawIceCrystals(DrawContext ctx) {
        int baseY = (int) (this.height * 0.80f);
        drawCrystal(ctx, 26, baseY - 46, 18, 52);
        drawCrystal(ctx, 52, baseY - 34, 14, 38);
        drawCrystal(ctx, this.width - 42, baseY - 48, 20, 54);
        drawCrystal(ctx, this.width - 66, baseY - 32, 13, 36);
    }

    private void drawCrystal(DrawContext ctx, int x, int y, int w, int h) {
        Render2DUtils.fillRoundedRect(ctx, x, y, w, h, 4, 0xCC7CE8FF);
        Render2DUtils.fillRoundedRect(ctx, x + 2, y + 3, Math.max(2, w / 3), h - 6, 2, 0xAAE7FCFF);
    }

    private void drawCalicoCatWithScarf(DrawContext ctx, float time) {
        int bob = Math.round((float) Math.sin(time * 2.4f) * 2f);
        int cx = Math.min(this.width - 54, Math.max(120, Math.round(this.width * 0.72f)));
        int cy = (int) (this.height * 0.80f) + bob;

        int outline = 0xFF2B1D38;
        int white = 0xFFFDFBF9;
        int ginger = 0xFFF59A38;
        int dark = 0xFF3A3444;
        int scarf = 0xFF39C5D6;
        int pink = 0xFFFF9BB3;

        // Тень
        Render2DUtils.fillRoundedRect(ctx, cx - 32, cy + 16 - bob, 64, 10, 5, 0x443B325E);

        // Хвост (рыжий)
        Render2DUtils.fillRoundedRect(ctx, cx + 18, cy - 10, 22, 10, 5, outline);
        Render2DUtils.fillRoundedRect(ctx, cx + 20, cy - 8, 18, 6, 3, ginger);
        Render2DUtils.fillRoundedRect(ctx, cx + 30, cy - 22, 10, 18, 5, outline);
        Render2DUtils.fillRoundedRect(ctx, cx + 32, cy - 20, 6, 14, 3, ginger);

        // Тело
        Render2DUtils.fillRoundedRect(ctx, cx - 26, cy - 16, 52, 34, 16, outline);
        Render2DUtils.fillRoundedRect(ctx, cx - 24, cy - 14, 48, 30, 14, white);
        Render2DUtils.fillRoundedRect(ctx, cx - 24, cy + 2, 18, 14, 7, dark);
        Render2DUtils.fillRoundedRect(ctx, cx + 10, cy + 2, 14, 14, 7, ginger);

        // Голубой шарф
        Render2DUtils.fillRoundedRect(ctx, cx - 22, cy - 14, 44, 10, 5, outline);
        Render2DUtils.fillRoundedRect(ctx, cx - 20, cy - 12, 40, 6, 3, scarf);
        Render2DUtils.fillRoundedRect(ctx, cx + 6, cy - 8, 8, 16, 3, scarf);

        // Уши (левое рыжее, правое тёмное)
        Render2DUtils.fillRoundedRect(ctx, cx - 25, cy - 48, 16, 18, 5, outline);
        Render2DUtils.fillRoundedRect(ctx, cx - 23, cy - 46, 12, 14, 4, ginger);
        Render2DUtils.fillRoundedRect(ctx, cx + 9, cy - 48, 16, 18, 5, outline);
        Render2DUtils.fillRoundedRect(ctx, cx + 11, cy - 46, 12, 14, 4, dark);

        // Голова
        Render2DUtils.fillRoundedRect(ctx, cx - 28, cy - 40, 56, 32, 15, outline);
        Render2DUtils.fillRoundedRect(ctx, cx - 26, cy - 38, 52, 28, 13, white);

        // Большие глаза с бликами
        Render2DUtils.fillRoundedRect(ctx, cx - 18, cy - 30, 12, 13, 6, 0xFF4B2E7A);
        ctx.fill(cx - 16, cy - 28, cx - 12, cy - 24, 0xFFFFFFFF);
        Render2DUtils.fillRoundedRect(ctx, cx + 6, cy - 30, 12, 13, 6, 0xFF4B2E7A);
        ctx.fill(cx + 8, cy - 28, cx + 12, cy - 24, 0xFFFFFFFF);

        // Щёчки, носик и ротик
        ctx.fill(cx - 23, cy - 20, cx - 17, cy - 17, pink);
        ctx.fill(cx + 17, cy - 20, cx + 23, cy - 17, pink);
        ctx.fill(cx - 2, cy - 21, cx + 2, cy - 19, pink);
        ctx.fill(cx - 5, cy - 17, cx + 5, cy - 16, outline);

        // Усы
        ctx.fill(cx - 38, cy - 23, cx - 27, cy - 22, outline);
        ctx.fill(cx - 38, cy - 19, cx - 27, cy - 18, outline);
        ctx.fill(cx + 27, cy - 23, cx + 38, cy - 22, outline);
        ctx.fill(cx + 27, cy - 19, cx + 38, cy - 18, outline);

        // Лапки
        Render2DUtils.fillRoundedRect(ctx, cx - 12, cy + 8, 10, 12, 4, outline);
        Render2DUtils.fillRoundedRect(ctx, cx - 10, cy + 9, 6, 10, 3, white);
        Render2DUtils.fillRoundedRect(ctx, cx + 2, cy + 8, 10, 12, 4, outline);
        Render2DUtils.fillRoundedRect(ctx, cx + 4, cy + 9, 6, 10, 3, white);
    }

    private void drawSparks(DrawContext ctx, float time) {
        for (Spark s : sparks) {
            float pulse = 0.45f + 0.55f * (float) Math.sin(time * s.speed + s.phase);
            int alpha = Math.round(pulse * 190f);
            int sx = Math.round(s.xNorm * this.width);
            int sy = Math.round(s.yNorm * this.height + (float) Math.sin(time * 1.2f + s.phase) * 3f);
            ctx.fill(sx - 1, sy - 1, sx + 2, sy + 2, (alpha << 24) | 0xFFE9A8);
        }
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
