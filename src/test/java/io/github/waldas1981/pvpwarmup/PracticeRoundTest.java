package io.github.waldas1981.pvpwarmup;

import java.util.Random;

import org.junit.Test;

import static io.github.waldas1981.pvpwarmup.PracticeRound.*;
import static org.junit.Assert.*;

public class PracticeRoundTest {
    private final PracticeRound flick = new PracticeRound(Mode.FLICK, new Random(42));
    private final PracticeRound tempo = new PracticeRound(Mode.TEMPO, new Random(42));

    @Test
    public void countdownAndDeadlineDoNotCount() {
        for (var round : new PracticeRound[]{flick, tempo}) {
            var target = round.showTarget(0, 320, 240);
            round.click(-1, target.x(), target.y());
            round.click(DURATION, target.x(), target.y());
            assertNull(round.feedback());
            assertEquals(0, round.score().accuracy());
            assertEquals(-1, round.score().averageMs());
        }
    }

    @Test
    public void onlyVisiblePixelsScoreAndOneSquareCannotScoreTwice() {
        var target = flick.showTarget(0, 320, 240);
        flick.click(120, target.x() + target.size(), target.y());
        flick.click(160, target.x(), target.y() - 0.01);
        flick.click(200, target.x(), target.y());
        flick.click(201, target.x(), target.y());
        assertEquals(new Score(1, 3, 1, 200), flick.score());
        assertEquals(33, flick.score().accuracy());

        var next = flick.showTarget(210, 320, 240);
        assertFalse(next.contains(target.x(), target.y()));
        flick.click(480, next.x() + next.size() - 0.1, next.y());
        assertEquals(new Score(2, 4, 2, 240), flick.score());
    }

    @Test
    public void missedFlickBreaksStreakButDoesNotRestartAcquisitionTime() {
        for (int i = 1; i <= 3; i++) {
            var target = flick.showTarget(i * 500 - 100, 640, 360);
            if (i == 3) {
                flick.click(1400, 0, 0);
            }
            flick.click(i * 500, target.x(), target.y());
        }
        assertEquals(new Score(3, 4, 2, 500), flick.score());
    }

    @Test
    public void strafeStaysInsideTheRangeAndScoresWhatWasDisplayed() {
        var strafe = new PracticeRound(Mode.STRAFE, new Random(7));
        var start = strafe.showTarget(0, 320, 240);
        assertNotEquals(start.x(), strafe.showTarget(300, 320, 240).x());
        for (int time = 400; time < DURATION; time += 175) {
            int width = time % 2 == 0 ? 320 : 1920;
            int height = time % 2 == 0 ? 240 : 1080;
            var target = strafe.showTarget(time, width, height);
            assertTrue(target.x() >= 0 && target.x() + target.size() <= width);
            assertTrue(target.y() >= 40 && target.y() + target.size() <= height - 40);
            strafe.click(time + 30, target.x(), target.y());
            assertTrue(strafe.feedback().hit());
        }
        assertEquals(100, strafe.score().accuracy());
    }

    @Test
    public void tempoUsesBothWindowEdgesAndKeepsSignedFeedback() {
        tempo.click(beatTime(0) - WINDOW, 0, 0);
        assertTrue(tempo.feedback().hit());
        assertEquals(-WINDOW, tempo.feedback().millis());
        tempo.click(beatTime(1) + WINDOW, 0, 0);
        assertTrue(tempo.feedback().hit());
        tempo.click(beatTime(2) + WINDOW + 1, 0, 0);
        assertFalse(tempo.feedback().hit());
        assertEquals(WINDOW + 1, tempo.feedback().millis());
        assertEquals(2, tempo.score().hits());
    }

    @Test
    public void repeatedClicksCannotRepairAMissAndSkippedBeatsBreakStreaks() {
        tempo.click(beatTime(0) - 100, 0, 0);
        tempo.click(beatTime(0), 0, 0);
        tempo.click(beatTime(1), 0, 0);
        tempo.click(beatTime(1) + 1, 0, 0);
        tempo.click(beatTime(3) + 50, 0, 0);
        assertEquals(new Score(2, 32, 1, 50), tempo.score());
        assertEquals(6, tempo.score().accuracy());
    }

    @Test
    public void everyBeatCanBeHitExactlyOnce() {
        for (int i = 0; i < BEATS; i++) {
            tempo.click(beatTime(i), 0, 0);
        }
        assertEquals(new Score(BEATS, BEATS, BEATS, 0), tempo.score());
        assertEquals(100, tempo.score().accuracy());
    }
}
