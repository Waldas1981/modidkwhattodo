package io.github.waldas1981.pvpwarmup;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

public final class PvpWarmup implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AcademyLink.register();
        AcademyHud.register();
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof TitleScreen title) || client.level != null || client.getConnection() != null) {
                return;
            }

            var buttons = Screens.getWidgets(title);
            var label = Component.translatable("pvpwarmup.title");
            if (buttons.stream().anyMatch(button -> label.equals(button.getMessage()))) {
                return; // Some title screens keep their widgets when resized.
            }
            buttons.add(Button.builder(label, button -> {
                if (client.gui.screen() == title && client.level == null && client.getConnection() == null) {
                    client.gui.setScreen(new WarmupScreen(title, () -> System.nanoTime() / 1_000_000));
                }
            }).bounds(6, 6, 86, 20)
                .tooltip(Tooltip.create(Component.translatable("pvpwarmup.tooltip")))
                .build());
        });
    }
}
