package su.magmaworld.monstervisuals.hud.elements;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import su.magmaworld.monstervisuals.hud.HudElement;
import su.magmaworld.monstervisuals.render.Render2DUtils;

public class TotemCounterHudElement extends HudElement {
    public TotemCounterHudElement(float x, float y, boolean enabled) {
        super("totem_counter", x, y, enabled);
    }

    @Override
    public void render(DrawContext context, MinecraftClient client, float tickDelta, int accentColor, int bgColor, int textColor) {
        if (client.player == null) return;

        int count = 0;
        for (int i = 0; i < client.player.getInventory().size(); i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (stack.isOf(Items.TOTEM_OF_UNDYING)) {
                count += stack.getCount();
            }
        }

        int w = 68;
        int h = 24;
        setBounds(w, h);

        Render2DUtils.fillRoundedRect(context, 0, 0, w, h, 5, bgColor);
        context.fill(0, h - 2, w, h, accentColor);
        context.drawItem(Items.TOTEM_OF_UNDYING.getDefaultStack(), 4, 4);
        context.drawText(client.textRenderer, "x" + count, 26, 8, count > 0 ? textColor : 0xFFFF2A1F, false);
    }
}
