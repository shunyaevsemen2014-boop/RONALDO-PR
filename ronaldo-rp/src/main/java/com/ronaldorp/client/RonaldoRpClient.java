package com.ronaldorp.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class RonaldoRpClient implements ClientModInitializer {
    private static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ronaldorp.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.ronaldorp"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new RonaldoRpScreen(null));
                }
            }
        });

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                int buttonWidth = (scaledWidth < 400) ? 120 : 150;
                int x = (scaledWidth - buttonWidth) / 2;
                int y = scaledHeight / 4 + 108;
                net.minecraft.client.gui.widget.ButtonWidget button =
                        net.minecraft.client.gui.widget.ButtonWidget.builder(
                                Text.literal("⚽ RONALDO RP"),
                                b -> client.setScreen(new RonaldoRpScreen(screen))
                        ).dimensions(x, y, buttonWidth, 20).build();
                screen.addDrawableChild(button);
            }
        });
    }
}
