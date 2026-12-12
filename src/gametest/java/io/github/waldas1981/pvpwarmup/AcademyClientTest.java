package io.github.waldas1981.pvpwarmup;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;

/** All artificial input and command fixtures are confined to a disposable copy in the test mod. */
record AcademyClientTest(ClientGameTestContext context, TestSingleplayerContext world) {
    void run() {
        context.waitTicks(10);
        check(state().lane() == 0, "Expected an Academy lobby");
        check(state().best().stream().allMatch(t -> t == 0), "Export already has records");
        context.runOnClient(client -> {
            var options = client.options;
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
        jab();
        charge();
        mace();
        circuit();
        duels();
    }

    private void duels() {
        context.getInput().pressKey(PvpMastery.menu);
        context.waitForScreen(MasteryScreen.class);
        context.clickScreenButton("pvpwarmup.kit.4");
        context.clickScreenButton("pvpwarmup.map.1");
        context.clickScreenButton("pvpwarmup.tier.1");
        // Cycle Auto -> Beginner difficulty; walk the style button Auto -> ... -> Adaptive
        // (a non-kit default) so the scores that reach the bot are the menu's, not fallbacks.
        context.clickScreenButton("pvpwarmup.diff.auto");
        context.clickScreenButton("pvpwarmup.pers.auto");
        context.clickScreenButton("pvpwarmup.pers.0");
        context.clickScreenButton("pvpwarmup.pers.1");
        context.clickScreenButton("pvpwarmup.pers.2");
        context.clickScreenButton("pvpwarmup.pers.3");
        context.clickScreenButton("pvpwarmup.pers.4");
        context.clickScreenButton("pvpwarmup.pers.5");
        context.clickScreenButton("pvpwarmup.pers.6");
        context.clickScreenButton("pvpwarmup.pers.7");
        context.clickScreenButton("pvpwarmup.pers.8");
        context.clickScreenButton("pvpwarmup.pers.9");
        context.takeScreenshot("loadouts");
        context.clickScreenButton("pvpwarmup.duel");
        context.waitForScreen(null);
        context.waitTicks(6);
        var duel = state().duel();
        check(state().lane() == 6 && duel.kit() == 4 && duel.arena() == 2 && duel.tier() == 2,
            "Chosen kit, arena and difficulty must reach the world");
        check(duel.diff() == 0 && duel.pers() == 10,
            "Chosen bot difficulty and personality must reach the world: diff=" + duel.diff()
                + " pers=" + duel.pers());
        skipPause();
        requireRook();
        check(world.getServer().computeOnServer(server -> server.getPlayerList().getPlayers().stream()
                .anyMatch(p -> p.entityTags().contains("pwa_rival")
                    && p.getDisplayName().getString().equals("Rook"))),
            "Rook must be a real AI player, not a mob");
        var spawn = world.getServer().computeOnServer(server -> {
            for (var player : server.getPlayerList().getPlayers()) {
                if (player.entityTags().contains("pwa_rival")) return new double[]{player.getX(), player.getZ()};
            }
            return null;
        });
        check(spawn != null, "Missing Rook position");
        context.takeScreenshot("grove");
        context.getInput().pressKey(o -> o.keyHotbarSlots[1]);
        context.getInput().lookAt(new BlockPos(0, -35, 17));
        context.waitTicks(4);
        context.getInput().pressKey(o -> o.keyUse);
        context.waitTicks(4);
        check(state().duel().crystals() == 1, "Crystal placement did not reach the coach");
        command("kill @e[type=minecraft:end_crystal]");
        command("setblock 2 -34 18 minecraft:obsidian");
        context.waitTicks(3);
        check(state().duel().crystals() == 2, "Coach should move on when the crystal is gone");
        context.waitTicks(20);
        check(world.getServer().computeOnServer(server -> {
            for (var player : server.getPlayerList().getPlayers()) {
                if (player.entityTags().contains("pwa_rival")) {
                    return Math.hypot(player.getX() - spawn[0], player.getZ() - spawn[1]) > 1.0;
                }
            }
            return false;
        }), "Rook must close distance on the player");
        command("kill @e[tag=pwa_rival]");
        context.waitTicks(4);
        if (state().duel().wins() != 1 || state().duel().badges().get(3) != 2) {
            throw new AssertionError("Win and crystal badge did not persist: " + rivalDiagnostic() + " state=" + state());
        }
        leave();
        command("execute as @a[tag=!pwa_bot] run trigger pwa_map set 3");
        command("execute as @a[tag=!pwa_bot] run trigger pwa_tier set 1");
        command("tp @a[tag=!pwa_bot] -17.5 65 10.5");
        context.waitTicks(5);
        check(state().lane() == 6 && state().duel().kit() == 1 && state().duel().arena() == 3, "Vanilla duel pad");
        check(world.getServer().computeOnServer(server -> server.overworld()
            .getBlockState(new BlockPos(2, -34, 18)).isAir()), "Arena did not reset");
        checkKit(1);
        skipPause();
        for (int i = 0; i < 20 && state().duel().taken() == 0; ++i) context.waitTicks(10);
        if (state().duel().taken() <= 0) {
            throw new AssertionError("Rook did not reach and hurt the player: " + rivalDiagnostic() + " state=" + state());
        }
        context.takeScreenshot("rook");
        command("kill @a[tag=!pwa_bot]");
        context.waitTicks(8);
        check(state().duel().losses() == 1 && state().duel().streak() == 0, "Loss was not recorded");
        leave();
        for (int kit = 2; kit <= 8; kit++) {
            command("execute as @a[tag=!pwa_bot] run trigger pwa_duel set " + kit);
            context.waitTicks(4);
            check(state().lane() == 6 && state().duel().kit() == kit, "Vanilla kit " + kit);
            checkKit(kit);
            if (kit == 8) {
                check(state().pause() == -1, "Freestyle must wait for the player");
                command("tp @a 0.5 -34 18.5");
                context.waitTicks(3);
                check(state().pause() > 0, "Leaving gold should start the demo");
            }
            skipPause();
            check(state().duel().hp() > 0, "Missing rival for kit " + kit);
            if (kit == 6) {
                context.getInput().pressKey(o -> o.keyHotbarSlots[0]);
                context.waitTicks(3);
                context.getInput().holdKeyFor(o -> o.keyUse, 23);
                context.waitTicks(4);
                check(state().duel().shots() == 1, "Bow release was not counted");
            }
            if (kit == 7) {
                command("scoreboard players set @a[tag=!pwa_bot] pwa_clock 1799");
                context.waitTicks(3);
                check(state().duel().outcome() == 3 && state().duel().wins() == 1, "Expected a draw");
                command("execute as @a[tag=!pwa_bot] run trigger pwa_again");
                context.waitTicks(3);
                check(state().duel().kit() == kit && state().pause() > 0 && state().duel().outcome() == 0,
                    "Rematch should reset the clock and keep the kit");
            }
            leave();
        }
    }

    private void checkKit(int id) {
        var expected = switch (DuelKit.at(id)) {
            case DIAMOND, FREESTYLE -> Items.DIAMOND_SWORD;
            case SPEAR -> Items.IRON_SPEAR;
            case MACE -> Items.WIND_CHARGE;
            case CRYSTAL -> Items.OBSIDIAN;
            case AXE -> Items.DIAMOND_AXE;
            case BOW -> Items.BOW;
            case NETHERITE -> Items.NETHERITE_SWORD;
        };
        check(context.computeOnClient(client -> client.player.getInventory().getItem(0).is(expected)),
            "Missing first item in kit " + id);
    }

    private void jab() {
        enter(2);
        context.takeScreenshot("spear-demo");
        context.waitTicks(85);
        context.takeScreenshot("spear");
        context.getInput().pressKey(o -> o.keyAttack);
        context.waitTicks(3);
        check(state().hits() == 1, "A live spear jab did not count");
        command("execute as @a[tag=!pwa_bot] run trigger pwa_again");
        context.waitTicks(3);
        check(state().lane() == 2 && state().pause() > 0 && state().hits() == 0, "Restart failed");
        leave();
    }

    private void charge() {
        enter(3);
        skipPause();
        damage("spear", 3);
        check(state().hits() == 0 && state().tip() == 3, "A jab must not score as a charge");
        var input = context.getInput();
        input.holdKey(o -> o.keyUse);
        try {
            context.waitTicks(18);
            check(state().hold() >= 12, "Spear wind-up not tracked");
            input.holdKey(o -> o.keyUp);
            input.holdKey(o -> o.keySprint);
            context.waitTicks(34);
        } finally {
            input.releaseKey(o -> o.keySprint);
            input.releaseKey(o -> o.keyUp);
            input.releaseKey(o -> o.keyUse);
        }
        check(state().hits() == 1, "Live sprint charge did not count");
        leave();
    }

    private void mace() {
        enter(4);
        skipPause();
        damage("player_attack", 6);
        check(state().hits() == 0 && state().tip() == 4, "A normal hit must not count as a smash");
        context.waitTicks(12);
        damage("mace_smash", 10);
        check(state().hits() == 1, "Missing drop credit");
        leave();
        enter(5);
        skipPause();
        context.getInput().pressKey(o -> o.keyHotbarSlots[1]);
        context.waitTicks(3);
        damage("mace_smash", 5);
        check(state().hits() == 0, "A smash without a launch must not count");
        context.getInput().pressKey(o -> o.keyHotbarSlots[0]);
        context.waitTicks(3);
        context.getInput().pressKey(o -> o.keyUse);
        context.waitTicks(4);
        check(state().wind() >= 1, "Wind charge use not recorded");
        context.getInput().pressKey(o -> o.keyHotbarSlots[1]);
        context.waitTicks(4);
        damage("mace_smash", 10);
        check(state().hits() == 1, "Wind-then-smash did not count");
        context.getInput().pressKey(o -> o.keyHotbarSlots[0]);
        leave();
    }

    private void circuit() {
        enter(6);
        skipPause();
        damage("player_attack", 2);
        check(state().hits() == 0 && state().tip() == 1, "Weak sword hit passed");
        context.waitTicks(12);
        damage("player_attack", 6);
        check(state().hits() == 1, "Clean sword hit rejected");
        check(state().review() == 1 && state().slowest() > 0, "Missing feedback after recovery");
        // Step past the remaining reps to isolate the state machine from input timing.
        for (int lane = 1; lane <= 5; lane++) {
            check(state().circuit() && state().lane() == lane, "Expected circuit lane " + lane);
            if (state().pause() > 0) skipPause();
            int previous = state().total();
            command("scoreboard players set @a[tag=!pwa_bot] pwa_hits 2");
            command("execute as @a[tag=!pwa_bot] at @s run function pvpwarmup:round/point");
            context.waitTicks(2);
            check(state().hits() == 3 && state().best().get(lane - 1) > 0, "Missing new personal best");
            check(state().total() > previous, "Circuit total did not increase");
            if (lane == 5) {
                check(state().record() == state().total(), "First circuit record did not match total");
                context.takeScreenshot("results");
            }
            skipPause();
        }
        check(state().lane() == 0 && state().record() > 0, "Record lost on return to hub");
    }

    private void enter(int pad) {
        command("tp @a[tag=!pwa_bot] " + (6 * pad - 20.5) + " 65 5.5");
        context.waitTicks(5);
        check(state().lane() == (pad == 6 ? 1 : pad) && state().pause() > 0, "Bad pad " + pad);
    }

    private void leave() {
        command("execute as @a[tag=!pwa_bot] run trigger pwa_exit");
        context.waitTicks(3);
        check(state().lane() == 0, "Return failed");
    }

    private void skipPause() {
        command("scoreboard players set @a[tag=!pwa_bot] pwa_pause 1");
        context.waitTicks(4);
    }

    private void damage(String type, int amount) {
        command("damage @e[tag=pwa_dummy,limit=1] " + amount + " minecraft:" + type + " by @p[tag=!pwa_bot]");
        context.waitTicks(2);
    }

    private void command(String command) {
        world.getServer().runCommand(command);
    }

    private AcademyLink state() {
        var state = context.computeOnClient(AcademyLink::current);
        if (state == null) throw new AssertionError("No Academy link after loading the exported world");
        return state;
    }

    private String rivalDiagnostic() {
        return world.getServer().computeOnServer(server -> {
            var scoreboard = server.getScoreboard();
            var builder = new StringBuilder();
            ServerPlayer human = null;
            int botCount = 0;
            float botHealth = -1;
            boolean botDead = false;
            for (var player : server.getPlayerList().getPlayers()) {
                if (player.entityTags().contains("pwa_bot")) {
                    botCount++;
                    botHealth = player.getHealth();
                    botDead = player.isDeadOrDying();
                } else {
                    human = player;
                }
            }
            builder.append("bots=").append(botCount).append(" botHealth=").append(botHealth)
                .append(" botDead=").append(botDead)
                .append(" difficulty=").append(server.overworld().getDifficulty())
                .append(" pvp=").append(server.overworld().isPvpAllowed());
            for (var player : server.getPlayerList().getPlayers()) {
                if (player.entityTags().contains("pwa_bot")) {
                    builder.append(String.format(java.util.Locale.ROOT, " botPos=%.1f,%.1f,%.1f",
                        player.getX(), player.getY(), player.getZ()));
                } else {
                    builder.append(String.format(java.util.Locale.ROOT, " humanPos=%.1f,%.1f,%.1f",
                        player.getX(), player.getY(), player.getZ()));
                }
            }
            for (String name : new String[]{"pwa_dbg1", "pwa_dbg2", "pwa_dbg3", "pwa_dbg4"}) {
                builder.append(" #bot.").append(name).append('=')
                    .append(scoreHolder(scoreboard, net.minecraft.world.scores.ScoreHolder.forNameOnly("#bot"), name));
            }
            for (String name : new String[]{"pwa_spawn", "pwa_result", "pwa_wins", "pwa_pause", "pwa_dbg1"}) {
                builder.append(' ').append(name).append('=').append(score(scoreboard, human, name));
            }
            return builder.toString();
        });
    }

    private void requireRook() {
        if (state().duel().hp() > 0) return;
        var diagnostic = world.getServer().computeOnServer(server -> {
            var scoreboard = server.getScoreboard();
            var builder = new StringBuilder();
            ServerPlayer human = null;
            int bots = 0;
            int rivals = 0;
            for (var player : server.getPlayerList().getPlayers()) {
                if (player.entityTags().contains("pwa_bot")) bots++;
                if (player.entityTags().contains("pwa_rival")) rivals++;
                if (!player.entityTags().contains("pwa_bot")) human = player;
            }
            builder.append("players=").append(server.getPlayerList().getPlayers().size())
                .append(" bots=").append(bots).append(" rivals=").append(rivals);
            for (String name : new String[]{"pwa_lane", "pwa_spawn", "pwa_pause", "pwa_npc", "pwa_kit",
                    "pwa_duel", "pwa_again", "pwa_result", "pwa_deaths", "pwa_exit",
                    "pwa_dbg1", "pwa_dbg2", "pwa_dbg3"}) {
                builder.append(' ').append(name).append('=').append(score(scoreboard, human, name));
            }
            if (human != null) {
                builder.append(" pos=").append(String.format(java.util.Locale.ROOT, "%.1f,%.1f,%.1f",
                    human.getX(), human.getY(), human.getZ()));
            }
            builder.append(" heartbeat=").append(score(scoreboard, null, "pwa_diff"));
            builder.append(" mod=").append(score(scoreboard, null, "pwa_lane"));
            return builder.toString();
        });
        throw new AssertionError("Rook must have health: " + diagnostic + " state=" + state());
    }

    private static String scoreHolder(net.minecraft.world.scores.Scoreboard scoreboard,
            net.minecraft.world.scores.ScoreHolder holder, String objective) {
        var target = scoreboard.getObjective(objective);
        if (target == null) return "no-objective";
        var info = scoreboard.getPlayerScoreInfo(holder, target);
        return info == null ? "absent" : String.valueOf(info.value());
    }

    private static String score(net.minecraft.world.scores.Scoreboard scoreboard, ServerPlayer owner, String objective) {
        var target = scoreboard.getObjective(objective);
        if (target == null) return "no-objective";
        var holder = owner == null ? net.minecraft.world.scores.ScoreHolder.forNameOnly("#mod")
            : net.minecraft.world.scores.ScoreHolder.forNameOnly(owner.getScoreboardName());
        var info = scoreboard.getPlayerScoreInfo(holder, target);
        return info == null ? "absent" : String.valueOf(info.value());
    }

    private void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message + ": " + state());
    }
}
