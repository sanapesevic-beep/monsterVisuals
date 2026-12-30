package su.magmaworld.monstervisuals.hud.elements;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import su.magmaworld.monstervisuals.hud.HudElement;
import su.magmaworld.monstervisuals.render.Render2DUtils;

public class CustomHotbarHudElement extends HudElement {
    public CustomHotbarHudElement(float x, float y, boolean enabled) {
        super("custom_hotbar", x, y, enabled);
    }

    @Override
    public void render(DrawContext context, MinecraftClient client, float tickDelta, int accentColor, int bgColor, int textColor) {
        if (client.player == null) return;

        int slotW = 20;
        int h = 22;
        int w = slotW * 9 + 4;
        setBounds(w, h);

        Render2DUtils.fillRoundedRect(context, 0, 0, w, h, 6, bgColor);
        int selected = client.player.getInventory().selectedSlot;

        for (int i = 0; i < 9; i++) {
            int sx = 2 + i * slotW;
            if (i == selected) {
                Render2DUtils.fillRoundedRect(context, sx, 1, slotW, h - 2, 4, 0x559D00FF);
                context.fill(sx + 2, h - 2, sx + slotW - 2, h, accentColor);
            }
            ItemStack stack = client.player.getInventory().getStack(i);
            if (!stack.isEmpty()) {
                context.drawItem(stack, sx + 2, 3);
                context.drawStackOverlay(client.textRenderer, stack, sx + 2, 3);
            }
        }
    }
}
