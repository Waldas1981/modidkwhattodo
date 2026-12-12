package io.github.waldas1981.pvpwarmup;

import java.util.List;

import io.github.waldas1981.pvpwarmup.Lesson.Cue;
import io.github.waldas1981.pvpwarmup.Lesson.Motion;

import static io.github.waldas1981.pvpwarmup.Lesson.Key.*;

/** Each kit has a short demonstration, a live sequence and a post-match focus. */
enum DuelKit {
    DIAMOND("Diamond", 0xff69eaff, "Diamond sword + axe  /  shield  /  3 apples",
        new Cue("Select your sword", FIRST), new Cue("Strafe while it recharges", LEFT, RIGHT),
        new Cue("Hold to raise the shield", USE), new Cue("Release block. Tap once at full", ATTACK)),
    SPEAR("Spear", 0xffffb354, "Iron spear + sword  /  3 apples",
        new Cue("Select the spear", FIRST), new Cue("Wind up for 0.6 s", USE),
        new Cue("Keep holding and sprint", USE, FORWARD, SPRINT), new Cue("Release Use. Tap for a separate jab", ATTACK)),
    MACE("Mace", 0xffc7a1ff, "32 wind charges + mace  /  3 apples",
        new Cue("Select charges. Look down", FIRST), new Cue("Jump and Use on the floor", JUMP, USE),
        new Cue("Select the mace on the rise", SECOND), new Cue("Tap as you fall into reach", ATTACK)),
    CRYSTAL("Crystal", 0xffff91bd, "Obsidian + End Crystals  /  sword  /  totem",
        new Cue("Select obsidian or find a dark pad", FIRST), new Cue("Pick an End Crystal", SECOND),
        new Cue("Use on an empty obsidian tile", USE), new Cue("Tap the crystal. Watch your hearts", ATTACK)),
    AXE("Axe", 0xffa6ff69, "Diamond axe + sword  /  shield  /  3 apples",
        new Cue("Select the axe", FIRST), new Cue("Hold Use to block", USE),
        new Cue("Release. Tap with a full meter", ATTACK), new Cue("Change tempo with the sword", SECOND)),
    BOW("Bow", 0xfffd8f80, "Bow + 64 arrows  /  sword  /  3 apples",
        new Cue("Select the bow", FIRST), new Cue("Draw for a second", USE),
        new Cue("Release Use to shoot", USE), new Cue("Change cover after each shot", LEFT, RIGHT)),
    NETHERITE("Netherite", 0xffc1bedf, "Netherite armour + sword + axe  /  splash healing",
        new Cue("Select the sword", FIRST), new Cue("Commit on a full meter", ATTACK),
        new Cue("Select a healing splash", THIRD), new Cue("Use at your feet when low", USE)),
    FREESTYLE("Freestyle", 0xffffdb65, "Build your own hotbar  /  spare items in inventory",
        new Cue("Remember your custom hotbar", INVENTORY), new Cue("Stay mobile", LEFT, RIGHT),
        new Cue("Use your chosen utility", USE), new Cue("Time the next full swing", ATTACK));

    final String name;
    final int color;
    final String contents;
    private final List<Cue> sequence;

    DuelKit(String name, int color, String contents, Cue... sequence) {
        this.name = name;
        this.color = color;
        this.contents = contents;
        this.sequence = List.of(sequence);
    }

    int id() { return ordinal() + 1; }

    static DuelKit at(int id) { return values()[id - 1]; }

    Cue demo(int left) {
        return sequence.get(Math.clamp(80 - left, 0, 79) / 20);
    }

    record Supplies(boolean apples, boolean splash, boolean spareSplash) {}

    Cue next(Motion m, float hearts, int crystalPhase, int shots, Supplies supplies) {
        if (this != FREESTYLE && m.slot() == 3 && supplies.apples()) return new Cue("Hold Use for the golden apple", USE);
        if (this == NETHERITE) {
            if ((m.slot() == 2 && supplies.splash()) || (m.slot() == 4 && supplies.spareSplash())) return sequence.getLast();
            if (hearts <= 5 && supplies.splash()) return sequence.get(2);
            if (hearts <= 5 && supplies.spareSplash()) return new Cue("Use the spare healing splash", FIFTH);
        }
        if (this != FREESTYLE && hearts <= 4 && supplies.apples()) return new Cue("Low hearts. Check your apples", FOURTH);
        if (this != FREESTYLE && m.slot() > (this == CRYSTAL ? 2 : 1)) return sequence.getFirst();
        return switch (this) {
            case MACE -> {
                if (!m.grounded()) {
                    if (m.slot() != 1) yield sequence.get(2);
                    yield m.fall() > 1.5 ? sequence.get(3) : new Cue("Track the descent. Wait for the fall");
                }
                yield m.slot() != 0 || m.pitch() < 75 ? sequence.getFirst() : sequence.get(1);
            }
            case SPEAR -> {
                if (m.slot() == 1) yield melee(m);
                if (m.slot() != 0) yield sequence.getFirst();
                if (m.using()) yield m.hold() < 12 ? sequence.get(1) : sequence.get(2);
                yield m.strength() < 1 ? new Cue("Recover and keep your distance", LEFT, RIGHT)
                    : new Cue("Jab at 2-4.5 blocks; Use for charge", ATTACK);
            }
            case CRYSTAL -> switch (m.slot()) {
                case 0 -> new Cue("Place obsidian or use a dark pad", USE);
                case 1 -> crystalPhase == 1 ? new Cue("Tap the crystal or switch to sword", ATTACK) : sequence.get(2);
                case 2 -> melee(m);
                default -> sequence.get(1);
            };
            case BOW -> {
                if (m.slot() == 1) yield melee(m);
                if (m.slot() != 0) yield sequence.getFirst();
                if (!m.using()) yield shots == 0 ? sequence.get(1) : new Cue("Change cover, then draw again", USE);
                yield m.hold() >= 20 ? sequence.get(2) : new Cue("Keep drawing", USE);
            }
            case DIAMOND, AXE -> m.using() ? new Cue("Release the shield before attacking", USE)
                : m.strength() < 0.98f ? new Cue("Recover your meter. Block if ready", USE) : melee(m);
            case NETHERITE, FREESTYLE -> melee(m);
        };
    }

    private static Cue melee(Motion m) {
        return m.strength() < 0.98f ? new Cue("Recover while moving", LEFT, RIGHT)
            : new Cue("Meter full. Tap once in reach", ATTACK);
    }

    String review(int damage, int blocked, int shots, int crystals, int wind) {
        return switch (this) {
            case DIAMOND, AXE -> blocked == 0 ? "Next: practise a shield block." : "Try a shorter block-to-swing gap.";
            case SPEAR -> "Try the blue jab and orange charge pads.";
            case MACE -> wind == 0 ? "Try the pink wind-swap pad." : "Wait for the fall before tapping.";
            case CRYSTAL -> crystals == 0 ? "Next: place a crystal on a dark pad." : "Rehearse your crystal-to-sword swap.";
            case BOW -> shots == 0 ? "Draw and release Use to shoot." : "Find cover between full draws.";
            case NETHERITE -> "Practise swapping back after healing.";
            case FREESTYLE -> damage == 0 ? "Simplify your starting hotbar." : "Try the same hotbar in a new arena.";
        };
    }
}
