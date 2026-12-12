package io.github.waldas1981.pvpwarmup;

import java.util.List;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.scores.Scoreboard;

/** Read game-owned scores on their own thread. No networking or game inputs are needed. */
record AcademyLink(IntegratedServer owner, UUID player, int lane, int hits, int clock, int lap,
                   int pause, int tip, int review, int slowest, int hold, int wind,
                   boolean circuit, int total, int record,
                   List<Integer> best) {
    private static final BlockPos SEAL = new BlockPos(0, 63, 16);
    private static volatile AcademyLink snapshot;

    static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> snapshot = read(server));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> snapshot = null);
    }

    static AcademyLink current(Minecraft client) {
        var data = snapshot;
        return data != null && client.player != null && client.level != null && client.isLocalServer()
            && client.getSingleplayerServer() == data.owner && !data.owner.isPublished()
            && client.player.getUUID().equals(data.player) ? data : null;
    }

    private static AcademyLink read(MinecraftServer server) {
        if (!(server instanceof IntegratedServer local) || local.isPublished()) {
            return null;
        }
        var players = local.getPlayerList().getPlayers();
        var board = local.getScoreboard();
        if (players.size() != 1 || board.getObjective("pwa_lane") == null) {
            return null;
        }
        var player = players.getFirst();
        var world = local.overworld();
        if (player.level() != world || !world.hasChunkAt(SEAL)
                || !world.getBlockState(SEAL).is(Blocks.LODESTONE)
                || !world.getBlockState(SEAL.east()).is(Blocks.CHISELED_TUFF_BRICKS)) {
            return null;
        }
        var scores = new Scores(board, player);
        int lane = scores.get("lane");
        if (lane < 0 || lane > 5) {
            return null;
        }
        return new AcademyLink(local, player.getUUID(), lane, scores.get("hits"), scores.get("clock"),
            scores.get("lap"), scores.get("pause"), scores.get("tip"), scores.get("review"), scores.get("slowest"),
            scores.get("hold"), scores.get("wind"),
            scores.get("session") == 1, scores.get("total"), scores.get("record"),
            List.of(scores.get("pb1"), scores.get("pb2"), scores.get("pb3"), scores.get("pb4"), scores.get("pb5")));
    }

    private record Scores(Scoreboard board, ServerPlayer player) {
        int get(String name) {
            var objective = board.getObjective("pwa_" + name);
            var value = objective == null ? null : board.getPlayerScoreInfo(player, objective);
            return value == null ? (name.equals("lane") ? -1 : 0) : value.value();
        }
    }
}
