package io.github.waldas1981.pvpwarmup;

import java.util.List;

/** Snapshot of the Academy's NPC match, not a multiplayer opponent. */
record DuelState(int kit, int arena, int tier, int outcome, int hp, int dealt, int taken, int blocked,
                 int crystals, int shots, int wins, int losses, int streak, int bestStreak, List<Integer> badges) {
    static final List<String> ARENAS = List.of("Citadel", "Grove", "Forge");
    static final List<String> TIERS = List.of("Rookie", "Skilled", "Master");

    DuelState {
        kit = Math.clamp(kit, 1, DuelKit.values().length);
        arena = Math.clamp(arena, 1, ARENAS.size());
        tier = Math.clamp(tier, 1, TIERS.size());
        badges = List.copyOf(badges);
    }

    record Selection(int kit, int arena, int tier) {
        Selection {
            if (kit < 0 || kit > DuelKit.values().length || arena < 1 || arena > ARENAS.size()
                    || tier < 1 || tier > TIERS.size()) throw new IllegalArgumentException("Invalid Academy selection");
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
