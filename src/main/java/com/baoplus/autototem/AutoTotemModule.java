package com.baoplus.autototem;

import com.baoplus.config.BaoPlusConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

public final class AutoTotemModule {
    private static long nextEquipAt;
    private static long nextSwitchAt;
    private static long verifyAt;
    private static long retryAt;
    private static int attempts;
    private static boolean pending;
    private static float lastHealth = -1.0f;
    private static long recentDamageAt;

    private AutoTotemModule() {}

    public static void reset() {
        nextEquipAt = 0L;
        nextSwitchAt = 0L;
        verifyAt = 0L;
        retryAt = 0L;
        attempts = 0;
        pending = false;
        lastHealth = -1.0f;
        recentDamageAt = 0L;
    }

    public static void tick(MinecraftClient client) {
        if (!BaoPlusConfig.enabled || client.player == null || client.world == null
                || client.interactionManager == null) {
            return;
        }

        var player = client.player;
        if (!player.isAlive() || player.isSpectator()) return;

        if (player.currentScreenHandler != player.playerScreenHandler) return;
        if (client.currentScreen != null && !(client.currentScreen instanceof InventoryScreen)) return;
        if (!BaoPlusConfig.inventoryMove && !(client.currentScreen instanceof InventoryScreen)) return;
        if (player.currentScreenHandler.getCursorStack() != null
                && !player.currentScreenHandler.getCursorStack().isEmpty()) return;

        long now = System.currentTimeMillis();
        float health = player.getHealth();
        if (lastHealth >= 0.0f && health < lastHealth) recentDamageAt = now;
        lastHealth = health;

        if (pending) {
            if (now < verifyAt) return;
            pending = false;
            if (player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
                attempts = 0;
                return;
            }
            if (BaoPlusConfig.ghostTotemProtection && BaoPlusConfig.packetSync) {
                attempts++;
                if (attempts > BaoPlusConfig.retryCount) {
                    attempts = 0;
                    retryAt = now + BaoPlusConfig.retryDelayMs;
                    return;
                }
                retryAt = now + BaoPlusConfig.retryDelayMs;
            }
        }

        // Never replace a valid offhand Totem. This safety check stays active even if
        // the optional Offhand Check setting is disabled.
        if (player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            attempts = 0;
            return;
        }

        if (now < retryAt || now < nextEquipAt || now < nextSwitchAt) return;

        // Keep the offhand supplied at all times. Trigger HP only raises priority;
        // it must not prevent replenishing an empty offhand while health is high.
        boolean hpTrigger = health <= BaoPlusConfig.triggerHp;
        boolean damagedRecently = BaoPlusConfig.damagePrediction
                && now - recentDamageAt < 700L && health <= BaoPlusConfig.triggerHp + 2.0f;
        boolean urgent = hpTrigger || damagedRecently;
        boolean emergency = BaoPlusConfig.emergencyMode && health <= Math.max(1.0, BaoPlusConfig.triggerHp * 0.5);

        int sourceInventoryIndex = findTotem(player.getInventory());
        if (sourceInventoryIndex < 0) return;

        int ping = getPing(client);
        long equipDelay = BaoPlusConfig.equipDelayMs;
        if (BaoPlusConfig.pingMode) equipDelay = Math.max(equipDelay, Math.min(1200, ping));
        if (urgent) equipDelay = Math.min(equipDelay, 75L);
        if (emergency) equipDelay = Math.min(equipDelay, 40L);

        int sourceSlotId = inventoryIndexToHandlerSlot(sourceInventoryIndex);
        var handler = player.playerScreenHandler;
        int syncId = handler.syncId;

        ItemStack source = handler.getSlot(sourceSlotId).getStack();
        if (!source.isOf(Items.TOTEM_OF_UNDYING)) return;

        if (sourceInventoryIndex >= 27) {
            int hotbarButton = sourceInventoryIndex - 27;
            client.interactionManager.clickSlot(syncId, PlayerScreenHandler.OFFHAND_ID,
                    hotbarButton, SlotActionType.SWAP, player);
        } else {
            client.interactionManager.clickSlot(syncId, sourceSlotId, 0, SlotActionType.PICKUP, player);
            client.interactionManager.clickSlot(syncId, PlayerScreenHandler.OFFHAND_ID,
                    0, SlotActionType.PICKUP, player);
            client.interactionManager.clickSlot(syncId, sourceSlotId, 0, SlotActionType.PICKUP, player);
        }

        long cooldown = Math.max(equipDelay, BaoPlusConfig.switchDelayMs);
        nextEquipAt = now + cooldown;
        nextSwitchAt = now + BaoPlusConfig.switchDelayMs;
        verifyAt = now + Math.max(350L, ping + 200L);
        pending = true;
    }

    private static int findTotem(PlayerInventory inventory) {
        if (!BaoPlusConfig.inventoryPriority) {
            for (int i = 27; i < 36; i++) {
                if (inventory.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) return i;
            }
            for (int i = 0; i < 27; i++) {
                if (inventory.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) return i;
            }
        } else {
            for (int i = 0; i < 27; i++) {
                if (inventory.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) return i;
            }
            for (int i = 27; i < 36; i++) {
                if (inventory.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) return i;
            }
        }
        return -1;
    }

    private static int inventoryIndexToHandlerSlot(int inventoryIndex) {
        return inventoryIndex < 27 ? PlayerScreenHandler.INVENTORY_START + inventoryIndex
                : PlayerScreenHandler.HOTBAR_START + (inventoryIndex - 27);
    }

    private static int getPing(MinecraftClient client) {
        try {
            if (client.getNetworkHandler() == null || client.player == null) return 0;
            var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            return entry == null ? 0 : Math.max(0, entry.getLatency());
        } catch (Exception ignored) {
            return 0;
        }
    }
}
