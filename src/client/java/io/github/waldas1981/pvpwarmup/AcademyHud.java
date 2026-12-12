package io.github.waldas1981.pvpwarmup;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;

import static io.github.waldas1981.pvpwarmup.Lesson.Key;

/** A read-only lesson card. All drawing is in screen space, away from the crosshair. */
final class AcademyHud {
    private static final int WIDTH = 236;
    private static final int INK = 0xff0b1425;
    private static final int DIM = 0xffb1c4dd;
    private static final int TEXT = 0xfff3faff;
    private static final int MINT = 0xff52f6bc;
    private static final int GOLD = 0xffffd36c;
    private static final int BAR = 0xff334760;
    private final GuiGraphicsExtractor g;
    private final Font font;
    private final Options options;
    private final AcademyLink state;

    static void register() {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
            Identifier.fromNamespaceAndPath("pvpwarmup", "academy"), (graphics, delta) -> {
                var client = Minecraft.getInstance();
                if (!PvpMastery.enabled() || client.gui.screen() != null) return;
                var state = AcademyLink.current(client);
                if (state != null) new AcademyHud(graphics, client, state).draw(client);
            });
    }

    private AcademyHud(GuiGraphicsExtractor g, Minecraft client, AcademyLink state) {
        this.g = g;
        this.font = client.font;
        this.options = client.options;
        this.state = state;
    }

    private void draw(Minecraft client) {
        g.pose().pushMatrix();
        g.pose().translate(7, 7);
        float scale = Math.min(1, Math.min((g.guiWidth() - 14) / (float) WIDTH, (g.guiHeight() / 2f - 20) / 86));
        g.pose().scale(scale);
        if (state.lane() == 0) {
            lobby();
        } else if (state.lane() == 6) {
            duel(client);
        } else {
            var lesson = Lesson.at(state.lane());
            if (state.hits() >= 3) results(lesson);
            else if (state.pause() > 0 && state.hits() > 0) point(lesson);
            else instruction(client, lesson);
        }
        g.pose().popMatrix();
    }

    private void panel(int height, int color, String title, String badge) {
        g.fill(0, 0, WIDTH, height, 0xe60b1425);
        g.fill(0, 0, WIDTH, 2, color);
        g.fill(0, 2, WIDTH, 21, 0xee172941);
        g.text(font, title, 8, 7, color);
        g.text(font, badge, WIDTH - 8 - font.width(badge), 7, TEXT);
    }

    private void lobby() {
        int gold = 0;
        for (var lesson : Lesson.values()) {
            int ticks = state.best().get(lesson.ordinal());
            if (ticks > 0 && ticks <= lesson.par) gold++;
        }
        panel(83, MINT, "MASTERY  /  ACADEMY", gold + " / 5 GOLD");
        int lane = Lesson.recommend(state.best());
        if (lane == 6) {
            line("Next: 6  Circuit  /  yellow pad", 26, GOLD);
            line("Beat all five sets in one run", 39, TEXT);
        } else {
            var lesson = Lesson.at(lane);
            int best = state.best().get(lesson.ordinal());
            line("Next: " + lane + "  " + lesson.name + "  /  walk to its pad", 26, lesson.color);
            line((best == 0 ? "First set" : "Best " + seconds(best)) + "   /   Gold " + seconds(lesson.par), 39, TEXT);
        }
        line("Circuit: " + seconds(state.record()) + "   /   " + state.duel().wins() + " duel wins", 52, DIM);
        line(menuKey() + "   /   Choose a kit and fight Rook", 66, GOLD);
    }

    private void results(Lesson lesson) {
        boolean end = state.circuit() && state.lane() == 5;
        panel(86, GOLD, end ? "CIRCUIT  /  15 CLEAN" : "SET  /  " + lesson.name, lesson.medal(state.clock()));
        int best = state.best().get(lesson.ordinal());
        line((end ? "Wind " : "Time ") + seconds(state.clock()) + "   /   Best " + seconds(best), 26, TEXT);
        if (end) {
            line("Total " + seconds(state.total()) + "   /   PB " + seconds(state.record()), 41, GOLD);
        } else {
            int diff = state.clock() - lesson.par;
            line(diff > 0 ? "Cut " + seconds(diff) + " for gold" : "Gold pace! Repeat it in the circuit.", 41, MINT);
        }
        int next = state.circuit() && !end ? state.lane() + 1 : Lesson.recommend(state.best());
        String focus = Lesson.correction(state.review());
        line(focus.isEmpty() ? "Slowest rep: " + seconds(state.slowest()) : focus, 55, DIM);
        line("Next: " + next + "  " + (next == 6 ? "Circuit" : Lesson.at(next).name), 69, TEXT);
    }

    private void point(Lesson lesson) {
        panel(48, MINT, "CLEAN  /  " + lesson.name, state.hits() + " / 3");
        line("Rep " + seconds(state.lap()) + "   /   Set " + seconds(state.clock()), 29, TEXT);
    }

    private static String menuKey() {
        return PvpMastery.menu.isUnbound() ? "Pause menu" : PvpMastery.menu.getTranslatedKeyMessage().getString();
    }

    private void duel(Minecraft client) {
        var stats = state.duel();
        var kit = DuelKit.at(stats.kit());
        if (stats.outcome() != 0) {
            String result = switch (stats.outcome()) {
                case 1 -> "VICTORY";
                case 2 -> "ROOK WINS";
                default -> "DRAW";
            };
            panel(86, stats.outcome() == 1 ? MINT : GOLD, result + "   /   " + kit.name, stats.rank(stats.kit()));
            line("Damage " + stats.dealt() / 10f + " out  /  " + stats.taken() / 10f + " in", 26, TEXT);
            line(stats.wins() + " W   " + stats.losses() + " L    /    Streak " + stats.streak(), 40, DIM);
            line(stats.review(state.wind()), 54, GOLD);
            line(menuKey() + "  /  Rematch or switch kits", 69, MINT);
            return;
        }
        if (state.pause() == -1) {
            panel(72, kit.color, "FREESTYLE", "LOADOUT");
            line("Open " + label(options, Key.INVENTORY) + " to arrange your items.", 28, TEXT);
            line("Walk off the gold tiles when ready.", 43, DIM);
            line("This loadout lasts for this match.", 56, DIM);
            return;
        }
        var motion = motion(client);
        boolean demo = state.pause() > 0;
        String badge = demo ? "DEMO  " + (1 + (80 - state.pause()) / 20) + " / 4" : (1800 - state.clock() + 19) / 20 + " s";
        panel(86, kit.color, kit.name + "  /  " + DuelState.TIERS.get(stats.tier() - 1), badge);
        var cue = demo ? kit.demo(state.pause()) : liveCue(client, kit, motion);
        line(cue.message(), 26, TEXT);
        keys(cue, kit.color, demo);
        if (demo) {
            KitDiagram.draw(g, 174, 38, kit, 80 - state.pause());
            meter((80 - state.pause()) / 80f, kit.color);
            line(DuelState.ARENAS.get(stats.arena() - 1) + "   /   Rook appears on the chime", 71, DIM);
        } else {
            float charge = motion.using() && kit == DuelKit.BOW ? state.hold() / 20f
                : motion.using() && kit == DuelKit.SPEAR ? state.hold() / 12f : motion.strength();
            meter(charge, charge >= 1 ? MINT : kit.color);
            line("Rook " + stats.hp() + " HP   /   " + menuKey() + " for kits or lobby", 71, DIM);
        }
    }

    private Lesson.Cue liveCue(Minecraft client, DuelKit kit, Lesson.Motion motion) {
        var inventory = client.player.getInventory();
        var supplies = new DuelKit.Supplies(inventory.getItem(3).is(Items.GOLDEN_APPLE),
            inventory.getItem(2).is(Items.SPLASH_POTION), inventory.getItem(4).is(Items.SPLASH_POTION));
        if (kit == DuelKit.FREESTYLE) {
            // The player can completely rearrange this hotbar, so never assume a particular slot.
            var item = client.player.getMainHandItem();
            if (item.isEmpty()) return new Lesson.Cue("Pick an item from your custom hotbar", Key.INVENTORY);
            if (item.is(Items.WIND_CHARGE)) return DuelKit.MACE.demo(60);
            if (item.is(Items.MACE) && !motion.grounded()) return motion.fall() > 1.5 ? DuelKit.MACE.demo(1)
                : new Lesson.Cue("Track the descent. Wait for the fall");
            if (item.is(Items.END_CRYSTAL)) return state.duel().crystals() == 1 ? DuelKit.CRYSTAL.demo(1) : DuelKit.CRYSTAL.demo(40);
            if (item.is(Items.OBSIDIAN)) return new Lesson.Cue("Place obsidian on the floor", Key.USE);
            if (item.is(Items.SPLASH_POTION)) return DuelKit.NETHERITE.demo(1);
            if (item.is(Items.GOLDEN_APPLE)) return new Lesson.Cue("Hold Use for the golden apple", Key.USE);
            if (item.is(Items.BOW)) return DuelKit.BOW.demo(motion.hold() >= 20 ? 40 : 60);
            if (item.is(Items.IRON_SPEAR) || item.is(Items.DIAMOND_SPEAR)) {
                if (!motion.using()) return new Lesson.Cue("Jab at range; Use for a charge", Key.ATTACK);
                return DuelKit.SPEAR.demo(motion.hold() >= 12 ? 40 : 60);
            }
        }
        return kit.next(motion, client.player.getHealth() / 2, state.duel().crystals(), state.duel().shots(), supplies);
    }

    private Lesson.Motion motion(Minecraft client) {
        var player = client.player;
        return new Lesson.Motion(player.getInventory().getSelectedSlot(), player.isUsingItem(),
            player.isSprinting(), player.onGround(), player.fallDistance, player.getZ(), player.getXRot(),
            player.getAttackStrengthScale(0), state.hold(), state.wind());
    }

    private void instruction(Minecraft client, Lesson lesson) {
        var motion = motion(client);
        boolean demo = state.pause() > 0;
        int elapsed = Lesson.DEMO_TICKS - state.pause();
        String phase = demo ? "WATCH   " + (elapsed / 20 + 1) + " / 4" : seconds(state.clock()) + "   " + state.hits() + " / 3";
        panel(86, lesson.color, (state.circuit() ? "RUN  " : "") + state.lane() + "  /  " + lesson.name, phase);
        var cue = demo ? lesson.demo(state.pause()) : lesson.next(motion);
        line(cue.message(), 26, TEXT);
        keys(cue, lesson.color, demo);
        if (demo) {
            demo(lesson, elapsed);
            meter(elapsed / (float) Lesson.DEMO_TICKS, lesson.color);
            line("Demo only   /   your turn on the chime", 71, DIM);
        } else {
            float value = switch (lesson) {
                case TEMPO, JAB -> motion.strength();
                case CHARGE -> state.hold() / 12f;
                case DROP, WIND -> (float) motion.fall() / 1.5f;
            };
            meter(value, value >= 1 ? MINT : lesson.color);
            String hint = Lesson.correction(state.tip());
            line(hint.isEmpty() ? "Gold " + seconds(lesson.par) + "  /  Hold " + label(options, Key.SNEAK) + " for lobby" : hint,
                71, hint.isEmpty() ? DIM : GOLD);
        }
    }

    // A small animated side view. Neither dot comes from a real entity or the player's aim.
    private void demo(Lesson lesson, int elapsed) {
        int y = 58;
        int x = 176;
        int dummy = 222;
        int runner = x + 4;
        float t = elapsed / (float) Lesson.DEMO_TICKS;
        int lift = 0;
        switch (lesson) {
            case TEMPO -> {
                dummy -= (int) (14 * (1 + Math.sin(t * 8)));
                runner = dummy - 11;
            }
            case JAB -> {
                runner += Math.min(17, elapsed / 2);
                g.fill(190, y, 204, y + 2, lesson.color);
            }
            case CHARGE -> runner += (int) (Math.max(0, t - 0.45) * 68);
            case DROP -> {
                g.fill(x, y - 13, x + 19, y - 11, lesson.color);
                runner += (int) (t * 37);
                lift = (int) (13 * Math.min(1, (1 - t) * 2));
            }
            case WIND -> {
                double arc = Math.max(0, (t - 0.27) / 0.73);
                lift = (int) (15 * 4 * arc * (1 - arc));
                runner += (int) (arc * 36);
            }
        }
        g.fill(x, y, 228, y + 1, DIM);
        g.fill(dummy - 2, y - 8, dummy + 2, y, t > 0.9 ? MINT : GOLD);
        g.fill(runner - 2, y - 5 - lift, runner + 2, y - lift, lesson.color);
        if (t > 0.86) g.fill(runner + 2, y - 4 - lift, dummy, y - 3 - lift, TEXT);
    }

    private void meter(float fraction, int color) {
        g.fill(8, 63, WIDTH - 8, 66, BAR);
        int end = 8 + Math.round((WIDTH - 16) * Math.clamp(fraction, 0f, 1f));
        if (end > 8) g.fill(8, 63, end, 66, color);
    }

    private void keys(Lesson.Cue cue, int accent, boolean demo) {
        var keys = cue.keys();
        if (keys.isEmpty()) {
            g.text(font, "TRACK  /  WAIT", 9, 44, DIM);
            return;
        }
        int width = (keys.size() - 1) * 12;
        for (var key : keys) width += font.width(label(options, key)) + 12;
        g.pose().pushMatrix();
        g.pose().translate(8, 40);
        g.pose().scale(Math.min(1, (demo ? 160f : WIDTH - 16f) / width));
        int x = 0;
        for (var key : keys) {
            if (x > 0) {
                g.text(font, cue.alternatives() ? "/" : "+", x + 3, 4, DIM);
                x += 12;
            }
            var mapping = mapping(options, key);
            String name = label(options, key);
            int right = x + font.width(name) + 12;
            boolean pressed = demo || mapping.isDown();
            int color = mapping.isUnbound() ? 0xffff808b : accent;
            g.fill(x, 0, right, 17, pressed ? color : BAR);
            g.fill(x, 15, right, 17, color);
            g.text(font, name, x + 6, 4, pressed ? INK : TEXT, false);
            x = right;
        }
        g.pose().popMatrix();
    }

    private void line(String text, int top, int color) {
        g.pose().pushMatrix();
        g.pose().translate(8, top);
        g.pose().scale(Math.min(1, (WIDTH - 16f) / Math.max(1, font.width(text))));
        g.text(font, text, 0, 0, color);
        g.pose().popMatrix();
    }

    private static String seconds(int ticks) {
        if (ticks <= 0) return "--";
        int hundredths = ticks % 20 * 5;
        return ticks / 20 + (hundredths < 10 ? ".0" : ".") + hundredths + "s";
    }

    static String label(Options options, Key key) {
        var mapping = mapping(options, key);
        return mapping.isUnbound() ? "Bind " + key.action : mapping.getTranslatedKeyMessage().getString();
    }

    static KeyMapping mapping(Options options, Key key) {
        return switch (key) {
            case FIRST -> options.keyHotbarSlots[0];
            case SECOND -> options.keyHotbarSlots[1];
            case THIRD -> options.keyHotbarSlots[2];
            case FOURTH -> options.keyHotbarSlots[3];
            case FIFTH -> options.keyHotbarSlots[4];
            case INVENTORY -> options.keyInventory;
            case ATTACK -> options.keyAttack;
            case USE -> options.keyUse;
            case FORWARD -> options.keyUp;
            case BACK -> options.keyDown;
            case LEFT -> options.keyLeft;
            case RIGHT -> options.keyRight;
            case SPRINT -> options.keySprint;
            case JUMP -> options.keyJump;
            case SNEAK -> options.keyShift;
        };
    }
}
