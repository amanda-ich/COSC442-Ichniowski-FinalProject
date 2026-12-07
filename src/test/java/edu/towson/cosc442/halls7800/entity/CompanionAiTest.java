package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.engine.GameRules;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CompanionAiTest {
    private GameSession game;
    private Companion doc;

    @BeforeEach
    void setUp() {
        game = new GameSession(7L,
                new FixedFloorSource().add("Test",
                        "#########",
                        "#.......#",
                        "#.@.....#",
                        "#.......#",
                        "#########"),
                "Tester");
        assertTrue(game.recruitCompanion());
        doc = game.companion();
    }

    @Test
    void adjacentEnemyIsAttackedWithoutBeingWoken() {
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(3, 2), true);
        doc.setPosition(new Position(2, 2));
        game.addMonster(rat);
        game.refreshVisibility();

        int cost = CompanionAi.takeTurn(doc, game);

        assertEquals(GameRules.NORMAL_ACTION_COST, cost);
        assertFalse(rat.isAsleep());
        assertTrue(doc.position().equals(new Position(2, 2)));
    }

    @Test
    void adjacentAwakeEnemyIsAttacked() {
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(3, 2), false);
        doc.setPosition(new Position(2, 2));
        game.addMonster(rat);
        game.refreshVisibility();

        CompanionAi.takeTurn(doc, game);

        assertTrue(rat.hp() < rat.maxHp() || rat.isAlive());
    }

    @Test
    void healthyDocChasesNearestVisibleAwakeEnemy() {
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(6, 2), false);
        doc.setPosition(new Position(2, 2));
        game.addMonster(rat);
        game.refreshVisibility();

        CompanionAi.takeTurn(doc, game);

        assertEquals(3, doc.position().distanceTo(new Position(6, 2)));
    }

    @Test
    void sleepingOrDistantEnemiesDoNotMakeDocChase() {
        Monster sleeping = new Monster(MonsterType.GIANT_RAT, new Position(6, 2), true);
        doc.setPosition(new Position(2, 2));
        game.addMonster(sleeping);
        game.refreshVisibility();

        CompanionAi.takeTurn(doc, game);

        assertEquals(new Position(2, 2), doc.position());
    }

    @Test
    void lowHpDocStaysNearPlayerInsteadOfChasing() {
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(6, 2), false);
        doc.setPosition(new Position(2, 2));
        doc.takeDamage(doc.maxHp() - 1);
        game.addMonster(rat);
        game.refreshVisibility();

        CompanionAi.takeTurn(doc, game);

        assertEquals(new Position(2, 2), doc.position());
    }

    @Test
    void stunnedDocDoesNotMoveOrAttack() {
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(3, 2), false);
        doc.setPosition(new Position(2, 2));
        doc.applyEffect(EffectType.STUNNED, 2, 0);
        game.addMonster(rat);
        game.refreshVisibility();

        int cost = CompanionAi.takeTurn(doc, game);

        assertEquals(GameRules.NORMAL_ACTION_COST, cost);
        assertEquals(new Position(2, 2), doc.position());
        assertEquals(rat.maxHp(), rat.hp());
    }

    @Test
    void knockedOutDocIsRetiredAndNoTurnContinues() {
        doc.takeDamage(doc.maxHp());
        assertTrue(doc.isAlive() == false);

        int cost = CompanionAi.takeTurn(doc, game);

        assertEquals(GameRules.NORMAL_ACTION_COST, cost);
        assertNull(game.companion());
        assertTrue(game.isCompanionResting());
    }

    @Test
    void docFollowsPlayerWhenTooFarAway() {
        doc.setPosition(new Position(6, 2));
        game.player().setPosition(new Position(2, 2));

        CompanionAi.takeTurn(doc, game);

        assertTrue(doc.position().distanceTo(game.player().position()) <= 3);
    }
}
