package su.magmaworld.monstervisuals.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import su.magmaworld.monstervisuals.MonsterVisualsClient;
import su.magmaworld.monstervisuals.i18n.LanguageManager;
import su.magmaworld.monstervisuals.module.Category;
import su.magmaworld.monstervisuals.module.Module;
import su.magmaworld.monstervisuals.render.Render2DUtils;
import su.magmaworld.monstervisuals.setting.BooleanSetting;
import su.magmaworld.monstervisuals.setting.ColorSetting;
import su.magmaworld.monstervisuals.setting.ModeSetting;
import su.magmaworld.monstervisuals.setting.MultiSelectSetting;
import su.magmaworld.monstervisuals.setting.NumberSetting;
import su.magmaworld.monstervisuals.setting.Setting;
import su.magmaworld.monstervisuals.theme.Theme;

import java.util.List;
import java.util.Locale;

public class ClickGuiScreen extends Screen {
    private Category selectedCategory = Category.COMBAT;
    private TextFieldWidget searchField;
    private Module expandedModule = null;
    private Module listeningModule = null;
    private NumberSetting draggingSlider = null;
    private int dragSliderX = 0;
    private int dragSliderW = 1;
    private int scrollOffset = 0;
    private String statusMessage = "";
    private long statusUntil = 0L;

    public ClickGuiScreen() {
        super(Text.literal("MonsterVisuals ClickGUI"));
    }

    private int panelW() {
        return Math.max(300, Math.min(600, this.width - 20));
    }

    private int panelH() {
        return Math.max(210, Math.min(350, this.height - 20));
    }

    private int left() {
        return (this.width - panelW()) / 2;
    }

    private int top() {
        return (this.height - panelH()) / 2;
    }

    private int sidebarW() {
        return Math.max(96, Math.min(148, (int) (panelW() * 0.26f)));
    }

    @Override
    protected void init() {
        int left = left();
        int top = top();
        int sideW = sidebarW();

        searchField = new TextFieldWidget(this.textRenderer, left + 10, top + 35, sideW - 20, 17, Text.literal("Search"));
        searchField.setPlaceholder(Text.literal(LanguageManager.tr("ui.search")));
        this.addSelectableChild(searchField);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        Theme theme = MonsterVisualsClient.themes().getActive();
        int accent = MonsterVisualsClient.themes().accentColor(0f);

        int pw = panelW();
        int ph = panelH();
        int left = left();
        int top = top();
        int sideW = sidebarW();

        int bgOuter = 0xEE0B0812;
        int bgCard = 0xEE161124;
        int border = 0x889D00FF;

        // Внешняя панель и акцентная рамка
        Render2DUtils.fillRoundedRect(context, left - 1, top - 1, pw + 2, ph + 2, 11, border);
        Render2DUtils.fillRoundedRect(context, left, top, pw, ph, 10, bgOuter);

        // Шапка
        Render2DUtils.fillRoundedRect(context, left + 6, top + 6, pw - 12, 23, 7, bgCard);
        context.fill(left + 10, top + 28, left + pw - 10, top + 29, accent);
        context.drawText(this.textRenderer, "MONSTER VISUALS", left + 14, top + 14, accent, false);

        String langLabel = LanguageManager.getLang().toUpperCase(Locale.ROOT);
        int langW = this.textRenderer.getWidth(langLabel) + 16;
        int langX = left + pw - 12 - langW;
        Render2DUtils.fillRoundedRect(context, langX, top + 10, langW, 15, 5, 0xFF231B36);
        context.drawText(this.textRenderer, langLabel, langX + 8, top + 14, theme.textArgb(), false);

        // Поиск
        if (searchField != null) {
            searchField.setX(left + 10);
            searchField.setY(top + 35);
            searchField.setWidth(sideW - 20);
            searchField.render(context, mouseX, mouseY, delta);
        }

        // Категории (компактный шаг, чтобы "Клиент" не наезжал на футер)
        int catY = top + 57;
        int catH = 18;
        for (Category cat : Category.values()) {
            boolean active = cat == selectedCategory;
            int catBg = active ? accent : bgCard;
            Render2DUtils.fillRoundedRect(context, left + 10, catY, sideW - 20, catH, 5, catBg);
            context.drawText(this.textRenderer, cat.displayName(), left + 16, catY + 5, 0xFFFFFFFF, false);
            catY += 21;
        }

        // Список модулей и их настроек
        int modX = left + sideW + 6;
        int modY = top + 35;
        int modW = pw - sideW - 16;
        int modAreaH = ph - 71;

        Render2DUtils.fillRoundedRect(context, modX, modY, modW, modAreaH, 8, 0x99110D1C);

        String query = searchField != null ? searchField.getText().trim().toLowerCase(Locale.ROOT) : "";
        List<Module> list = MonsterVisualsClient.modules().byCategory(selectedCategory).stream()
                .filter(m -> query.isEmpty() || m.getId().toLowerCase(Locale.ROOT).contains(query))
                .toList();

        context.enableScissor(modX + 4, modY + 4, modX + modW - 4, modY + modAreaH - 4);
        int rowY = modY + 6 - scrollOffset;

        for (Module m : list) {
            boolean hovered = mouseX >= modX + 6 && mouseX <= modX + modW - 6 && mouseY >= rowY && mouseY <= rowY + 26;
            int cardColor = m.isEnabled() ? 0xFF241738 : (hovered ? 0xFF1D162E : bgCard);

            Render2DUtils.fillRoundedRect(context, modX + 6, rowY, modW - 12, 26, 6, cardColor);
            if (m.isEnabled()) {
                context.fill(modX + 6, rowY + 4, modX + 9, rowY + 22, accent);
            }

            context.drawText(this.textRenderer, m.getId(), modX + 15, rowY + 9, 0xFFF5F3FF, false);

            String bindName = (listeningModule == m)
                    ? "..."
                    : (m.getKeyBind() == GLFW.GLFW_KEY_UNKNOWN ? "NONE" : keyLabel(m.getKeyBind()));
            String bindText = "[" + bindName + "]";
            int bw = this.textRenderer.getWidth(bindText) + 10;
            int bxBind = modX + modW - 12 - bw;
            Render2DUtils.fillRoundedRect(context, bxBind, rowY + 5, bw, 16, 4, 0xFF120D1E);
            context.drawText(this.textRenderer, bindText, bxBind + 5, rowY + 9, 0xFFD8C8FF, false);

            rowY += 29;

            if (expandedModule == m) {
                for (Setting<?> raw : m.getSettings()) {
                    rowY = renderSetting(context, raw, modX + 14, rowY, modW - 28, accent, theme.textArgb());
                }
            }
        }
        context.disableScissor();

        // Футер
        int footY = top + ph - 29;
        int btnH = 21;
        int bx = left + 10;

        drawButton(context, bx, footY, 72, btnH, LanguageManager.tr("ui.save"), bgCard, theme.textArgb());
        bx += 77;
        drawButton(context, bx, footY, 72, btnH, LanguageManager.tr("ui.load"), bgCard, theme.textArgb());
        bx += 77;
        drawButton(context, bx, footY, 78, btnH, LanguageManager.tr("ui.rainbow"),
                MonsterVisualsClient.themes().isRainbow() ? accent : bgCard, 0xFFFFFFFF);
        bx += 83;
        drawButton(context, bx, footY, 96, btnH, LanguageManager.tr("ui.themes") + ": " + theme.name(), bgCard, 0xFFE100FF);

        if (System.currentTimeMillis() < statusUntil && !statusMessage.isEmpty()) {
            context.drawText(this.textRenderer, statusMessage,
                    left + pw - 12 - this.textRenderer.getWidth(statusMessage), footY + 7, 0xFF5CE1E6, false);
        }
    }

    private int renderSetting(DrawContext ctx, Setting<?> raw, int x, int y, int w, int accent, int textColor) {
        if (raw instanceof BooleanSetting bool) {
            Render2DUtils.fillRoundedRect(ctx, x, y, w, 18, 4, 0xCC130E20);
            ctx.drawText(this.textRenderer, bool.getName(), x + 6, y + 5, textColor, false);
            int pillColor = bool.getValue() ? accent : 0xFF3A2F52;
            Render2DUtils.fillRoundedRect(ctx, x + w - 28, y + 4, 22, 10, 5, pillColor);
            return y + 21;
        }
        if (raw instanceof NumberSetting num) {
            Render2DUtils.fillRoundedRect(ctx, x, y, w, 22, 4, 0xCC130E20);
            String valStr = String.format(Locale.ROOT, "%.2f", num.getValue());
            ctx.drawText(this.textRenderer, num.getName() + ": " + valStr, x + 6, y + 3, textColor, false);

            int sx = x + 6;
            int sy = y + 14;
            int sw = w - 12;
            ctx.fill(sx, sy, sx + sw, sy + 4, 0xFF2B223F);
            double ratio = (num.getValue() - num.getMin()) / Math.max(0.0001, num.getMax() - num.getMin());
            ctx.fill(sx, sy, sx + (int) Math.round(sw * ratio), sy + 4, accent);
            return y + 25;
        }
        if (raw instanceof ModeSetting mode) {
            Render2DUtils.fillRoundedRect(ctx, x, y, w, 18, 4, 0xCC130E20);
            ctx.drawText(this.textRenderer, mode.getName() + ": " + mode.getValue(), x + 6, y + 5, accent, false);
            return y + 21;
        }
        if (raw instanceof MultiSelectSetting multi) {
            Render2DUtils.fillRoundedRect(ctx, x, y, w, 18, 4, 0xCC130E20);
            String joined = String.join(", ", multi.getValue());
            ctx.drawText(this.textRenderer, multi.getName() + ": [" + joined + "]", x + 6, y + 5, textColor, false);
            return y + 21;
        }
        if (raw instanceof ColorSetting color) {
            Render2DUtils.fillRoundedRect(ctx, x, y, w, 18, 4, 0xCC130E20);
            ctx.drawText(this.textRenderer, color.getName(), x + 6, y + 5, textColor, false);
            Render2DUtils.fillRoundedRect(ctx, x + w - 28, y + 4, 22, 10, 3, color.getValue());
            return y + 21;
        }
        return y;
    }

    private void drawButton(DrawContext ctx, int x, int y, int w, int h, String text, int bg, int fg) {
        Render2DUtils.fillRoundedRect(ctx, x, y, w, h, 6, bg);
        int tx = x + Math.max(5, (w - this.textRenderer.getWidth(text)) / 2);
        ctx.drawText(this.textRenderer, text, tx, y + 7, fg, false);
    }

    private String keyLabel(int keyCode) {
        String name = GLFW.glfwGetKeyName(keyCode, 0);
        return name == null ? "KEY_" + keyCode : name.toUpperCase(Locale.ROOT);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (searchField != null && searchField.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        int pw = panelW();
        int ph = panelH();
        int left = left();
        int top = top();
        int sideW = sidebarW();

        // Переключатель языка
        String langLabel = LanguageManager.getLang().toUpperCase(Locale.ROOT);
        int langW = this.textRenderer.getWidth(langLabel) + 16;
        int langX = left + pw - 12 - langW;
        if (hit(mouseX, mouseY, langX, top + 10, langW, 15)) {
            LanguageManager.setLang("ru".equals(LanguageManager.getLang()) ? "en" : "ru");
            return true;
        }

        // Категории
        int catY = top + 57;
        for (Category cat : Category.values()) {
            if (hit(mouseX, mouseY, left + 10, catY, sideW - 20, 18)) {
                selectedCategory = cat;
                expandedModule = null;
                scrollOffset = 0;
                return true;
            }
            catY += 21;
        }

        // Модули и настройки
        int modX = left + sideW + 6;
        int modY = top + 35;
        int modW = pw - sideW - 16;
        int modAreaH = ph - 71;

        String query = searchField != null ? searchField.getText().trim().toLowerCase(Locale.ROOT) : "";
        List<Module> list = MonsterVisualsClient.modules().byCategory(selectedCategory).stream()
                .filter(m -> query.isEmpty() || m.getId().toLowerCase(Locale.ROOT).contains(query))
                .toList();

        int rowY = modY + 6 - scrollOffset;
        for (Module m : list) {
            if (mouseY >= modY && mouseY <= modY + modAreaH && hit(mouseX, mouseY, modX + 6, rowY, modW - 12, 26)) {
                if (button == 0) {
                    m.toggle();
                } else if (button == 1) {
                    expandedModule = (expandedModule == m) ? null : m;
                } else if (button == 2) {
                    listeningModule = m;
                }
                return true;
            }
            rowY += 29;

            if (expandedModule == m) {
                for (Setting<?> raw : m.getSettings()) {
                    int sx = modX + 14;
                    int sw = modW - 28;
                    if (raw instanceof BooleanSetting bool && hit(mouseX, mouseY, sx, rowY, sw, 18)) {
                        bool.toggle();
                        return true;
                    }
                    if (raw instanceof NumberSetting num && hit(mouseX, mouseY, sx, rowY, sw, 22)) {
                        draggingSlider = num;
                        dragSliderX = sx + 6;
                        dragSliderW = Math.max(1, sw - 12);
                        updateSliderFromMouse(mouseX);
                        return true;
                    }
                    if (raw instanceof ModeSetting mode && hit(mouseX, mouseY, sx, rowY, sw, 18)) {
                        mode.cycle();
                        return true;
                    }
                    if (raw instanceof MultiSelectSetting multi && hit(mouseX, mouseY, sx, rowY, sw, 18)) {
                        List<String> opts = multi.getOptions();
                        if (!opts.isEmpty()) {
                            String first = opts.get(0);
                            for (String opt : opts) {
                                if (!multi.getValue().contains(opt)) {
                                    first = opt;
                                    break;
                                }
                            }
                            multi.toggleOption(first);
                        }
                        return true;
                    }
                    if (raw instanceof ColorSetting color && hit(mouseX, mouseY, sx, rowY, sw, 18)) {
                        int[] palette = {0xFF9D00FF, 0xFFE100FF, 0xFFFF2A85, 0xFF00C2FF, 0xFFFF2A1F};
                        int cur = color.getValue();
                        int next = palette[0];
                        for (int i = 0; i < palette.length; i++) {
                            if (palette[i] == cur) {
                                next = palette[(i + 1) % palette.length];
                                break;
                            }
                        }
                        color.setValue(next);
                        return true;
                    }
                    rowY += (raw instanceof NumberSetting) ? 25 : 21;
                }
            }
        }

        // Футер
        int footY = top + ph - 29;
        int bx = left + 10;
        if (hit(mouseX, mouseY, bx, footY, 72, 21)) {
            MonsterVisualsClient.configs().save("default", MonsterVisualsClient.modules(), MonsterVisualsClient.themes());
            setStatus("Saved");
            return true;
        }
        bx += 77;
        if (hit(mouseX, mouseY, bx, footY, 72, 21)) {
            MonsterVisualsClient.configs().load("default", MonsterVisualsClient.modules(), MonsterVisualsClient.themes());
            setStatus("Loaded");
            return true;
        }
        bx += 77;
        if (hit(mouseX, mouseY, bx, footY, 78, 21)) {
            MonsterVisualsClient.themes().setRainbow(!MonsterVisualsClient.themes().isRainbow());
            return true;
        }
        bx += 83;
        if (hit(mouseX, mouseY, bx, footY, 96, 21)) {
            Theme current = MonsterVisualsClient.themes().getActive();
            String nextId = switch (current.id()) {
                case "purple" -> "pink";
                case "pink" -> "cyan";
                case "cyan" -> "custom";
                default -> "purple";
            };
            MonsterVisualsClient.themes().setActive(nextId);
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingSlider != null) {
            updateSliderFromMouse(mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggingSlider != null) {
            draggingSlider = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void updateSliderFromMouse(double mouseX) {
        if (draggingSlider == null) return;
        double ratio = (mouseX - dragSliderX) / (double) dragSliderW;
        ratio = Math.max(0.0, Math.min(1.0, ratio));
        double val = draggingSlider.getMin() + ratio * (draggingSlider.getMax() - draggingSlider.getMin());
        draggingSlider.setValue(val);
    }

    private boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private void setStatus(String msg) {
        this.statusMessage = msg;
        this.statusUntil = System.currentTimeMillis() + 1800L;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollOffset = Math.max(0, scrollOffset - (int) (verticalAmount * 24));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (listeningModule != null) {
            listeningModule.setKeyBind(keyCode == GLFW.GLFW_KEY_ESCAPE ? GLFW.GLFW_KEY_UNKNOWN : keyCode);
            listeningModule = null;
            return true;
        }
        if (searchField != null && searchField.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
