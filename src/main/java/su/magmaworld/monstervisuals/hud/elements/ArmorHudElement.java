package su.magmaworld.monstervisuals.hud.elements;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import su.magmaworld.monstervisuals.hud.HudElement;
import su.magmaworld.monstervisuals.render.Render2DUtils;

public class ArmorHudElement extends HudElement {
    public ArmorHudElement(float x, float y, boolean enabled) {
        super("armor", x, y, enabled);
    }

    @Override
    public void render(DrawContext context, MinecraftClient client, float tickDelta, int accentColor, int bgColor, int textColor) {
        if (client.player == null) return;
        int w = 88;
        int h = 26;
        setBounds(w, h);

        Render2DUtils.fillRoundedRect(context, 0, 0, w, h, 5, bgColor);

        int xPos = 4;
        for (int i = 3; i >= 0; i--) {
            ItemStack stack = client.player.getInventory().getArmorStack(i);
            if (!stack.isEmpty()) {
                context.drawItem(stack, xPos, 2);
                if (stack.isDamageable()) {
                    int left = stack.getMaxDamage() - stack.getDamage();
                    int pct = (int) ((left / (float) stack.getMaxDamage()) * 100f);
                    context.drawText(client.textRenderer, pct + "%", xPos, 18, textColor, false);
                }
            }
            xPos += 20;
        }
    }
}
