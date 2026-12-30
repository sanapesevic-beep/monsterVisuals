package su.magmaworld.monstervisuals.hud.elements;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ClientBossBar;
import su.magmaworld.monstervisuals.hud.HudElement;
import su.magmaworld.monstervisuals.mixin.BossBarHudMixin;
import su.magmaworld.monstervisuals.render.Render2DUtils;

import java.util.Collection;

public class CustomBossBarHudElement extends HudElement {
    public CustomBossBarHudElement(float x, float y, boolean enabled) {
        super("custom_bossbar", x, y, enabled);
    }

    @Override
    public void render(DrawContext context, MinecraftClient client, float tickDelta, int accentColor, int bgColor, int textColor) {
        if (client.inGameHud == null) return;
        BossBarHudMixin accessor = (BossBarHudMixin) client.inGameHud.getBossBarHud();
        Collection<ClientBossBar> bars = accessor.monstervisuals$getBossBars().values();
        if (bars.isEmpty()) {
            setBounds(140, 14);
            return;
        }

        int w = 182;
        int yPos = 0;
        for (ClientBossBar bar : bars) {
            String title = bar.getName().getString();
            int barH = 18;
            Render2DUtils.fillRoundedRect(context, 0, yPos, w, barH, 5, bgColor);
            context.drawText(client.textRenderer, title, 6, yPos + 3, textColor, false);

            float pct = Math.max(0f, Math.min(1f, bar.getPercent()));
            Render2DUtils.fillRoundedRect(context, 6, yPos + 12, w - 12, 4, 2, 0x66000000);
            Render2DUtils.fillRoundedRect(context, 6, yPos + 12, Math.round((w - 12) * pct), 4, 2, accentColor);
            yPos += barH + 4;
        }
        setBounds(w, yPos);
    }
}
