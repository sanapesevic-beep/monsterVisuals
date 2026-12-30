package su.magmaworld.monstervisuals.hud.elements;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import su.magmaworld.monstervisuals.hud.HudElement;
import su.magmaworld.monstervisuals.render.Render2DUtils;

import java.util.Collection;

public class EffectsHudElement extends HudElement {
    public EffectsHudElement(float x, float y, boolean enabled) {
        super("effects", x, y, enabled);
    }

    @Override
    public void render(DrawContext context, MinecraftClient client, float tickDelta, int accentColor, int bgColor, int textColor) {
        if (client.player == null) return;
        Collection<StatusEffectInstance> effects = client.player.getStatusEffects();
        if (effects.isEmpty()) {
            setBounds(80, 14);
            return;
        }

        int yPos = 0;
        int maxW = 90;
        for (StatusEffectInstance eff : effects) {
            int totalSec = Math.max(0, eff.getDuration() / 20);
            String label = eff.getEffectType().value().getName().getString() + " " + (totalSec / 60) + ":" + String.format("%02d", totalSec % 60);
            int rowW = client.textRenderer.getWidth(label) + 12;
            maxW = Math.max(maxW, rowW);
            Render2DUtils.fillRoundedRect(context, 0, yPos, rowW, 13, 3, bgColor);
            context.drawText(client.textRenderer, label, 5, yPos + 2, textColor, false);
            yPos += 14;
        }
        setBounds(maxW, yPos);
    }
}
