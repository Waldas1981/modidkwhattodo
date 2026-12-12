package io.github.waldas1981.pvpwarmup;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

/** Separate test mod: exercise menu navigation, build the Academy and load the exact exported save. */
public final class MasteryClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.waitForScreen(TitleScreen.class);
        context.getInput().resizeWindow(854, 480);
        context.waitTick();
        context.clickScreenButton("pvpwarmup.title");
        context.waitForScreen(MasteryScreen.class);
        context.clickScreenButton("pvpwarmup.on");
        if (PvpMastery.enabled()) throw new AssertionError("Coach toggle failed");
        context.clickScreenButton("pvpwarmup.off");
        if (!PvpMastery.enabled()) throw new AssertionError("Coach did not activate");
        context.clickScreenButton("pvpwarmup.playbook");
        context.waitForScreen(PlaybookScreen.class);
        context.clickScreenButton("pvpwarmup.rehearse");
        context.getInput().pressKey(opts -> opts.keyHotbarSlots[0]);
        context.getInput().pressKey(opts -> opts.keyRight);
        context.getInput().pressKey(opts -> opts.keyUse);
        context.getInput().pressKey(opts -> opts.keyAttack);
        if (!context.computeOnClient(client -> ((PlaybookScreen) client.gui.screen()).complete())) {
            throw new AssertionError("Mapped keys and clicks did not complete the Diamond guide");
        }
        context.takeScreenshot("kit-guide");
        context.clickScreenButton("pvpwarmup.close");
        context.clickScreenButton("pvpwarmup.skills");
        context.waitForScreen(SkillScreen.class);
        context.takeScreenshot("drills");
        context.clickScreenButton("pvpwarmup.back");
        context.waitForScreen(TitleScreen.class);

        // Advance a local clock rather than making CI wait through three 20-second rounds.
        var time = new AtomicLong();
        context.runOnClient(client -> {
            var label = Component.translatable("pvpwarmup.title");
            long count = Screens.getWidgets(client.gui.screen()).stream().filter(b -> b.getMessage().equals(label)).count();
            if (count != 1) {
                throw new AssertionError("Expected one title button, found " + count);
            }
            client.gui.setScreen(new SkillScreen((TitleScreen) client.gui.screen(), time::get));
        });
        for (String mode : List.of("flick", "strafe", "tempo")) {
            context.clickScreenButton("pvpwarmup." + mode);
            context.waitTick();
            time.addAndGet(3_312);
            context.waitTick();
            context.takeScreenshot(mode);
            context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
            time.addAndGet(PracticeRound.DURATION);
            context.waitTick();
            context.clickScreenButton("pvpwarmup.retry");
            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        }
        context.clickScreenButton("pvpwarmup.back");
        context.waitForScreen(TitleScreen.class);

        var save = AcademyWorld.create(context);
        try (var world = save.open()) {
            new AcademyClientTest(context, world).run();
        }
        if (context.computeOnClient(AcademyLink::current) != null) {
            throw new AssertionError("Coach still active after leaving the Academy");
        }
        try {
            Files.writeString(Path.of("academy.ok"), "Verified the Academy and coach");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
