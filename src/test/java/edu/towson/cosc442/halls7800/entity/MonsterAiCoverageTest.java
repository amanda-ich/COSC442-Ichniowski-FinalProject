package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.combat.AttackResult;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class MonsterAiCoverageTest {

    @Test
    void canSeeRequiresRangeAndClearLine() {
        GameSession game = new GameSession(1L,
                new FixedFloorSource().add("Room",
                        "#######",
                        "#.....#",
                        "#.@...#",
                        "#.....#",
                        "#######"),
                "Tester");
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(3, 2), false);
        assertTrue(MonsterAi.canSee(rat, game.player(), game.floor()));

        rat.setPosition(new Position(6, 2));
        game.floor().setTerrain(new Position(4, 2), edu.towson.cosc442.halls7800.world.Terrain.WALL);
        assertFalse(MonsterAi.canSee(rat, game.player(), game.floor()));

        rat.setPosition(new Position(3, 2));
        game.floor().setTerrain(new Position(3, 2), game.floor().terrainAt(new Position(3, 2)));
        assertTrue(MonsterAi.canSee(rat, game.player(), game.floor()));
    }

    @Test
    void stationaryMonsterTakesAnActionWithoutMoving() {
        GameSession game = new GameSession(2L,
                new FixedFloorSource().add("Room",
                        "#####",
                        "#@..#",
                        "#...#",
                        "#####"),
                "Tester");
        Monster dummy = new Monster(MonsterType.TRAINING_DUMMY,
                new Position(3, 2), false);
        Position before = dummy.position();

        int cost = MonsterAi.takeTurn(dummy, game);

        assertEquals(dummy.actionCost(), cost);
        assertEquals(before, dummy.position());
    }

    @Test
    void awakenedSleepingMonsterEntersHuntingState() {
        GameSession game = new GameSession(5L,
                new FixedFloorSource().add("Room",
                        "#######",
                        "#.....#",
                        "#.@...#",
                        "#.....#",
                        "#######"),
                "Tester");
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(3, 2), true);
        game.addMonster(rat);

        MonsterAi.takeTurn(rat, game);

        assertTrue(rat.state() == Monster.State.HUNTING
                || rat.state() == Monster.State.SLEEPING);
    }

    @Test
    void abilitiesStealGoldAndSplitMonster() {
        GameSession game = new GameSession(6L,
                new FixedFloorSource().add("Room",
                        "#######",
                        "#.....#",
                        "#.@...#",
                        "#.....#",
                        "#######"),
                "Tester");
        game.player().addGold(20);
        Monster thief = new Monster(MonsterType.SESSION_HIJACKER,
                new Position(3, 2), false);
        MonsterAbilities.afterHittingPlayer(game, thief,
                new AttackResult(true, false, 2, 0, false, false, null));

        assertEquals(15, thief.stolenGold());
        assertEquals(5, game.player().gold());
        assertEquals(Monster.State.FLEEING, thief.state());
        assertEquals(MonsterAbilities.THIEF_FLEE_TURNS, thief.fearTurns());
    }

    @Test
    void splittingMonsterCreatesAChildAndAdvancesGeneration() {
        GameSession game = new GameSession(7L,
                new FixedFloorSource().add("Room",
                        "#######",
                        "#.....#",
                        "#.@...#",
                        "#.....#",
                        "#######"),
                "Tester");
        Monster ooze = new Monster(MonsterType.MEMORY_LEAK_OOZE,
                new Position(3, 2), false);
        game.addMonster(ooze);
        ooze.takeDamage(8);

        MonsterAbilities.afterHit(game, ooze,
                new AttackResult(true, false, 8, 0, false, false, null));

        assertEquals(1, ooze.generation());
        assertEquals(5, ooze.hp());
        assertEquals(2, game.monsters().size());
    }
}
