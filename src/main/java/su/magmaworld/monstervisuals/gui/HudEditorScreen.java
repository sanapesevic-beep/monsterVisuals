package su.magmaworld.monstervisuals.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import su.magmaworld.monstervisuals.MonsterVisualsClient;
import su.magmaworld.monstervisuals.hud.HudElement;

public class HudEditorScreen extends Screen {
    public HudEditorScreen() {
        super(Text.literal("MonsterVisuals HUD Editor"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x55000000);
        MonsterVisualsClient.hud().renderAll(context, this.client, delta);

        int accent = MonsterVisualsClient.themes().accentColor(0f);
        for (HudElement el : MonsterVisualsClient.hud().getElements()) {
            if (!el.isEnabled()) continue;
            int x1 = Math.round(el.getX());
            int y1 = Math.round(el.getY());
            int x2 = Math.round(el.getX() + el.getWidth() * el.getScale());
            int y2 = Math.round(el.getY() + el.getHeight() * el.getScale());
            context.drawBorder(x1 - 1, y1 - 1, (x2 - x1) + 2, (y2 - y1) + 2, accent);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return MonsterVisualsClient.hud().mouseClicked(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        return MonsterVisualsClient.hud().mouseDragged(mouseX, mouseY, this.width, this.height)
                || super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return MonsterVisualsClient.hud().mouseReleased() || super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        return MonsterVisualsClient.hud().mouseScrolled(mouseX, mouseY, verticalAmount)
                || super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
