package su.magmaworld.monstervisuals.hud.elements;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import su.magmaworld.monstervisuals.hud.HudElement;
import su.magmaworld.monstervisuals.render.Render2DUtils;

public class InventoryHudElement extends HudElement {
    public InventoryHudElement(float x, float y, boolean enabled) {
        super("inventory", x, y, enabled);
    }

    @Override
    public void render(DrawContext context, MinecraftClient client, float tickDelta, int accentColor, int bgColor, int textColor) {
        if (client.player == null) return;

        int cols = 9;
        int rows = 3;
        int cell = 18;
        int pad = 4;
        int w = cols * cell + pad * 2;
        int h = rows * cell + pad * 2 + 10;
        setBounds(w, h);

        Render2DUtils.fillRoundedRect(context, 0, 0, w, h, 6, bgColor);
        context.fill(0, 0, w, 2, accentColor);
        context.drawText(client.textRenderer, "INVENTORY", pad + 1, 4, textColor, false);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int slotIndex = 9 + r * cols + c;
                ItemStack stack = client.player.getInventory().getStack(slotIndex);
                int ix = pad + c * cell;
                int iy = 14 + r * cell;
                context.fill(ix, iy, ix + cell - 2, iy + cell - 2, 0x44000000);
                if (!stack.isEmpty()) {
                    context.drawItem(stack, ix - 1, iy - 1);
                    context.drawStackOverlay(client.textRenderer, stack, ix - 1, iy - 1);
                }
            }
        }
    }
}
