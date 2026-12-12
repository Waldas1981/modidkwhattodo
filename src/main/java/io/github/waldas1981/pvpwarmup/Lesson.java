package io.github.waldas1981.pvpwarmup;

import java.util.List;

import static io.github.waldas1981.pvpwarmup.Lesson.Key.*;

/** The pad order is the data pack's pwa_lane numbering. All times are active game ticks. */
enum Lesson {
    TEMPO("Tempo", 0xffa6ff69, 90,
        new Cue("Select the sword", FIRST),
        new Cue("Match the dummy's strafe", LEFT, RIGHT),
        new Cue("Wait for the meter to fill"),
        new Cue("Tap once, then track again", ATTACK)),
    JAB("Spear jab", 0xff63dcff, 110,
        new Cue("Select the iron spear", FIRST),
        new Cue("Stand on the blue strip", FORWARD, BACK),
        new Cue("Follow the glow, 2 to 4.5 blocks out"),
        new Cue("Tap Attack once. Don't hold Use", ATTACK)),
    CHARGE("Spear charge", 0xffffb354, 200,
        new Cue("Select the iron spear", FIRST),
        new Cue("Hold Use for the 0.6 s wind-up", USE),
        new Cue("Keep holding and sprint", USE, FORWARD, SPRINT),
        new Cue("Stay lined up through contact", USE, FORWARD)),
    DROP("Mace drop", 0xffc7a1ff, 140,
        new Cue("Select the mace", FIRST),
        new Cue("Walk off the purple lip", FORWARD),
        new Cue("Look down and fall > 1.5 blocks"),
        new Cue("Tap in reach, before landing", ATTACK)),
    WIND("Wind swap", 0xffff91bd, 200,
        new Cue("Select wind charges. Look down", FIRST),
        new Cue("Jump and Use at your feet", JUMP, USE),
        new Cue("Switch to the mace on the way up", SECOND),
        new Cue("Aim down. Tap as you fall into reach", ATTACK));

    enum Key {
        FIRST("Hotbar 1"), SECOND("Hotbar 2"), THIRD("Hotbar 3"), FOURTH("Hotbar 4"), FIFTH("Hotbar 5"),
        INVENTORY("Inventory"), ATTACK("Attack"), USE("Use"), FORWARD("Forward"),
        BACK("Back"), LEFT("Left"), RIGHT("Right"), SPRINT("Sprint"), JUMP("Jump"), SNEAK("Sneak");

        final String action;
        Key(String action) { this.action = action; }
    }

    record Cue(String message, List<Key> keys) {
        Cue(String message, Key... keys) {
            this(message, List.of(keys));
        }

        boolean alternatives() {
            return keys.contains(LEFT) || keys.contains(BACK) && keys.contains(FORWARD);
        }
    }

    /** Local player state only. No entity positions, crosshair target or other players. */
    record Motion(int slot, boolean using, boolean sprinting, boolean grounded, double fall,
                  double z, float pitch, float strength, int hold, int wind) {}

    static final int DEMO_TICKS = 80;
    final String name;
    final int color;
    final int par;
    private final List<Cue> steps;

    Lesson(String name, int color, int par, Cue... steps) {
        this.name = name;
        this.color = color;
        this.par = par;
        this.steps = List.of(steps);
    }

    static Lesson at(int lane) {
        return values()[lane - 1];
    }

    int lane() {
        return ordinal() + 1;
    }

    Cue demo(int ticksLeft) {
        int elapsed = Math.clamp(DEMO_TICKS - ticksLeft, 0, DEMO_TICKS - 1);
        return steps.get(elapsed * steps.size() / DEMO_TICKS);
    }

    Cue next(Motion m) {
        if (this == WIND && m.wind > 0) {
            if (m.slot != 1) return steps.get(2);
            if (m.grounded) return new Cue("Look down for the next launch");
            return m.fall > 1.5 ? steps.get(3) : new Cue("Find the glow. Wait for the fall");
        }
        if (m.slot != 0) return steps.getFirst();
        return switch (this) {
            case TEMPO -> m.strength < 0.98f ? steps.get(1) : steps.get(3);
            case JAB -> {
                if (m.using) yield new Cue("Release Use to jab", USE);
                if (m.z < -8) yield new Cue("Back up onto blue", BACK);
                if (m.z >= -6) yield new Cue("Move forward onto blue", FORWARD);
                yield m.strength < 1 ? steps.get(2) : steps.get(3);
            }
            case CHARGE -> !m.using || m.hold < 12 ? steps.get(1) : m.sprinting ? steps.get(3) : steps.get(2);
            case DROP -> m.grounded ? steps.get(1) : m.fall <= 1.5 ? steps.get(2) : steps.get(3);
            case WIND -> m.pitch < 75 ? new Cue("Look straight down at the white tile") : steps.get(1);
        };
    }

    static String correction(int tip) {
        return switch (tip) {
            case 1 -> "Early hit. Wait for a full meter.";
            case 2 -> "Jab from blue, not a held charge.";
            case 3 -> "Wind up first. Keep sprinting through.";
            case 4 -> "Too late? Tap before your feet land.";
            case 5 -> "Swap sooner. Track through the peak.";
            case 6 -> "Reset. Stay on the strip and track.";
            default -> "";
        };
    }

    String medal(int ticks) {
        if (ticks <= 0) return "Unplayed";
        return ticks <= par ? "Gold" : ticks <= par * 3 / 2 ? "Silver" : "Bronze";
    }

    /** Practise unseen skills first, then the largest proportional gap to gold. 6 = circuit. */
    static int recommend(List<Integer> best) {
        int lane = 6;
        double gap = 1.0;
        for (Lesson lesson : values()) {
            int time = best.get(lesson.ordinal());
            if (time <= 0) return lesson.lane();
            double relative = (double) time / lesson.par;
            if (relative > gap) {
                lane = lesson.lane();
                gap = relative;
            }
        }
        return lane;
    }
}
