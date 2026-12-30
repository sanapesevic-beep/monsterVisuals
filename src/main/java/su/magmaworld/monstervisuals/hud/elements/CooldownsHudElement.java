package su.magmaworld.monstervisuals.hud.elements;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import su.magmaworld.monstervisuals.hud.HudElement;
import su.magmaworld.monstervisuals.render.Render2DUtils;

import java.util.List;

public class CooldownsHudElement extends HudElement {
    private static final List<net.minecraft.item.Item> TRACKED = List.of(
            Items.ENDER_PEARL, Items.CHORUS_FRUIT, Items.SHIELD, Items.WIND_CHARGE
    );

    public CooldownsHudElement(float x, float y, boolean enabled) {
        super("cooldowns", x, y, enabled);
    }

    @Override
    public void render(DrawContext context, MinecraftClient client, float tickDelta, int accentColor, int bgColor, int textColor) {
        if (client.player == null) return;
        int yPos = 0;
        int drawn = 0;
        for (net.minecraft.item.Item item : TRACKED) {
            ItemStack stack = item.getDefaultStack();
            float progress = client.player.getItemCooldownManager().getCooldownProgress(stack, tickDelta);
            if (progress <= 0f) continue;

            int pct = Math.round(progress * 100f);
            String label = item.getName().getString() + " " + pct + "%";
            int rowW = Math.max(92, client.textRenderer.getWidth(label) + 26);

            Render2DUtils.fillRoundedRect(context, 0, yPos, rowW, 18, 4, bgColor);
            context.drawItem(stack, 2, yPos + 1);
            context.drawText(client.textRenderer, label, 22, yPos + 5, textColor, false);
            yPos += 20;
            drawn++;
        }
        setBounds(100, Math.max(16, drawn * 20));
    }
}
