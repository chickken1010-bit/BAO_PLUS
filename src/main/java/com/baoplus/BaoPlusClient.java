package com.baoplus;

import com.baoplus.autototem.AutoTotemModule;
import com.baoplus.config.BaoPlusConfig;
import com.baoplus.ui.BaoPlusConfigScreen;
import com.baoplus.ui.BaoPlusHud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class BaoPlusClient implements ClientModInitializer {
    private static KeyBinding toggleKey;
    private static KeyBinding configKey;

    @Override
    public void onInitializeClient() {
        BaoPlusConfig.load();

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.baoplus.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.baoplus"));
        configKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.baoplus.config", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F8, "category.baoplus"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                BaoPlusConfig.enabled = !BaoPlusConfig.enabled;
                BaoPlusConfig.save();
                AutoTotemModule.reset();
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("BAO PLUS Auto Totem "
                            + (BaoPlusConfig.enabled ? "enabled" : "disabled")), true);
                }
            }
            while (configKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new BaoPlusConfigScreen());
            }
            AutoTotemModule.tick(client);
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> BaoPlusHud.render(
                net.minecraft.client.MinecraftClient.getInstance(), context));
    }
}
