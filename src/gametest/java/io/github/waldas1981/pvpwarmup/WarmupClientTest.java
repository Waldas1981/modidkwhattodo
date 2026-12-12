package io.github.waldas1981.pvpwarmup;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Separate test mod: exercise real menu navigation and rendering without entering a world. */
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
            context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
            time.addAndGet(PracticeRound.DURATION);
            context.waitTick();
            context.clickScreenButton("pvpwarmup.retry");
            context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        }
        context.clickScreenButton("pvpwarmup.back");
        context.waitForScreen(TitleScreen.class);
    }
}
