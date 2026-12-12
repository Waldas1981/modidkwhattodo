package io.github.waldas1981.pvpwarmup;

import java.util.EnumSet;

import io.github.waldas1981.pvpwarmup.Lesson.Key;

/** Four-step key-order drill. Consumes only events sent to the rehearsal screen. */
final class KitRehearsal {
    private final DuelKit kit;
    private final EnumSet<Key> held = EnumSet.noneOf(Key.class);
    private int step;
    private int corrections;
    private boolean wrong;

    KitRehearsal(DuelKit kit) { this.kit = kit; }

    int step() { return step; }
    int corrections() { return corrections; }
    boolean wrong() { return wrong; }
    boolean complete() { return step == 4; }

    void input(Key key, boolean pressed) {
        if (complete()) return;
        if (pressed ? !held.add(key) : !held.remove(key)) return;
        // In the bow sequence drawing and releasing are different steps on the same key.
        if (kit == DuelKit.BOW && step == 2) {
            if (key == Key.USE && !pressed) advance();
            return;
        }
        if (!pressed) return;
        var cue = kit.demo(80 - step * 20);
        if (!cue.keys().contains(key) || key == Key.ATTACK && held.contains(Key.USE)) {
            wrong = true;
            corrections++;
        } else if (cue.alternatives() || held.containsAll(cue.keys())) {
            advance();
        }
    }

    private void advance() {
        step++;
        wrong = false;
    }
}
