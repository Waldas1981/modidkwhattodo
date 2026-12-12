package io.github.waldas1981.pvpwarmup;

import java.util.Locale;
import java.util.function.LongSupplier;
import java.util.random.RandomGenerator;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import static io.github.waldas1981.pvpwarmup.PracticeRound.*;

final class WarmupScreen extends Screen {
    private static final int WHITE = 0xFFF3FAFF;
    private static final int MUTED = 0xFFB1C4DD;
    private static final int MINT = 0xFF52F6BC;
    private static final int RED = 0xFFFF818A;
    private static final int INK = 0xFF0B1425;
    private static final int LINE = 0xFF273D55;

    private final TitleScreen parent;
    private final LongSupplier clock;
    private final PracticeRound round; // Null on the drill picker.
    private final long startMs;
    private boolean finished;
    private int cursorX;
    private int cursorY;
    private boolean attackHeld;

    WarmupScreen(TitleScreen parent, LongSupplier clock) {
        this(parent, clock, null);
    }

    private WarmupScreen(TitleScreen parent, LongSupplier clock, Mode mode) {
        super(text(mode == null ? "title" : key(mode)));
        this.parent = parent;
        this.clock = clock;
        round = mode == null ? null : new PracticeRound(mode, RandomGenerator.getDefault());
        startMs = clock.getAsLong() + 3_000;
    }

    private long elapsed() {
        return clock.getAsLong() - startMs;
    }

    private static String key(Mode mode) {
        return mode.name().toLowerCase(Locale.ROOT);
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("pvpwarmup." + key, args);
    }

    private static int accent(Mode mode) {
        return switch (mode) {
            case FLICK -> MINT;
            case STRAFE -> 0xFF6DC8FF;
            case TEMPO -> 0xFFFFC85F;
        };
    }

    @Override
    protected void init() {
        int x = width / 2;
        int y = height / 2;
        if (round == null) {
            for (Mode mode : Mode.values()) {
                addRenderableWidget(Button.builder(text(key(mode)), b -> start(mode))
                    .bounds(x - 100, y - 53 + 40 * mode.ordinal(), 200, 20).build());
            }
            addRenderableWidget(Button.builder(text("back"), b -> onClose())
                .bounds(x - 75, y + 73, 150, 20).build());
        } else if (finished) {
            addRenderableWidget(Button.builder(text("retry"), b -> start(round.mode))
                .bounds(x - 102, y + 73, 100, 20).build());
            addRenderableWidget(Button.builder(text("drills"), b -> onClose())
                .bounds(x + 2, y + 73, 100, 20).build());
        }
    }

    private void start(Mode mode) {
        minecraft.gui.setScreen(new WarmupScreen(parent, clock, mode));
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(round == null ? parent : new WarmupScreen(parent, clock));
    }

    @Override
    public void tick() {
        if (round != null && !finished && elapsed() >= DURATION) {
            finished = true;
            rebuildWidgets();
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (round == null || finished) {
            return super.mouseClicked(event, doubleClick);
        }
        var attack = minecraft.options.keyAttack;
        if (attack.matchesMouse(event) || attack.isUnbound() && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            round.click(elapsed(), event.x(), event.y());
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (round != null && !finished && event.key() != InputConstants.KEY_ESCAPE
                && minecraft.options.keyAttack.matches(event)) {
            if (!attackHeld) round.click(elapsed(), cursorX, cursorY);
            attackHeld = true;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (minecraft.options.keyAttack.matches(event)) attackHeld = false;
        return super.keyReleased(event);
    }

    private Component hint(Mode mode) {
        var binding = minecraft.options.keyAttack.isUnbound() ? text("fallback")
            : minecraft.options.keyAttack.getTranslatedKeyMessage();
        return text(key(mode) + ".hint", binding);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, width, height, INK, 0xFF142B41);
        for (int x = width / 2 % 24; x < width; x += 24) {
            g.fill(x, 0, x + 1, height, 0x103FA2BB);
        }
        for (int y = height / 2 % 24; y < height; y += 24) {
            g.fill(0, y, width, y + 1, 0x103FA2BB);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int x = width / 2;
        int y = height / 2;
        if (round == null || finished) {
            g.fill(x - 134, y - 106, x + 134, y + 106, LINE);
            g.fill(x - 133, y - 105, x + 133, y + 105, INK);
            int color = finished ? accent(round.mode) : MINT;
            g.fill(x - 134, y - 106, x + 134, y - 104, color);
            heading(g, title, y - 92, color, 2);
            if (finished) {
                results(g, x, y);
            } else {
                g.centeredText(font, text("subtitle", DURATION / 1000), x, y - 69, MUTED);
                for (Mode mode : Mode.values()) {
                    int top = y - 53 + 40 * mode.ordinal();
                    g.fill(x - 106, top, x - 103, top + 20, accent(mode));
                    g.centeredText(font, hint(mode), x, top + 23, MUTED);
                }
            }
        } else {
            cursorX = mouseX;
            cursorY = mouseY;
            play(g, x, y, elapsed());
        }
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    private void heading(GuiGraphicsExtractor g, Component label, int top, int color, int scale) {
        g.pose().pushMatrix();
        g.pose().translate(width / 2f, top);
        g.pose().scale(scale);
        g.centeredText(font, label, 0, 0, color);
        g.pose().popMatrix();
    }

    private void results(GuiGraphicsExtractor g, int x, int y) {
        Score score = round.score();
        boolean tempo = round.mode == Mode.TEMPO;
        g.centeredText(font, text("complete"), x, y - 69, WHITE);
        stat(g, x, y - 46, tempo ? "beats" : "targets", score.hits() + " / " + score.opportunities());
        stat(g, x, y - 24, "accuracy", score.accuracy() + "%");
        stat(g, x, y - 2, "streak", Integer.toString(score.bestStreak()));
        stat(g, x, y + 20, tempo ? "offset" : "speed", score.averageMs() < 0 ? "-" : score.averageMs() + " ms");
        String tip = score.accuracy() >= 90 ? "tip.clean" : tempo ? "tip.tempo" : "tip.aim";
        g.centeredText(font, text(tip), x, y + 49, MUTED);
    }

    private void stat(GuiGraphicsExtractor g, int x, int y, String key, String value) {
        g.text(font, text(key), x - 104, y, MUTED);
        g.text(font, value, x + 104 - font.width(value), y, WHITE);
        g.fill(x - 104, y + 13, x + 104, y + 14, LINE);
    }

    private void play(GuiGraphicsExtractor g, int x, int y, long elapsed) {
        int color = accent(round.mode);
        g.text(font, title, 12, 10, color);
        g.text(font, text("escape"), 12, height - 19, MUTED);
        if (elapsed < 0) {
            heading(g, Component.literal(Long.toString((-elapsed + 999) / 1000)), y - 25, color, 4);
            g.centeredText(font, hint(round.mode), x, y + 24, WHITE);
            return;
        }

        int remaining = Math.max(0, DURATION - (int) elapsed);
        g.fill(12, 25, width - 12, 27, LINE);
        g.fill(12, 25, 12 + (width - 24) * remaining / DURATION, 27, color);
        g.centeredText(font, text("seconds", (remaining + 999) / 1000), x, 10, WHITE);
        var score = round.score();
        var hits = text("hits", score.hits());
        var best = text("best", score.bestStreak());
        g.text(font, hits, width - 12 - font.width(hits), 10, WHITE);
        g.text(font, best, width - 12 - font.width(best), height - 19, MUTED);

        if (round.mode == Mode.TEMPO) {
            lane(g, x, y, elapsed, color);
        } else {
            Target t = round.showTarget(elapsed, width, height);
            int right = t.x() + t.size();
            int bottom = t.y() + t.size();
            g.fill(t.x(), t.y(), right, bottom, color);
            g.fill(t.x() + 2, t.y() + 2, right - 2, bottom - 2, INK);
            int pad = t.size() / 3;
            g.fill(t.x() + pad, t.y() + pad, right - pad, bottom - pad, color);
        }
        Feedback feedback = round.feedback();
        if (feedback != null && elapsed - feedback.at() < 450) {
            Component label;
            if (round.mode == Mode.TEMPO) {
                label = text(feedback.hit() ? "onbeat" : feedback.millis() < 0 ? "early" : "late",
                    Math.abs(feedback.millis()));
            } else {
                label = feedback.hit() ? text("hit", feedback.millis()) : text("miss");
            }
            g.centeredText(font, label, x, height - 19, feedback.hit() ? MINT : RED);
        }
    }

    private void lane(GuiGraphicsExtractor g, int x, int y, long elapsed, int color) {
        int spacing = Math.min((width - 48) / 4, 112);
        int window = Math.round((float) spacing * WINDOW / BEAT);
        g.centeredText(font, hint(Mode.TEMPO), x, y - 50, WHITE);
        g.fill(x - 2 * spacing, y - 16, x + 2 * spacing, y + 16, INK);
        g.fill(x - window, y - 16, x + window + 1, y + 16, 0x6652F6BC);
        g.fill(x, y - 22, x + 1, y + 22, MINT);
        for (int i = 0; i < BEATS; i++) {
            long offset = beatTime(i) - elapsed;
            int dx = Math.round((float) offset * spacing / BEAT);
            if (Math.abs(dx) < 2 * spacing - 5) {
                int block = Math.abs(offset) <= WINDOW ? MINT : offset > 0 ? color : LINE;
                g.fill(x + dx - 5, y - 5, x + dx + 6, y + 6, block);
            }
        }
        g.centeredText(font, text("cadence", BEATS, BEAT), x, y + 35, MUTED);
    }
}
