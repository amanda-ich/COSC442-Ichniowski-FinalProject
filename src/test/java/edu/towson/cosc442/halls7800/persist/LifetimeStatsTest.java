package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import org.junit.jupiter.api.Test;

class LifetimeStatsTest {

    private GameSession newGame() {
        return new GameSession(1L,
                new FixedFloorSource().add("Test", "#####", "#@..#", "#####"),
                "Tester", Difficulty.UNDERGRADUATE);
    }

    @Test
    void tutorialRunsAreNotRecorded() {
        LifetimeStats stats = new LifetimeStats();
        stats.record(GameFactory.newTutorial("Tester"), 999);
        assertEquals(0, stats.runs());
        assertEquals(0, stats.winPercent());
        assertEquals(0, stats.averageTurns());
        assertNull(stats.mostCommonCause());
    }

    @Test
    void victoryAndDeathTotalsAreAccumulated() {
        LifetimeStats stats = new LifetimeStats();
        GameSession win = newGame();
        win.endGame(GamePhase.VICTORY, "Victory");
        win.stats().recordPotion();
        win.stats().recordPotion();
        win.stats().recordScroll();
        win.stats().recordBoss();
        win.stats().addGoldCollected(25);
        win.stats().recordKill(edu.towson.cosc442.halls7800.entity.MonsterType.GIANT_RAT);
        stats.record(win, 500);

        GameSession death = newGame();
        death.playerKilled("slain by test");
        stats.record(death, 100);

        assertEquals(2, stats.runs());
        assertEquals(1, stats.wins());
        assertEquals(1, stats.deaths());
        assertEquals(50, stats.winPercent());
        assertEquals(25, stats.goldCollected());
        assertEquals(1, stats.totalKills());
        assertEquals(1, stats.bossesDefeated());
        assertEquals(2, stats.potionsDrunk());
        assertEquals(1, stats.scrollsRead());
        assertEquals(500, stats.bestScore());
        assertEquals("slain by test", stats.mostCommonCause());
        assertEquals(2, stats.runsByDifficulty().get(Difficulty.UNDERGRADUATE));
    }

    @Test
    void mostCommonCauseUsesCountsAndUnknownCauseFallback() {
        LifetimeStats stats = new LifetimeStats();
        GameSession first = newGame();
        first.playerKilled("trap");
        stats.record(first, 10);
        GameSession second = newGame();
        second.playerKilled("trap");
        stats.record(second, 20);
        GameSession unknown = newGame();
        unknown.endGame(GamePhase.DEAD, "Unknown");
        stats.record(unknown, 5);

        assertEquals(3, stats.deaths());
        assertEquals("trap", stats.mostCommonCause());
    }

    @Test
    void textRoundTripAndMalformedLinesAreHandled() {
        LifetimeStats original = new LifetimeStats();
        GameSession game = newGame();
        game.endGame(GamePhase.VICTORY, "Victory");
        original.record(game, 321);

        LifetimeStats restored = LifetimeStats.parse(original.toText()
                + "runs=bad\n"
                + "unknown=value\n"
                + "cause:frog=2\n"
                + "difficulty:NOT_A_DIFFICULTY=4\n"
                + "malformed-line\n");

        assertEquals(original.runs(), restored.runs());
        assertEquals(original.wins(), restored.wins());
        assertEquals(original.bestScore(), restored.bestScore());
        assertEquals(2, restored.causesOfDeath().get("frog"));
        assertTrue(original.toText().contains("runs=1"));
        assertTrue(restored.runsByDifficulty().containsKey(Difficulty.UNDERGRADUATE));
    }

    @Test
    void returnedMapsAreReadOnly() {
        LifetimeStats stats = new LifetimeStats();
        org.junit.jupiter.api.Assertions.assertThrows(UnsupportedOperationException.class,
                () -> stats.causesOfDeath().clear());
        org.junit.jupiter.api.Assertions.assertThrows(UnsupportedOperationException.class,
                () -> stats.runsByDifficulty().clear());
    }
}
