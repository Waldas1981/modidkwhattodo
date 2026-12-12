package io.github.waldas1981.pvpwarmup;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import net.minecraft.client.Minecraft;
import net.minecraft.client.main.Main;
import net.minecraft.world.item.Items;

/** Second JVM: open the actual ZIP's contents using the stock game entry point, not Fabric Loader. */
public final class VanillaWorldTest {
    public static void main(String[] args) throws Exception {
        Files.writeString(Path.of("options.txt"), """
            version:5023
            preferredGraphicsBackend:"vulkan"
            onboardAccessibility:false
            pauseOnLostFocus:false
            renderDistance:4
            """);
        var monitor = Executors.newSingleThreadScheduledExecutor(Thread.ofPlatform().daemon().factory());
        monitor.scheduleWithFixedDelay(() -> {
            // Don't initialise Minecraft classes on the watcher thread during bootstrap.
            if (!Files.isRegularFile(Path.of("saves/PvP Warmup Academy/session.lock"))) return;
            var client = Minecraft.getInstance();
            if (client != null) client.execute(() -> checkLobby(client));
        }, 1, 1, TimeUnit.SECONDS);
        Main.main(args);
    }

    private static void checkLobby(Minecraft client) {
        var server = client.getSingleplayerServer();
        if (server == null || client.player == null || client.gui.screen() != null) return;
        server.execute(() -> {
            var players = server.getPlayerList().getPlayers();
            var board = server.getScoreboard();
            var lane = board.getObjective("pwa_lane");
            if (players.size() != 1 || lane == null) return;
            var player = players.getFirst();
            var score = board.getPlayerScoreInfo(player, lane);
            if (score == null) return;
            if (score.value() == 0) {
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "tp @a -8.5 65 5.5");
            } else if (score.value() == 2 && player.getInventory().getItem(0).is(Items.IRON_SPEAR)) {
                try {
                    Files.writeString(Path.of("vanilla.ok"), "Lobby and spear pad verified in vanilla Minecraft");
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
                client.execute(client::stop);
            }
        });
    }
}
