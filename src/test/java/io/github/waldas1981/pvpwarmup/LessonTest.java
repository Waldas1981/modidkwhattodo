package io.github.waldas1981.pvpwarmup;

import java.util.List;

import org.junit.Test;

import static io.github.waldas1981.pvpwarmup.Lesson.*;
import static io.github.waldas1981.pvpwarmup.Lesson.Key.*;
import static org.junit.Assert.*;

public class LessonTest {
    private static final Motion READY = new Motion(0, false, false, true, 0, -7, 85, 1, 0, 0);

    @Test public void demoShowsFourStagesBeforeRepeatingLive() {
        for (Lesson lane : Lesson.values()) {
            assertSame(lane, at(lane.lane()));
            assertEquals(List.of(FIRST), lane.demo(80).keys());
            assertEquals(lane.demo(80), lane.demo(61));
            assertNotEquals(lane.demo(61), lane.demo(60));
            assertNotEquals(lane.demo(41), lane.demo(40));
            assertNotEquals(lane.demo(21), lane.demo(20));
            assertFalse(lane.demo(1).keys().isEmpty());
        }
    }

    @Test public void jabAndChargeTeachDifferentButtons() {
        assertEquals(List.of(ATTACK), JAB.next(READY).keys());
        assertEquals(List.of(USE), CHARGE.next(READY).keys());
        assertEquals(List.of(USE), CHARGE.next(new Motion(0, true, false, true, 0, -7, 0, 1, 11, 0)).keys());
        assertEquals(List.of(USE, FORWARD, SPRINT),
            CHARGE.next(new Motion(0, true, false, true, 0, -7, 0, 1, 12, 0)).keys());
        assertEquals(List.of(USE, FORWARD),
            CHARGE.next(new Motion(0, true, true, true, 0, -7, 0, 1, 14, 0)).keys());
    }

    @Test public void cooldownAndRangeGiveActionableCorrections() {
        var charging = new Motion(0, false, false, true, 0, -7, 0, 0.95f, 0, 0);
        assertTrue(TEMPO.next(charging).alternatives());
        assertFalse(JAB.next(charging).keys().contains(ATTACK));
        assertEquals(List.of(BACK), JAB.next(new Motion(0, false, false, true, 0, -8.01, 0, 1, 0, 0)).keys());
        assertEquals(List.of(FORWARD), JAB.next(new Motion(0, false, false, true, 0, -6, 0, 1, 0, 0)).keys());
        assertEquals(List.of(FIRST), JAB.next(new Motion(3, false, false, true, 0, -7, 0, 1, 0, 0)).keys());
    }

    @Test public void aWindLaunchNeedsTheSwapAndFallBeforeAttack() {
        assertEquals(List.of(JUMP, USE), WIND.next(READY).keys());
        assertEquals(List.of(SECOND), WIND.next(new Motion(0, false, false, false, 0, -7, 75, 1, 0, 1)).keys());
        assertTrue(WIND.next(new Motion(1, false, false, false, 1.5, -7, 60, 1, 0, 1)).keys().isEmpty());
        assertEquals(List.of(ATTACK), WIND.next(new Motion(1, false, false, false, 1.6, -7, 60, 1, 0, 1)).keys());
        assertEquals(List.of(FORWARD), DROP.next(READY).keys());
    }

    @Test public void chooseUnplayedThenLargestRelativeGapThenCircuit() {
        assertEquals(2, recommend(List.of(120, 0, 300, 0, 500)));
        assertEquals(1, recommend(List.of(180, 110, 260, 140, 220)));
        assertEquals(5, recommend(List.of(90, 110, 200, 140, 201)));
        assertEquals(6, recommend(List.of(90, 110, 200, 140, 200)));
        assertEquals("Unplayed", CHARGE.medal(0));
        assertEquals("Gold", CHARGE.medal(200));
        assertEquals("Silver", CHARGE.medal(201));
        assertEquals("Bronze", CHARGE.medal(301));
    }
}
