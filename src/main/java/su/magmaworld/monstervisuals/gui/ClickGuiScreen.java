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
import su.magmaworld.monstervisuals.theme.Theme;

import java.util.List;
import java.util.Locale;

public class ClickGuiScreen extends Screen {
    private Category selectedCategory = Category.COMBAT;
    private TextFieldWidget searchField;
    private Module listeningModule = null;
    private int scrollOffset = 0;
    private String statusMessage = "";
    private long statusUntil = 0L;

    public ClickGuiScreen() {
        super(Text.literal("MonsterVisuals ClickGUI"));
    }

    private int panelW() {
        return Math.max(300, Math.min(580, this.width - 24));
    }

    private int panelH() {
        return Math.max(200, Math.min(340, this.height - 24));
    }

    private int left() {
        return (this.width - panelW()) / 2;
    }

    private int top() {
        return (this.height - panelH()) / 2;
    }

    private int sidebarW() {
        return Math.max(96, Math.min(148, (int) (panelW() * 0.27f)));
    }

    @Override
    protected void init() {
        int left = left();
        int top = top();
        int sideW = sidebarW();

        searchField = new TextFieldWidget(this.textRenderer, left + 10, top + 36, sideW - 20, 18, Text.literal("Search"));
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

        int bgOuter = 0xE60B0812;
        int bgCard = 0xE6161124;
        int border = 0x669D00FF;

        // Внешняя карточка + тонкая акцентная рамка
        Render2DUtils.fillRoundedRect(context, left - 1, top - 1, pw + 2, ph + 2, 11, border);
        Render2DUtils.fillRoundedRect(context, left, top, pw, ph, 10, bgOuter);

        // Верхняя панель
        Render2DUtils.fillRoundedRect(context, left + 6, top + 6, pw - 12, 24, 7, bgCard);
        context.fill(left + 10, top + 29, left + pw - 10, top + 30, accent);

        context.drawText(this.textRenderer, "MONSTER VISUALS", left + 14, top + 14, accent, false);

        // Кнопка языка справа в шапке
        String langLabel = LanguageManager.getLang().toUpperCase(Locale.ROOT);
        int langW = this.textRenderer.getWidth(langLabel) + 18;
        int langX = left + pw - 12 - langW;
        Render2DUtils.fillRoundedRect(context, langX, top + 10, langW, 16, 5, 0xFF231B36);
        context.drawText(this.textRenderer, langLabel, langX + 9, top + 14, theme.textArgb(), false);

        // Поиск
        if (searchField != null) {
            searchField.setX(left + 10);
            searchField.setY(top + 36);
            searchField.setWidth(sideW - 20);
            searchField.render(context, mouseX, mouseY, delta);
        }

        // Категории
        int catY = top + 60;
        int catH = 20;
        for (Category cat : Category.values()) {
            boolean active = cat == selectedCategory;
            int catBg = active ? accent : bgCard;
            Render2DUtils.fillRoundedRect(context, left + 10, catY, sideW - 20, catH, 6, catBg);
            context.drawText(this.textRenderer, cat.displayName(), left + 18, catY + 6, 0xFFFFFFFF, false);
            catY += 24;
        }

        // Область модулей
        int modX = left + sideW + 6;
        int modY = top + 36;
        int modW = pw - sideW - 16;
        int modAreaH = ph - 74;

        Render2DUtils.fillRoundedRect(context, modX, modY, modW, modAreaH, 8, 0x99110D1C);

        String query = searchField != null ? searchField.getText().trim().toLowerCase(Locale.ROOT) : "";
        List<Module> list = MonsterVisualsClient.modules().byCategory(selectedCategory).stream()
                .filter(m -> query.isEmpty() || m.getId().toLowerCase(Locale.ROOT).contains(query))
                .toList();

        context.enableScissor(modX + 4, modY + 4, modX + modW - 4, modY + modAreaH - 4);
        int rowY = modY + 6 - scrollOffset;
        for (Module m : list) {
            boolean hovered = mouseX >= modX + 6 && mouseX <= modX + modW - 6 && mouseY >= rowY && mouseY <= rowY + 28;
            int cardColor = m.isEnabled() ? 0xFF241738 : (hovered ? 0xFF1D162E : bgCard);

            Render2DUtils.fillRoundedRect(context, modX + 6, rowY, modW - 12, 28, 6, cardColor);
            if (m.isEnabled()) {
                context.fill(modX + 6, rowY + 4, modX + 9, rowY + 24, accent);
            }

            context.drawText(this.textRenderer, m.getId(), modX + 16, rowY + 10, 0xFFF5F3FF, false);

            String bindName = (listeningModule == m)
                    ? "..."
                    : (m.getKeyBind() == GLFW.GLFW_KEY_UNKNOWN ? "NONE" : keyLabel(m.getKeyBind()));
            String bindText = "[" + bindName + "]";
            int bw = this.textRenderer.getWidth(bindText) + 10;
            Render2DUtils.fillRoundedRect(context, modX + modW - 12 - bw, rowY + 6, bw, 16, 4, 0xFF120D1E);
            context.drawText(this.textRenderer, bindText, modX + modW - 7 - bw, rowY + 10, 0xFFD8C8FF, false);

            rowY += 32;
        }
        context.disableScissor();

        // Футер: Save / Load / Rainbow / Theme
        int footY = top + ph - 30;
        int btnH = 22;
        int bx = left + 10;

        drawButton(context, bx, footY, 74, btnH, LanguageManager.tr("ui.save"), bgCard, theme.textArgb());
        bx += 80;
        drawButton(context, bx, footY, 74, btnH, LanguageManager.tr("ui.load"), bgCard, theme.textArgb());
        bx += 80;
        drawButton(context, bx, footY, 82, btnH, LanguageManager.tr("ui.rainbow"),
                MonsterVisualsClient.themes().isRainbow() ? accent : bgCard, 0xFFFFFFFF);
        bx += 88;
        drawButton(context, bx, footY, 96, btnH, LanguageManager.tr("ui.themes") + ": " + theme.name(), bgCard, 0xFFE100FF);

        if (System.currentTimeMillis() < statusUntil && !statusMessage.isEmpty()) {
            context.drawText(this.textRenderer, statusMessage, left + pw - 12 - this.textRenderer.getWidth(statusMessage), footY + 7, 0xFF5CE1E6, false);
        }
    }

    private void drawButton(DrawContext ctx, int x, int y, int w, int h, String text, int bg, int fg) {
        Render2DUtils.fillRoundedRect(ctx, x, y, w, h, 6, bg);
        int tx = x + Math.max(6, (w - this.textRenderer.getWidth(text)) / 2);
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

        // Язык
        String langLabel = LanguageManager.getLang().toUpperCase(Locale.ROOT);
        int langW = this.textRenderer.getWidth(langLabel) + 18;
        int langX = left + pw - 12 - langW;
        if (mouseX >= langX && mouseX <= langX + langW && mouseY >= top + 10 && mouseY <= top + 26) {
            LanguageManager.setLang("ru".equals(LanguageManager.getLang()) ? "en" : "ru");
            return true;
        }

        // Категории
        int catY = top + 60;
        for (Category cat : Category.values()) {
            if (mouseX >= left + 10 && mouseX <= left + sideW - 10 && mouseY >= catY && mouseY <= catY + 20) {
                selectedCategory = cat;
                scrollOffset = 0;
                return true;
            }
            catY += 24;
        }

        // Модули
        int modX = left + sideW + 6;
        int modY = top + 36;
        int modW = pw - sideW - 16;
        int modAreaH = ph - 74;

        String query = searchField != null ? searchField.getText().trim().toLowerCase(Locale.ROOT) : "";
        List<Module> list = MonsterVisualsClient.modules().byCategory(selectedCategory).stream()
                .filter(m -> query.isEmpty() || m.getId().toLowerCase(Locale.ROOT).contains(query))
                .toList();

        int rowY = modY + 6 - scrollOffset;
        for (Module m : list) {
            if (rowY + 28 >= modY && rowY <= modY + modAreaH
                    && mouseX >= modX + 6 && mouseX <= modX + modW - 6
                    && mouseY >= rowY && mouseY <= rowY + 28) {
                if (button == 0) m.toggle();
                else if (button == 1 || button == 2) listeningModule = m;
                return true;
            }
            rowY += 32;
        }

        // Футер
        int footY = top + ph - 30;
        int bx = left + 10;
        if (hit(mouseX, mouseY, bx, footY, 74, 22)) {
            MonsterVisualsClient.configs().save("default", MonsterVisualsClient.modules(), MonsterVisualsClient.themes());
            setStatus("Saved");
            return true;
        }
        bx += 80;
        if (hit(mouseX, mouseY, bx, footY, 74, 22)) {
            MonsterVisualsClient.configs().load("default", MonsterVisualsClient.modules(), MonsterVisualsClient.themes());
            setStatus("Loaded");
            return true;
        }
        bx += 80;
        if (hit(mouseX, mouseY, bx, footY, 82, 22)) {
            MonsterVisualsClient.themes().setRainbow(!MonsterVisualsClient.themes().isRainbow());
            return true;
        }
        bx += 88;
        if (hit(mouseX, mouseY, bx, footY, 96, 22)) {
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
