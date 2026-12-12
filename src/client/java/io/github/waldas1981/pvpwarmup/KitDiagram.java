package io.github.waldas1981.pvpwarmup;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A tiny 54 x 22 side view, shared by the slow playbook and the pre-duel countdown. */
final class KitDiagram {
    private static final int RIVAL = 0xffff827d;
    private static final int WHITE = 0xfff3faff;
    private static final int MINT = 0xff52f6bc;

    static void draw(GuiGraphicsExtractor g, int x, int y, DuelKit kit, int elapsed) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.fill(0, 20, 54, 21, 0xff7086a3);
        int phase = elapsed / 20;
        int tick = elapsed % 20;
        int player = 6;
        int rival = 47;
        int lift = 0;
        boolean contact = false;
        switch (kit) {
            case DIAMOND, AXE, FREESTYLE -> {
                player += Math.min(20, elapsed / 2);
                rival -= Math.min(12, elapsed / 3);
                int guard = kit == DuelKit.AXE ? 1 : 2;
                if (phase == guard) g.fill(player + 3, 11, player + 5, 19, WHITE);
                contact = phase == guard + 1 && tick < 9;
            }
            case SPEAR -> {
                player += Math.clamp(elapsed - 36, 0, 29);
                int reach = phase == 3 && tick > 8 ? 11 : 7;
                g.fill(player + 2, 14, player + reach, 15, WHITE);
                contact = player + reach >= rival - 2;
            }
            case MACE -> {
                float flight = Math.clamp((elapsed - 24) / 52f, 0, 1);
                lift = Math.round(44 * flight * (1 - flight));
                player += Math.round(35 * flight);
                if (phase == 1) {
                    g.fill(3, 18, 11, 19, WHITE);
                    g.fill(1, 16, 5, 17, kit.color);
                }
                contact = elapsed >= 72;
            }
            case CRYSTAL -> {
                g.fill(24, 17, 34, 20, 0xff755792);
                if (phase == 2) {
                    int cy = 11 + tick / 5 % 2;
                    g.fill(27, cy - 4, 31, cy + 4, kit.color);
                    g.fill(25, cy - 2, 33, cy + 2, kit.color);
                    g.fill(28, cy - 1, 30, cy + 1, WHITE);
                } else if (phase == 3) {
                    g.fill(28 - tick, 11, 30 - tick, 13, WHITE);
                    g.fill(28 + tick, 11, 30 + tick, 13, WHITE);
                    g.fill(28, Math.max(1, 11 - tick), 30, Math.max(3, 13 - tick), kit.color);
                }
            }
            case BOW -> {
                if (phase == 1) g.fill(13 - tick / 5, 14, 16, 15, WHITE);
                if (phase == 2) {
                    g.fill(9 + 2 * tick, 14, 14 + 2 * tick, 15, WHITE);
                    contact = tick >= 17;
                }
                if (phase == 3) player += tick;
                g.fill(28, 12, 32, 20, 0xff7086a3);
            }
            case NETHERITE -> {
                player += Math.min(27, elapsed);
                rival -= 5;
                contact = phase == 1 && tick > 8;
                if (phase == 3) {
                    int top = 16 - tick / 2;
                    g.fill(player - 6, top - 2, player - 5, top + 3, MINT);
                    g.fill(player - 8, top, player - 3, top + 1, MINT);
                }
            }
        }
        figure(g, player, 20 - lift, kit.color);
        figure(g, rival, 20, contact ? WHITE : RIVAL);
        if (contact && kit != DuelKit.BOW) g.fill(player + 2, 14 - lift, rival - 1, 15 - lift, WHITE);
        g.pose().popMatrix();
    }

    private static void figure(GuiGraphicsExtractor g, int x, int feet, int color) {
        g.fill(x - 2, feet - 9, x + 2, feet - 5, color);
        g.fill(x - 1, feet - 5, x + 1, feet, color);
    }
}
