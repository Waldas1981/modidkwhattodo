package io.github.waldas1981.pvpwarmup.bot;

import java.util.Properties;

/**
 * Pure bot tuning: difficulty tables, personality modifiers and kit adjustments.
 * Kept free of Minecraft classes so every rule is unit-testable.
 *
 * <p>Difficulties: 0 Beginner, 1 Easy, 2 Intermediate, 3 Advanced, 4 Expert,
 * 5 Master, 6 Custom (properties file on top of Expert). A negative difficulty
 * derives from the arena tier (1→Beginner, 2→Intermediate, 3→Master).
 */
public record BotSettings(
        int difficulty,
        BotPersonality personality,
        boolean ranged,
        boolean retreat,
        double speed,
        int reactionTicks,
        float attackThreshold,
        float aimErrorDeg,
        int strafeFlipTicks,
        double strafeStrength,
        double missChance,
        double blockChance,
        double dodgeChance,
        boolean crits,
        double preferredRange,
        boolean sprintOnHit,
        int appleHealth,
        double reach,
        int jumpiness,
        int drawTicks,
        int shotCooldown) {

    public static BotSettings of(int tier, int kit, int difficulty, int personalityId) {
        return of(tier, kit, difficulty, personalityId, new Properties());
    }

    /** Custom difficulty reads its individual overrides (speed, reaction, accuracy...) from {@code overrides}. */
    public static BotSettings of(int tier, int kit, int difficulty, int personalityId, Properties overrides) {
        int resolvedDifficulty = difficulty >= 0 ? Math.clamp(difficulty, 0, 6)
            : switch (Math.clamp(tier, 1, 3)) {
                case 1 -> 0;
                case 2 -> 2;
                default -> 5;
            };
        BotPersonality personality = personalityId >= 0 ? BotPersonality.at(personalityId)
            : BotPersonality.autoForKit(kit);
        if (resolvedDifficulty == 6) return custom(personality, kit, overrides == null ? new Properties() : overrides);
        return build(resolvedDifficulty, personality, kit);
    }

    /** Custom difficulty: expert defaults overlaid by a properties file (speed, reaction, accuracy...). */
    public static BotSettings custom(BotPersonality personality, int kit, Properties overrides) {
        var settings = build(4, personality, kit);
        double speed = parse(overrides, "speed", settings.speed);
        int reaction = (int) Math.round(parse(overrides, "reaction", settings.reactionTicks));
        double accuracy = parse(overrides, "accuracy", 1.0 - settings.aimErrorDeg / 25.0);
        double miss = parse(overrides, "miss", settings.missChance);
        double block = parse(overrides, "block", settings.blockChance);
        double dodge = parse(overrides, "dodge", settings.dodgeChance);
        double aggression = parse(overrides, "aggression", 0.5);
        int apple = (int) Math.round(parse(overrides, "health", settings.appleHealth));
        return new BotSettings(6, settings.personality, settings.ranged, settings.retreat,
            Math.clamp(speed, 0.08, 0.4), Math.clamp(reaction, 1, 40),
            settings.attackThreshold, (float) Math.clamp((1.0 - accuracy) * 25.0, 1.0, 25.0),
            settings.strafeFlipTicks, Math.clamp(0.2 + aggression * 1.2, 0.1, 1.4),
            Math.clamp(miss, 0.0, 0.9), Math.clamp(block, 0.0, 1.0),
            Math.clamp(dodge, 0.0, 1.0), settings.crits, settings.preferredRange,
            settings.sprintOnHit, Math.clamp(apple, 1, 19), settings.reach,
            settings.jumpiness, settings.drawTicks, settings.shotCooldown);
    }

    private static double parse(Properties p, String key, double fallback) {
        String raw = p == null ? null : p.getProperty(key);
        if (raw == null) return fallback;
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException invalid) {
            return fallback;
        }
    }

    private static BotSettings build(int d, BotPersonality p, int kit) {
        double speed = switch (d) {
            case 0 -> 0.165;
            case 1 -> 0.185;
            case 2 -> 0.205;
            case 3 -> 0.225;
            case 4 -> 0.245;
            default -> 0.265;
        };
        int reaction = switch (d) {
            case 0 -> 16;
            case 1 -> 12;
            case 2 -> 9;
            case 3 -> 6;
            case 4 -> 4;
            default -> 3;
        };
        float threshold = switch (d) {
            case 0 -> 0.50f;
            case 1 -> 0.65f;
            case 2 -> 0.80f;
            case 3 -> 0.90f;
            case 4 -> 0.95f;
            default -> 0.98f;
        };
        float aimError = switch (d) {
            case 0 -> 22f;
            case 1 -> 15f;
            case 2 -> 10f;
            case 3 -> 6f;
            case 4 -> 4f;
            default -> 2.5f;
        };
        int flip = switch (d) {
            case 0 -> 55;
            case 1 -> 42;
            case 2 -> 30;
            case 3 -> 22;
            case 4 -> 16;
            default -> 11;
        };
        double miss = switch (d) {
            case 0 -> 0.28;
            case 1 -> 0.16;
            case 2 -> 0.09;
            case 3 -> 0.05;
            case 4 -> 0.02;
            default -> 0.0;
        };
        double block = switch (d) {
            case 0 -> 0.04;
            case 1 -> 0.12;
            case 2 -> 0.25;
            case 3 -> 0.40;
            case 4 -> 0.55;
            default -> 0.70;
        };
        double dodge = switch (d) {
            case 0 -> 0.05;
            case 1 -> 0.12;
            case 2 -> 0.22;
            case 3 -> 0.34;
            case 4 -> 0.48;
            default -> 0.60;
        };
        boolean crits = d >= 2;
        int apple = switch (d) {
            case 0 -> 14;
            case 1 -> 12;
            case 2 -> 10;
            case 3 -> 9;
            case 4 -> 8;
            default -> 7;
        };
        double reach = switch (d) {
            case 0 -> 2.75;
            case 1 -> 2.85;
            case 2 -> 2.90;
            case 3 -> 2.95;
            default -> 3.0;
        };
        int jumpiness = d >= 2 ? 1 : 0;
        int draw = 20 - d;
        int shotCooldown = 34 - d * 3;

        double strafeStrength = 0.55;
        double preferredRange = 2.3;
        boolean sprintOnHit = true;
        boolean ranged = false;
        boolean retreat = false;
        switch (p) {
            case RUSHER -> {
                preferredRange = 2.0;
                strafeStrength = 0.4;
            }
            case DEFENSIVE -> {
                preferredRange = 3.3;
                strafeStrength = 0.5;
                sprintOnHit = false;
                retreat = true;
                block = Math.min(1.0, block * 2);
            }
            case COMBO -> {
                preferredRange = 2.1;
                strafeStrength = 0.45;
                sprintOnHit = false;
                threshold = Math.max(0.4f, threshold * 0.92f);
            }
            case STRAFE -> {
                strafeStrength = 0.85;
                flip = Math.max(6, (int) (flip * 0.7));
            }
            case AXE -> {
                block = Math.min(1.0, block * 1.3);
                threshold = Math.max(threshold, 0.9f);
            }
            case CRYSTAL -> {
                preferredRange = 2.0;
                dodge = Math.min(1.0, dodge * 1.3);
                strafeStrength = 0.6;
            }
            case BOW -> {
                ranged = true;
                sprintOnHit = false;
            }
            case TACTICAL -> {
                preferredRange = 3.0;
                block = Math.min(1.0, block * 1.5);
                threshold = Math.max(0.4f, threshold * 0.97f);
            }
            case UNPREDICTABLE -> {
                flip = Math.max(6, flip / 2);
                miss = Math.min(0.9, miss * 1.5);
                jumpiness += 1;
                strafeStrength = 0.75;
            }
            case ADAPTIVE -> {
                strafeStrength = 0.7;
                dodge = Math.min(1.0, dodge * 1.2);
                reaction = Math.max(2, reaction - 1);
            }
            case SWORD -> {
                // Balanced baseline.
            }
        }
        if (kit == 2) reach += 0.5; // The iron spear out-reaches a sword.
        return new BotSettings(d, p, ranged, retreat, speed, reaction, threshold, aimError,
            flip, strafeStrength, miss, block, dodge, crits, preferredRange, sprintOnHit,
            apple, reach, jumpiness, draw, shotCooldown);
    }
}
