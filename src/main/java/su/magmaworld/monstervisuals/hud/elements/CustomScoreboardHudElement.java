package su.magmaworld.monstervisuals.hud.elements;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import su.magmaworld.monstervisuals.hud.HudElement;
import su.magmaworld.monstervisuals.render.Render2DUtils;

import java.util.Collection;

public class CustomScoreboardHudElement extends HudElement {
    public CustomScoreboardHudElement(float x, float y, boolean enabled) {
        super("custom_scoreboard", x, y, enabled);
    }

    @Override
    public void render(DrawContext context, MinecraftClient client, float tickDelta, int accentColor, int bgColor, int textColor) {
        if (client.world == null) return;
        Scoreboard sb = client.world.getScoreboard();
        ScoreboardObjective obj = sb.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
        if (obj == null) {
            setBounds(110, 16);
            return;
        }

        Collection<ScoreboardEntry> entries = sb.getScoreboardEntries(obj);
        String title = obj.getDisplayName().getString();
        int maxW = client.textRenderer.getWidth(title) + 14;
        int count = Math.min(10, entries.size());
        int h = 18 + count * 11 + 6;

        for (ScoreboardEntry e : entries) {
            String line = e.name().getString();
            maxW = Math.max(maxW, client.textRenderer.getWidth(line) + 14);
        }
        setBounds(maxW, h);

        Render2DUtils.fillRoundedRect(context, 0, 0, maxW, h, 6, bgColor);
        context.fill(0, 0, maxW, 2, accentColor);
        context.drawText(client.textRenderer, title, 7, 6, accentColor, false);

        int yPos = 20;
        int shown = 0;
        for (ScoreboardEntry e : entries) {
            if (shown >= 10) break;
            context.drawText(client.textRenderer, e.name().getString(), 7, yPos, textColor, false);
            yPos += 11;
            shown++;
        }
    }
}
