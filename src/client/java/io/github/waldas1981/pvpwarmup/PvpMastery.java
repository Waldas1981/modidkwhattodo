package io.github.waldas1981.pvpwarmup;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

public final class PvpMastery implements ClientModInitializer {
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("pvp-mastery-coach.txt");
    static KeyMapping menu;
    private static boolean enabled = true;
    private static DuelState.Selection pending;
    private static int remaining;

    @Override
    public void onInitializeClient() {
        try {
            enabled = !Files.isRegularFile(CONFIG) || !Files.readString(CONFIG).trim().equals("off");
        } catch (IOException ignored) {
            // A read-only launcher still gets the in-memory switch.
        }
        menu = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.pvpwarmup.menu",
            InputConstants.Type.KEYBOARD, InputConstants.KEY_K, KeyMapping.Category.MISC), KeyMappingContext.IN_GAME);
        AcademyLink.register();
        AcademyHud.register();
        ClientTickEvents.END_CLIENT_TICK.register(PvpMastery::tick);
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            boolean title = screen instanceof TitleScreen && client.level == null && client.getConnection() == null;
            if (!title && !(screen instanceof PauseScreen && AcademyLink.current(client) != null)) return;
            var buttons = Screens.getWidgets(screen);
            var label = Component.translatable("pvpwarmup.title");
            if (buttons.stream().anyMatch(button -> label.equals(button.getMessage()))) return;
            buttons.add(Button.builder(label, button -> {
                if (client.gui.screen() != screen) return;
                var state = AcademyLink.current(client);
                if (state != null || title && client.level == null && client.getConnection() == null) {
                    client.gui.setScreen(new MasteryScreen(screen, state));
                }
            }).bounds(6, 6, 98, 20).tooltip(Tooltip.create(Component.translatable("pvpwarmup.tooltip"))).build());
        });
    }

    static boolean enabled() { return enabled; }

    static void toggle() {
        enabled = !enabled;
        try {
            Files.writeString(CONFIG, enabled ? "on" : "off");
        } catch (IOException ignored) {
            // Keep this session's setting even if the file can't be saved.
        }
    }

    static void launch(Minecraft client, DuelState.Selection choice, MasteryScreen screen) {
        var current = AcademyLink.current(client);
        if (current != null) {
            current.select(choice);
            client.gui.setScreen(null);
        } else if (client.level == null && client.getConnection() == null) {
            pending = choice;
            remaining = 2400;
            client.createWorldOpenFlows().openWorld(AcademyInstaller.WORLD, () -> {
                pending = null;
                client.gui.setScreen(screen);
            });
        }
    }

    private static void tick(Minecraft client) {
        if (pending != null) {
            var current = AcademyLink.current(client);
            if (current != null) {
                current.select(pending);
                pending = null;
            } else if (--remaining <= 0 || client.gui.screen() instanceof TitleScreen
                    || client.getConnection() != null && !client.isLocalServer()) {
                pending = null;
            }
        }
        while (menu.consumeClick()) {
            var state = AcademyLink.current(client);
            if (state != null && client.gui.screen() == null) {
                client.gui.setScreen(new MasteryScreen(null, state));
            }
        }
    }
}
