package io.github.waldas1981.pvpwarmup;

import java.util.random.RandomGenerator;

/** A single local drill. All times are milliseconds relative to the end of the countdown. */
final class PracticeRound {
    enum Mode { FLICK, STRAFE, TEMPO }

    static final int DURATION = 20_000;
    static final int BEAT = 625;
    static final int BEATS = DURATION / BEAT;
    static final int WINDOW = 75;

    record Target(int x, int y, int size) {
        boolean contains(double mouseX, double mouseY) {
            return mouseX >= x && mouseX < x + size && mouseY >= y && mouseY < y + size;
        }
    }

    record Feedback(long at, boolean hit, int millis) {}

    record Score(int hits, int opportunities, int bestStreak, int averageMs) {
        int accuracy() {
            return opportunities == 0 ? 0 : Math.round(100f * hits / opportunities);
        }
    }

    final Mode mode;
    private final RandomGenerator random;
    private double anchorX;
    private double anchorY;
    private long spawnedAt;
    private Target visible;
    private int lastBeat = -1;
    private int attempts;
    private int hits;
    private int streak;
    private int bestStreak;
    private int totalMs;
    private Feedback feedback;

    PracticeRound(Mode mode, RandomGenerator random) {
        this.mode = mode;
        this.random = random;
        anchorX = random.nextDouble();
        anchorY = random.nextDouble();
    }

    // Score against the exact square the user saw, not its predicted position at input time.
    Target showTarget(long elapsed, int width, int height) {
        double x = anchorX;
        if (mode == Mode.STRAFE) {
            double sway = Math.sin((elapsed - spawnedAt) / 240.0);
            x = 0.18 + 0.64 * anchorX + 0.18 * sway;
        }
        int size = Math.clamp(Math.min(width, height) / 13, 16, 40);
        int left = 16 + (int) (x * (width - size - 32));
        int top = 40 + (int) (anchorY * (height - size - 80));
        visible = new Target(left, top, size);
        return visible;
    }

    static int beatTime(int beat) {
        // Centre each beat in its own slot so the first and last have equal windows.
        return beat * BEAT + BEAT / 2;
    }

    void click(long elapsed, double mouseX, double mouseY) {
        if (elapsed < 0 || elapsed >= DURATION) {
            return;
        }

        boolean hit;
        int millis;
        if (mode == Mode.TEMPO) {
            int beat = (int) (elapsed / BEAT);
            if (beat <= lastBeat) {
                return; // Only the first click in a slot counts, even if it was early.
            }
            if (beat != lastBeat + 1) {
                streak = 0;
            }
            lastBeat = beat;
            millis = (int) elapsed - beatTime(beat);
            hit = Math.abs(millis) <= WINDOW;
            totalMs += Math.abs(millis);
        } else {
            if (visible == null) {
                return;
            }
            hit = visible.contains(mouseX, mouseY);
            millis = (int) (elapsed - spawnedAt);
            if (hit) {
                totalMs += millis;
                spawnedAt = elapsed;
                visible = null;
                // Move at least a quarter of the way across the range on the next flick.
                anchorX = (anchorX + 0.25 + random.nextDouble() * 0.5) % 1.0;
                anchorY = random.nextDouble();
            }
        }

        attempts++;
        if (hit) {
            hits++;
            streak++;
            bestStreak = Math.max(bestStreak, streak);
        } else {
            streak = 0;
        }
        feedback = new Feedback(elapsed, hit, millis);
    }

    Feedback feedback() {
        return feedback;
    }

    Score score() {
        // Skipped beats lower the score but have no measurable timing offset.
        int samples = mode == Mode.TEMPO ? attempts : hits;
        int average = samples == 0 ? -1 : Math.round((float) totalMs / samples);
        return new Score(hits, mode == Mode.TEMPO ? BEATS : attempts, bestStreak, average);
    }
}
