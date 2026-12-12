package io.github.waldas1981.pvpwarmup;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;

/** Test-only observer. Start with just the shipped mod and an empty saves directory. */
public final class InstalledModTest implements ClientModInitializer {
    private int age;
    private boolean launched;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        if (++age > 1200) throw new AssertionError("Timed out opening installed duel: " + client.gui.screen()
            + " / " + AcademyLink.current(client));
        if (!launched && age > 20 && client.gui.screen() instanceof TitleScreen) {
            launched = true;
            press(client, "title");
            press(client, "install");
            press(client, "kit.2");
            press(client, "map.1");
            press(client, "duel");
            return;
        }
        var state = AcademyLink.current(client);
        if (state == null || state.lane() != 6 || state.duel().hp() <= 0) return;
        if (state.duel().kit() != 2 || state.duel().arena() != 2 || !PvpMastery.enabled()) {
            throw new AssertionError("Title selection or coach missing: " + state);
        }
        try {
            Files.writeString(Path.of("verified.ok"), "Bundled world installed and Spear duel launched from title");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        client.stop();
    }

    private static void press(Minecraft client, String id) {
        var label = Component.translatable("pvpwarmup." + id);
        for (var widget : Screens.getWidgets(client.gui.screen())) {
            if (widget instanceof Button button && button.active && button.getMessage().equals(label)) {
                button.onPress(new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0));
                return;
            }
        }
        throw new AssertionError("Missing or inactive button: " + id);
    }
}
