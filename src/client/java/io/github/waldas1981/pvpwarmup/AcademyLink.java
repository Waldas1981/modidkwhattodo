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
                   List<Integer> best, DuelState duel) {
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

    // A menu click only sets the same selection scores as the vanilla lobby controls.
    // Repeat all checks on the server thread in case the user left or published to LAN.
    void select(DuelState.Selection choice) {
        owner.execute(() -> {
            var live = read(owner);
            if (live == null || !live.player.equals(player)) return;
            var human = owner.getPlayerList().getPlayers().stream()
                .filter(candidate -> !candidate.entityTags().contains("pwa_bot")).findFirst();
            if (human.isEmpty()) return;
            var scores = new Scores(owner.getScoreboard(), human.get());
            if (choice.kit() == 0) {
                scores.set("exit", 1);
            } else {
                scores.set("map", choice.arena());
                scores.set("tier", choice.tier());
                scores.set("diff", choice.diff());
                scores.set("pers", choice.pers());
                scores.set("duel", choice.kit());
            }
        });
    }

    private static AcademyLink read(MinecraftServer server) {
        if (!(server instanceof IntegratedServer local) || local.isPublished()) {
            return null;
        }
        // The AI opponent is a real second player; the link only ever tracks the human.
        var players = local.getPlayerList().getPlayers().stream()
            .filter(candidate -> !candidate.entityTags().contains("pwa_bot")).toList();
        var board = local.getScoreboard();
        if (players.size() != 1 || board.getObjective("pwa_duel") == null) {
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
        if (lane < 0 || lane > 6) {
            return null;
        }
        return new AcademyLink(local, player.getUUID(), lane, scores.get("hits"), scores.get("clock"),
            scores.get("lap"), scores.get("pause"), scores.get("tip"), scores.get("review"), scores.get("slowest"),
            scores.get("hold"), scores.get("wind"),
            scores.get("session") == 1, scores.get("total"), scores.get("record"),
            List.of(scores.get("pb1"), scores.get("pb2"), scores.get("pb3"), scores.get("pb4"), scores.get("pb5")),
            scores.duel());
    }

    private record Scores(Scoreboard board, ServerPlayer player) {
        DuelState duel() {
            return new DuelState(get("kit"), get("map"), get("tier"), get("diff"), get("pers"),
                get("result"), get("npc"),
                get("dealt"), get("taken"), get("blocked"), get("crystals"), get("shots"), get("wins"),
                get("losses"), get("streak"), get("high"), List.of(get("rank1"), get("rank2"), get("rank3"),
                    get("rank4"), get("rank5"), get("rank6"), get("rank7"), get("rank8")));
        }

        void set(String name, int value) {
            var objective = board.getObjective("pwa_" + name);
            if (objective != null) board.getOrCreatePlayerScore(player, objective).set(value);
        }

        int get(String name) {
            var objective = board.getObjective("pwa_" + name);
            var value = objective == null ? null : board.getPlayerScoreInfo(player, objective);
            // lane, diff and pers are absent until set; 0 is a real value for the rest.
            return value == null ? (name.equals("lane") || name.equals("diff") || name.equals("pers") ? -1 : 0)
                : value.value();
        }
    }
}
