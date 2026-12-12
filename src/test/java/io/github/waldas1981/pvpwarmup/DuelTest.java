package io.github.waldas1981.pvpwarmup;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import static io.github.waldas1981.pvpwarmup.DuelKit.*;
import static io.github.waldas1981.pvpwarmup.Lesson.*;
import static io.github.waldas1981.pvpwarmup.Lesson.Key.*;
import static org.junit.Assert.*;

public class DuelTest {
    private static final Supplies FULL = new Supplies(true, true, true);
    private static final Motion READY = new Motion(0, false, false, true, 0, 19, 85, 1, 0, 0);

    @Test public void eightKitsAndEveryArenaTierCanBeSelectedButNotInvalidScores() {
        assertEquals(8, DuelKit.values().length);
        for (var kit : DuelKit.values()) {
            assertSame(kit, DuelKit.at(kit.id()));
            for (int a = 1; a <= DuelState.ARENAS.size(); a++) {
                for (int t = 1; t <= DuelState.TIERS.size(); t++) {
                    assertEquals(kit.id(), new DuelState.Selection(kit.id(), a, t).kit());
                }
            }
        }
        assertEquals(0, new DuelState.Selection(0, 1, 1).kit()); // Return to lobby
        assertThrows(IllegalArgumentException.class, () -> new DuelState.Selection(9, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new DuelState.Selection(-1, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new DuelState.Selection(1, 4, 1));
        assertThrows(IllegalArgumentException.class, () -> new DuelState.Selection(1, 1, 0));
        // Difficulty and personality extend the selection: -1 stays auto, bounds are enforced.
        assertEquals(-1, new DuelState.Selection(1, 1, 1).diff());
        assertEquals(6, new DuelState.Selection(1, 1, 1, 6, 10).diff());
        assertEquals(10, new DuelState.Selection(1, 1, 1, 6, 10).pers());
        assertThrows(IllegalArgumentException.class, () -> new DuelState.Selection(1, 1, 1, 7, 1));
        assertThrows(IllegalArgumentException.class, () -> new DuelState.Selection(1, 1, 1, -2, 1));
        assertThrows(IllegalArgumentException.class, () -> new DuelState.Selection(1, 1, 1, 1, 11));
        assertThrows(IllegalArgumentException.class, () -> new DuelState.Selection(1, 1, 1, 1, -2));
        assertEquals(7, DuelState.DIFFICULTIES);
        assertEquals(11, DuelState.PERSONALITIES);
    }

    @Test public void progressIsPerKitAndSnapshotDoesNotChangeWithLiveScores() {
        var badges = new ArrayList<>(List.of(1, 3, 0, 2, 0, 0, 0, 0));
        var duel = new DuelState(4, 2, 2, -1, -1, 1, 0, 80, 50, 0, 1, 0, 3, 1, 1, 2, badges);
        badges.set(3, 3);
        assertEquals("Rookie", duel.rank(1));
        assertEquals("Master", duel.rank(2));
        assertEquals("Unranked", duel.rank(3));
        assertEquals("Skilled", duel.rank(4));
        assertTrue(duel.review(0).contains("Master"));
        assertThrows(UnsupportedOperationException.class, () -> duel.badges().set(3, 3));
    }

    @Test public void livePromptsDistinguishDrawingChargingAndFalling() {
        var held = new Motion(0, true, false, true, 0, 19, 0, 1, 12, 0);
        var full = new Motion(0, true, false, true, 0, 19, 0, 1, 20, 0);
        assertEquals(List.of(USE, FORWARD, SPRINT), SPEAR.next(held, 10, 0, 0, FULL).keys());
        assertEquals(List.of(ATTACK), SPEAR.next(READY, 10, 0, 0, FULL).keys());
        assertNotEquals(BOW.demo(40), BOW.next(held, 10, 0, 0, FULL));
        assertEquals(BOW.demo(40), BOW.next(full, 10, 0, 0, FULL));
        assertEquals(List.of(JUMP, USE), MACE.next(READY, 10, 0, 0, FULL).keys());
        var rise = new Motion(0, false, false, false, 0, 19, 70, 1, 0, 1);
        var fall = new Motion(1, false, false, false, 1.6, 19, 70, 1, 0, 1);
        assertEquals(List.of(SECOND), MACE.next(rise, 10, 0, 0, FULL).keys());
        assertEquals(List.of(ATTACK), MACE.next(fall, 10, 0, 0, FULL).keys());
    }

    @Test public void healthAndItemUseAffectCoachingAndReview() {
        assertEquals(List.of(FOURTH), DIAMOND.next(READY, 4, 0, 0, FULL).keys());
        assertEquals(List.of(THIRD), NETHERITE.next(READY, 4, 0, 0, FULL).keys());
        var crystal = new Motion(1, false, false, true, 0, 19, 75, 1, 0, 0);
        assertEquals(List.of(USE), CRYSTAL.next(crystal, 10, 0, 0, FULL).keys());
        assertEquals(List.of(ATTACK), CRYSTAL.next(crystal, 10, 1, 0, FULL).keys());
        assertEquals(List.of(USE), CRYSTAL.next(crystal, 10, 2, 0, FULL).keys());
        assertEquals(List.of(FIFTH), NETHERITE.next(READY, 4, 0, 0, new Supplies(true, false, true)).keys());
        assertEquals(List.of(ATTACK), DIAMOND.next(READY, 3, 0, 0, new Supplies(false, false, false)).keys());
        assertNotEquals(CRYSTAL.review(0, 0, 0, 0, 0), CRYSTAL.review(0, 0, 0, 1, 0));
        assertNotEquals(AXE.review(0, 0, 0, 0, 0), AXE.review(0, 10, 0, 0, 0));
        assertNotEquals(BOW.review(0, 0, 0, 0, 0), BOW.review(0, 0, 1, 0, 0));
    }

    @Test public void everyGuideCanBeCompletedWithItsDisplayedKeys() {
        for (var kit : DuelKit.values()) {
            var drill = new KitRehearsal(kit);
            for (int i = 0; i < 4; i++) {
                var cue = kit.demo(80 - i * 20);
                assertEquals(cue, kit.demo(61 - i * 20));
                if (kit == BOW && i == 2) {
                    drill.input(USE, false);
                } else {
                    var buttons = cue.alternatives() ? List.of(RIGHT) : cue.keys();
                    buttons.forEach(key -> drill.input(key, true));
                    if (!(kit == BOW && i == 1)) buttons.forEach(key -> drill.input(key, false));
                }
                assertEquals(kit.name, i + 1, drill.step());
            }
            assertTrue(drill.complete());
            drill.input(ATTACK, true);
            assertEquals(0, drill.corrections());
        }
    }

    @Test public void wrongKeysAndAutoRepeatDoNotAdvanceOrInflateCorrections() {
        var drill = new KitRehearsal(DIAMOND);
        drill.input(ATTACK, true);
        drill.input(ATTACK, true);
        drill.input(ATTACK, false);
        assertTrue(drill.wrong());
        assertEquals(1, drill.corrections());
        assertEquals(0, drill.step());
        drill.input(FIRST, true);
        drill.input(LEFT, true);
        assertFalse(drill.wrong());
        drill.input(USE, true);
        drill.input(ATTACK, true);
        assertFalse(drill.complete());
        drill.input(USE, false);
        drill.input(ATTACK, false);
        drill.input(ATTACK, true);
        assertTrue(drill.complete());
        assertEquals(2, drill.corrections());
    }
}
