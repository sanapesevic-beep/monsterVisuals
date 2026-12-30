package su.magmaworld.monstervisuals.hud.elements;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import su.magmaworld.monstervisuals.MonsterVisualsClient;
import su.magmaworld.monstervisuals.hud.HudElement;
import su.magmaworld.monstervisuals.module.Module;
import su.magmaworld.monstervisuals.render.Render2DUtils;

import java.util.Comparator;
import java.util.List;

public class ArrayListHudElement extends HudElement {
    public ArrayListHudElement(float x, float y, boolean enabled) {
        super("array_list", x, y, enabled);
    }

    @Override
    public void render(DrawContext context, MinecraftClient client, float tickDelta, int accentColor, int bgColor, int textColor) {
        List<Module> active = MonsterVisualsClient.modules().getAll().stream()
                .filter(Module::isEnabled)
                .sorted(Comparator.comparingInt((Module m) -> -client.textRenderer.getWidth(m.getId())))
                .toList();

        if (active.isEmpty()) {
            setBounds(80, 14);
            return;
        }

        int maxW = 0;
        int yPos = 0;
        int idx = 0;
        for (Module m : active) {
            String name = m.getId();
            int tw = client.textRenderer.getWidth(name);
            int rowW = tw + 10;
            maxW = Math.max(maxW, rowW);
            int rowColor = MonsterVisualsClient.themes().accentColor(idx * 0.12f);

            Render2DUtils.fillRoundedRect(context, 0, yPos, rowW, 13, 3, bgColor);
            context.fill(rowW - 2, yPos, rowW, yPos + 13, rowColor);
            context.drawText(client.textRenderer, name, 4, yPos + 2, textColor, false);

            yPos += 14;
            idx++;
        }
        setBounds(maxW, yPos);
    }
}
