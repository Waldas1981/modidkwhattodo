package io.github.waldas1981.pvpwarmup;

import java.util.Properties;

import org.junit.Test;

import io.github.waldas1981.pvpwarmup.bot.BotPersonality;
import io.github.waldas1981.pvpwarmup.bot.BotSettings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The opponent's skill must come from honest, testable tuning tables. */
public class BotSettingsTest {
    @Test
    public void tierChoosesAutomaticDifficulty() {
        assertEquals(0, BotSettings.of(1, 1, -1, -1).difficulty());
        assertEquals(2, BotSettings.of(2, 1, -1, -1).difficulty());
        assertEquals(5, BotSettings.of(3, 1, -1, -1).difficulty());
    }

    @Test
    public void explicitDifficultyAndPersonalityWin() {
        var settings = BotSettings.of(1, 1, 3, 0);
        assertEquals(3, settings.difficulty());
        assertEquals(BotPersonality.RUSHER, settings.personality());
        assertFalse(settings.ranged());
    }

    @Test
    public void kitChoosesFittingPersonalities() {
        assertTrue(BotSettings.of(1, 6, -1, -1).ranged());
        assertEquals(BotPersonality.AXE, BotSettings.of(1, 5, -1, -1).personality());
        assertEquals(BotPersonality.CRYSTAL, BotSettings.of(1, 4, -1, -1).personality());
        assertEquals(BotPersonality.ADAPTIVE, BotSettings.of(1, 8, -1, -1).personality());
    }

    @Test
    public void harderDifficultiesAreFasterAndCleaner() {
        for (int difficulty = 1; difficulty <= 5; difficulty++) {
            var easier = BotSettings.of(1, 1, difficulty - 1, -1);
            var harder = BotSettings.of(1, 1, difficulty, -1);
            assertTrue(harder.speed() > easier.speed());
            assertTrue(harder.missChance() < easier.missChance());
            assertTrue(harder.reactionTicks() < easier.reactionTicks());
            assertTrue(harder.aimErrorDeg() < easier.aimErrorDeg());
            assertTrue(harder.attackThreshold() >= easier.attackThreshold());
        }
        assertTrue(BotSettings.of(1, 1, 5, -1).crits());
        assertFalse(BotSettings.of(1, 1, 0, -1).crits());
    }

    @Test
    public void spearOutReachesSword() {
        assertTrue(BotSettings.of(1, 2, -1, -1).reach() > BotSettings.of(1, 1, -1, -1).reach());
    }

    @Test
    public void identitiesClampInsteadOfCrashing() {
        assertEquals(6, BotSettings.of(1, 1, 99, -1).difficulty());
        assertEquals(BotPersonality.ADAPTIVE, BotSettings.of(1, 1, -1, 99).personality());
        assertEquals(0, BotSettings.of(0, 1, -1, -1).difficulty());
    }

    @Test
    public void personalitiesChangeTactics() {
        var defensive = BotSettings.of(1, 1, -1, 1);
        assertTrue(defensive.retreat());
        assertFalse(defensive.sprintOnHit());
        assertFalse(BotSettings.of(1, 1, -1, 2).sprintOnHit());
        assertTrue(BotSettings.of(1, 6, -1, 7).ranged());
        assertTrue(BotSettings.of(1, 1, -1, 8).blockChance() > BotSettings.of(1, 1, -1, 0).blockChance());
    }

    @Test
    public void customDifficultyReadsOverrides() {
        var overrides = new Properties();
        overrides.setProperty("speed", "0.31");
        overrides.setProperty("accuracy", "1.0");
        overrides.setProperty("reaction", "2");
        var custom = BotSettings.custom(BotPersonality.SWORD, 1, overrides);
        assertEquals(6, custom.difficulty());
        assertEquals(0.31, custom.speed(), 1e-9);
        assertTrue(custom.aimErrorDeg() <= 1.0f);
        assertEquals(2, custom.reactionTicks());

        var expert = BotSettings.custom(BotPersonality.SWORD, 1, new Properties());
        assertEquals(0.245, expert.speed(), 1e-9);

        var broken = new Properties();
        broken.setProperty("speed", "fast");
        assertEquals(0.245, BotSettings.custom(BotPersonality.SWORD, 1, broken).speed(), 1e-9);
    }

    @Test
    public void customSelectionAppliesTheProvidedProperties() {
        var overrides = new Properties();
        overrides.setProperty("speed", "0.33");
        overrides.setProperty("reaction", "5");
        // Difficulty 6 = Custom: individual overrides ride on the of() entry point the bot uses.
        var custom = BotSettings.of(1, 1, 6, -1, overrides);
        assertEquals(6, custom.difficulty());
        assertEquals(0.33, custom.speed(), 1e-9);
        assertEquals(5, custom.reactionTicks());
        // Without properties the same selection falls back to Expert defaults.
        assertEquals(0.245, BotSettings.of(1, 1, 6, -1).speed(), 1e-9);
        // Auto difficulty never consults the overrides.
        assertEquals(0.165, BotSettings.of(1, 1, -1, -1, overrides).speed(), 1e-9);
    }
}
