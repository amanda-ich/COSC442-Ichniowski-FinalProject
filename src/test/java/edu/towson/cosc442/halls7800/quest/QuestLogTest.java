package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.QuestItem;
import org.junit.jupiter.api.Test;

class QuestLogTest {

    @Test
    void newLogStartsWithEveryQuestNotStarted() {
        QuestLog log = new QuestLog();
        assertTrue(log.started().isEmpty());
        for (Quest.Id id : Quest.Id.values()) {
            assertEquals(Quest.State.NOT_STARTED, log.state(id));
        }
        assertEquals(0, log.mutantsKilled());
        assertEquals(0, log.vaultsUnlocked());
        assertFalse(log.mutantsReleased());
        assertFalse(log.tigerBlessingUsed());
    }

    @Test
    void mutationAndVaultCountersTrackOnlyRelevantEvents() {
        QuestLog log = new QuestLog();
        log.onMonsterKilled(MonsterType.GIANT_RAT);
        assertEquals(0, log.mutantsKilled());

        log.get(Quest.Id.MUTATION_TRIAL).start();
        log.onMonsterKilled(MonsterType.MUTANT);
        log.onMonsterKilled(MonsterType.MUTANT);
        assertEquals(2, log.mutantsKilled());
        log.onVaultUnlocked();
        log.onVaultUnlocked();
        assertEquals(2, log.vaultsUnlocked());

        log.markMutantsReleased();
        log.markTigerBlessingUsed();
        assertTrue(log.mutantsReleased());
        assertTrue(log.tigerBlessingUsed());
    }

    @Test
    void updateCountsQuestItemsAndVaultProgress() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Atrium", "#####", "#@..#", "#####")
                .add("Undercroft", "####", "#..#", "#.@#", "####");
        GameSession game = new GameSession(1L, source, "Tester", Difficulty.UNDERGRADUATE);
        game.player().inventory().add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1));
        game.player().inventory().add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1));

        game.quests().get(Quest.Id.LOST_REQUIREMENTS).start();
        game.quests().get(Quest.Id.SECURE_VAULTS).start();
        game.quests().onVaultUnlocked();
        game.quests().update(game);

        assertEquals(2, game.quests().get(Quest.Id.LOST_REQUIREMENTS).progress());
        assertEquals(1, game.quests().get(Quest.Id.SECURE_VAULTS).progress());
    }

    @Test
    void exploredFloorsRequireAtLeastSeventyPercentOfOpenTiles() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Atrium", "#####", "#@..#", "#####")
                .add("Undercroft", "#####", "#@..#", "#####")
                .add("Sanctum", "#####", "#<..#", "#####");
        GameSession game = new GameSession(2L, source, "Tester");

        game.changeFloor(1);
        game.visitedFloor(1).revealAll();
        assertEquals(1, QuestLog.exploredFloors(game));

        game.changeFloor(2);
        assertEquals(2, QuestLog.exploredFloors(game));

        assertThrows(NullPointerException.class, () -> QuestLog.exploredFloors(null));
    }
}
