package com.baoplus.ui;

import com.baoplus.config.BaoPlusConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class BaoPlusHud {
    private BaoPlusHud() {}

    public static void render(MinecraftClient client, DrawContext context) {
        if (client.player == null || client.options.hudHidden) return;
        var player = client.player;
        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();

        if (BaoPlusConfig.showInventoryHud) {
            int panelWidth = 170;
            int panelHeight = 98;
            int left = width - panelWidth - 8;
            int top = 8;
            context.fill(left, top, left + panelWidth, top + panelHeight, 0x99090912);
            context.drawTextWithShadow(client.textRenderer, "BAO PLUS  |  INVENTORY", left + 5, top + 4, 0xFFFFFFFF);
            for (int row = 0; row < 4; row++) {
                for (int col = 0; col < 9; col++) {
                    int index = row == 3 ? col : 9 + row * 9 + col;
                    int x = left + 4 + col * 18;
                    int y = top + 18 + row * 17;
                    context.fill(x, y, x + 17, y + 16, 0x88333340);
                    ItemStack stack = player.getInventory().getStack(index);
                    if (!stack.isEmpty()) {
                        context.drawItem(stack, x, y - 1);
                        context.drawItemInSlot(client.textRenderer, stack, x, y - 1);
                    }
                }
            }
            ItemStack offhand = player.getOffHandStack();
            context.drawTextWithShadow(client.textRenderer, "OFF", left + 4, top + 75, 0xFFB8B8C8);
            context.fill(left + 28, top + 73, left + 47, top + 91, 0x88333340);
            context.drawItem(offhand, left + 29, top + 74);
            if (!offhand.isEmpty()) context.drawItemInSlot(client.textRenderer, offhand, left + 29, top + 74);
        }

        if (BaoPlusConfig.showTotemCount) {
            int count = countTotems(player);
            String label = "Totems: " + count;
            int x = (width - client.textRenderer.getWidth(label)) / 2;
            int y = height - 62;
            int color = count > 0 ? 0xFF8CFF9A : 0xFFFF7777;
            context.drawTextWithShadow(client.textRenderer, label, x, y, color);
        }
    }

    private static int countTotems(net.minecraft.client.network.ClientPlayerEntity player) {
        int count = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(Items.TOTEM_OF_UNDYING)) count += stack.getCount();
        }
        ItemStack offhand = player.getOffHandStack();
        if (offhand.isOf(Items.TOTEM_OF_UNDYING)) count += offhand.getCount();
        return count;
    }
}
