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

    public ClickGuiScreen() {
        super(Text.literal("MonsterVisuals ClickGUI"));
    }

    @Override
    protected void init() {
        int panelW = 540;
        int panelH = 320;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        searchField = new TextFieldWidget(this.textRenderer, left + 12, top + 34, 130, 18, Text.literal("Search"));
        searchField.setPlaceholder(Text.literal(LanguageManager.tr("ui.search")));
        this.addSelectableChild(searchField);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        Theme theme = MonsterVisualsClient.themes().getActive();
        int accent = MonsterVisualsClient.themes().accentColor(0f);

        int panelW = 540;
        int panelH = 320;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        Render2DUtils.fillRoundedRect(context, left, top, panelW, panelH, 10, theme.backgroundArgb());
        Render2DUtils.fillRoundedRect(context, left, top, panelW, 28, 10, theme.panelArgb());
        context.fill(left, top + 26, left + panelW, top + 28, accent);

        context.drawText(this.textRenderer, "MONSTERVISUALS", left + 14, top + 10, accent, false);
        context.drawText(this.textRenderer,
                LanguageManager.tr("ui.lang") + ": " + LanguageManager.getLang().toUpperCase(Locale.ROOT),
                left + panelW - 85, top + 10, theme.textArgb(), false);

        if (searchField != null) {
            searchField.render(context, mouseX, mouseY, delta);
        }

        int catY = top + 60;
        for (Category cat : Category.values()) {
            boolean active = cat == selectedCategory;
            int bg = active ? accent : theme.panelArgb();
            Render2DUtils.fillRoundedRect(context, left + 12, catY, 130, 22, 6, bg);
            context.drawText(this.textRenderer, cat.displayName(), left + 20, catY + 7, theme.textArgb(), false);
            catY += 27;
        }

        String query = searchField != null ? searchField.getText().trim().toLowerCase(Locale.ROOT) : "";
        List<Module> list = MonsterVisualsClient.modules().byCategory(selectedCategory).stream()
                .filter(m -> query.isEmpty() || m.getId().toLowerCase(Locale.ROOT).contains(query))
                .toList();

        int modX = left + 156;
        int modY = top + 34;
        int modW = panelW - 168;

        for (Module m : list) {
            int cardColor = m.isEnabled() ? theme.panelArgb() : theme.backgroundArgb();
            Render2DUtils.fillRoundedRect(context, modX, modY, modW, 30, 6, cardColor);
            if (m.isEnabled()) {
                context.fill(modX, modY + 4, modX + 3, modY + 26, accent);
            }
            context.drawText(this.textRenderer, m.getId(), modX + 10, modY + 6, theme.textArgb(), false);

            String bindLabel = (listeningModule == m)
                    ? "..."
                    : (m.getKeyBind() == GLFW.GLFW_KEY_UNKNOWN ? "NONE" : GLFW.glfwGetKeyName(m.getKeyBind(), 0));
            context.drawText(this.textRenderer,
                    LanguageManager.tr("ui.bind") + ": " + (bindLabel == null ? "KEY" : bindLabel.toUpperCase(Locale.ROOT)),
                    modX + modW - 95, modY + 11, 0xFFBBBBCC, false);

            modY += 35;
        }

        int footY = top + panelH - 32;
        Render2DUtils.fillRoundedRect(context, left + 12, footY, 95, 22, 6, theme.panelArgb());
        context.drawText(this.textRenderer, LanguageManager.tr("ui.save"), left + 24, footY + 7, theme.textArgb(), false);

        Render2DUtils.fillRoundedRect(context, left + 114, footY, 95, 22, 6, theme.panelArgb());
        context.drawText(this.textRenderer, LanguageManager.tr("ui.load"), left + 126, footY + 7, theme.textArgb(), false);

        Render2DUtils.fillRoundedRect(context, left + 216, footY, 105, 22, 6,
                MonsterVisualsClient.themes().isRainbow() ? accent : theme.panelArgb());
        context.drawText(this.textRenderer, LanguageManager.tr("ui.rainbow"), left + 228, footY + 7, theme.textArgb(), false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (searchField != null && searchField.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        int panelW = 540;
        int panelH = 320;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        if (mouseX >= left + panelW - 85 && mouseX <= left + panelW - 12 && mouseY >= top + 6 && mouseY <= top + 24) {
            LanguageManager.setLang("ru".equals(LanguageManager.getLang()) ? "en" : "ru");
            return true;
        }

        int catY = top + 60;
        for (Category cat : Category.values()) {
            if (mouseX >= left + 12 && mouseX <= left + 142 && mouseY >= catY && mouseY <= catY + 22) {
                selectedCategory = cat;
                return true;
            }
            catY += 27;
        }

        String query = searchField != null ? searchField.getText().trim().toLowerCase(Locale.ROOT) : "";
        List<Module> list = MonsterVisualsClient.modules().byCategory(selectedCategory).stream()
                .filter(m -> query.isEmpty() || m.getId().toLowerCase(Locale.ROOT).contains(query))
                .toList();

        int modX = left + 156;
        int modY = top + 34;
        int modW = panelW - 168;
        for (Module m : list) {
            if (mouseX >= modX && mouseX <= modX + modW && mouseY >= modY && mouseY <= modY + 30) {
                if (button == 0) m.toggle();
                else if (button == 2) listeningModule = m;
                return true;
            }
            modY += 35;
        }

        int footY = top + panelH - 32;
        if (mouseX >= left + 12 && mouseX <= left + 107 && mouseY >= footY && mouseY <= footY + 22) {
            MonsterVisualsClient.configs().save("default", MonsterVisualsClient.modules(), MonsterVisualsClient.themes());
            return true;
        }
        if (mouseX >= left + 114 && mouseX <= left + 209 && mouseY >= footY && mouseY <= footY + 22) {
            MonsterVisualsClient.configs().load("default", MonsterVisualsClient.modules(), MonsterVisualsClient.themes());
            return true;
        }
        if (mouseX >= left + 216 && mouseX <= left + 321 && mouseY >= footY && mouseY <= footY + 22) {
            MonsterVisualsClient.themes().setRainbow(!MonsterVisualsClient.themes().isRainbow());
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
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
