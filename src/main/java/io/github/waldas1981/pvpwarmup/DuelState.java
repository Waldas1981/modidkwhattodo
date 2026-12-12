package io.github.waldas1981.pvpwarmup;

import java.util.List;

/** Snapshot of the Academy's NPC match, not a multiplayer opponent. */
record DuelState(int kit, int arena, int tier, int diff, int pers, int outcome, int hp, int dealt, int taken,
                 int blocked, int crystals, int shots, int wins, int losses, int streak, int bestStreak,
                 List<Integer> badges) {
    static final List<String> ARENAS = List.of("Citadel", "Grove", "Forge");
    static final List<String> TIERS = List.of("Rookie", "Skilled", "Master");
    /** Bot tuning levels; -1 derives Beginner/Intermediate/Master from the rival tier. */
    static final int DIFFICULTIES = 7;
    /** Distinct fighting styles; -1 picks the kit's fitting default. */
    static final int PERSONALITIES = 11;

    DuelState {
        kit = Math.clamp(kit, 1, DuelKit.values().length);
        arena = Math.clamp(arena, 1, ARENAS.size());
        tier = Math.clamp(tier, 1, TIERS.size());
        diff = Math.clamp(diff, -1, DIFFICULTIES - 1);
        pers = Math.clamp(pers, -1, PERSONALITIES - 1);
        badges = List.copyOf(badges);
    }

    record Selection(int kit, int arena, int tier, int diff, int pers) {
        Selection(int kit, int arena, int tier) {
            this(kit, arena, tier, -1, -1);
        }

        Selection {
            if (kit < 0 || kit > DuelKit.values().length || arena < 1 || arena > ARENAS.size()
                    || tier < 1 || tier > TIERS.size() || diff < -1 || diff >= DIFFICULTIES
                    || pers < -1 || pers >= PERSONALITIES) {
                throw new IllegalArgumentException("Invalid Academy selection");
            }
        }
    }

    String rank(int id) {
        int badge = badges.get(id - 1);
        return badge >= 1 && badge <= TIERS.size() ? TIERS.get(badge - 1) : "Unranked";
    }

    String review(int wind) {
        if (outcome == 1 && tier < 3) return "Next: face Rook on " + TIERS.get(tier) + ".";
        if (outcome == 1) return "Master cleared! Try a different kit.";
        return DuelKit.at(kit).review(dealt, blocked, shots, crystals, wind);
    }
}
