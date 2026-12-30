package su.magmaworld.monstervisuals.hud.elements;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import su.magmaworld.monstervisuals.hud.HudElement;
import su.magmaworld.monstervisuals.render.Render2DUtils;

import java.util.Locale;

public class TargetHudElement extends HudElement {
    private LivingEntity lastTarget;
    private long lastSeenMs;

    public TargetHudElement(float x, float y, boolean enabled) {
        super("target_hud", x, y, enabled);
    }

    @Override
    public void render(DrawContext context, MinecraftClient client, float tickDelta, int accentColor, int bgColor, int textColor) {
        if (client.player == null || client.world == null) return;

        LivingEntity target = null;
        if (client.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity living) {
            target = living;
            lastTarget = living;
            lastSeenMs = System.currentTimeMillis();
        } else if (lastTarget != null && lastTarget.isAlive() && System.currentTimeMillis() - lastSeenMs < 2500L) {
            target = lastTarget;
        }

        if (target == null) {
            setBounds(130, 38);
            return;
        }

        int w = 148;
        int h = 42;
        setBounds(w, h);

        Render2DUtils.fillRoundedRect(context, 0, 0, w, h, 6, bgColor);
        context.fill(0, 0, 3, h, accentColor);

        String name = target.getName().getString();
        float hp = Math.max(0f, target.getHealth());
        float maxHp = Math.max(1f, target.getMaxHealth());
        float ratio = Math.min(1f, hp / maxHp);

        context.drawText(client.textRenderer, name, 10, 6, textColor, false);
        String hpText = String.format(Locale.ROOT, "%.1f HP", hp);
        context.drawText(client.textRenderer, hpText, w - 8 - client.textRenderer.getWidth(hpText), 6, 0xFFFF2A1F, false);

        int barX = 10;
        int barY = 20;
        int barW = w - 20;
        int barH = 6;
        Render2DUtils.fillRoundedRect(context, barX, barY, barW, barH, 3, 0x66000000);
        Render2DUtils.fillRoundedRect(context, barX, barY, Math.round(barW * ratio), barH, 3, accentColor);

        String meta = target instanceof PlayerEntity player
                ? "Ping: " + (client.getNetworkHandler() != null && client.getNetworkHandler().getPlayerListEntry(player.getUuid()) != null
                ? client.getNetworkHandler().getPlayerListEntry(player.getUuid()).getLatency() + "ms" : "?")
                : String.format(Locale.ROOT, "Dist: %.1fm", client.player.distanceTo(target));
        context.drawText(client.textRenderer, meta, 10, 30, 0xFFBBBBCC, false);
    }
}
