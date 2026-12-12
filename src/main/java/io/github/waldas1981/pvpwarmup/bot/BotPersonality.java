package io.github.waldas1981.pvpwarmup.bot;

/** Opponent fighting styles. Each one changes range, strafing, blocking and aggression. */
public enum BotPersonality {
    RUSHER,
    DEFENSIVE,
    COMBO,
    STRAFE,
    AXE,
    SWORD,
    CRYSTAL,
    BOW,
    TACTICAL,
    UNPREDICTABLE,
    ADAPTIVE;

    public static BotPersonality at(int id) {
        var values = values();
        return values[Math.clamp(id, 0, values.length - 1)];
    }

    /** Kit-based default so every duel has a fitting opponent before the menu exposes personalities. */
    public static BotPersonality autoForKit(int kit) {
        return switch (kit) {
            case 6 -> BOW;
            case 5 -> AXE;
            case 4 -> CRYSTAL;
            case 3 -> RUSHER;
            case 2 -> STRAFE;
            case 7 -> SWORD;
            case 8 -> ADAPTIVE;
            default -> RUSHER;
        };
    }
}
