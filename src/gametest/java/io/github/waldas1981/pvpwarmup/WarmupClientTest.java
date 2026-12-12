package io.github.waldas1981.pvpwarmup;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

/** Separate test mod: exercise menu navigation, build the Academy and load the exact exported save. */
public final class WarmupClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.waitForScreen(TitleScreen.class);
        context.getInput().resizeWindow(854, 480);
        context.waitTick();
        context.clickScreenButton("pvpwarmup.title");
        context.waitForScreen(WarmupScreen.class);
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
            client.gui.setScreen(new WarmupScreen((TitleScreen) client.gui.screen(), time::get));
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
            context.waitTicks(10);
            var academy = context.computeOnClient(AcademyLink::current);
            if (academy == null || academy.lane() != 0) {
                throw new AssertionError("Expected Academy lobby in the exported world");
            }
            context.runOnClient(client -> {
                var options = client.options;
                // Verify the coach reads Controls now, not the defaults cached at login.
                String before = AcademyHud.label(options, Lesson.Key.USE);
                options.keyUse.setKey(options.keyJump.getDefaultKey());
                String after = AcademyHud.label(options, Lesson.Key.USE);
                options.keyUse.setKey(options.keyUse.getDefaultKey());
                KeyMapping.resetMapping();
                if (before.equals(after) || !after.equals(AcademyHud.label(options, Lesson.Key.JUMP))) {
                    throw new AssertionError("Coach missed a remapped Use key: " + before + " -> " + after);
                }
            });
            world.getConnection().waitForChunksRender();
            context.takeScreenshot("academy");
            world.getServer().runCommand("tp @a -8.5 65 5.5");
            context.waitTicks(5);
            academy = context.computeOnClient(AcademyLink::current);
            if (academy == null || academy.lane() != 2 || academy.pause() <= 0) {
                throw new AssertionError("Spear pad did not start its lesson: " + academy);
            }
            context.waitTicks(85);
            context.takeScreenshot("spear");
            context.getInput().pressKey(options -> options.keyAttack);
            context.waitTicks(3);
            academy = context.computeOnClient(AcademyLink::current);
            if (academy.hits() != 1) {
                throw new AssertionError("A live spear jab did not count: " + academy);
            }
        }
    }
}
