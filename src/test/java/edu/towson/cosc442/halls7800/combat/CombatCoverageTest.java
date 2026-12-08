package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CombatCoverageTest {

    @Test
    void rangedAttackRejectsCreatureWithoutRangedAttack() {
        GameSession game = new GameSession(3L,
                new FixedFloorSource().add("Test",
                        "########",
                        "#......#",
                        "#.@....#",
                        "########"),
                "Tester");

        assertThrows(IllegalArgumentException.class,
                () -> Combat.attack(game, game.player(), game.player(), true));
    }

    @Test
    void meleeMissAndHitUpdatePlayerAndMonsterState() {
        GameSession game = new GameSession(3L,
                new FixedFloorSource().add("Test",
                        "########",
                        "#......#",
                        "#.@....#",
                        "########"),
                "Tester");
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(3, 2), false);
        game.addMonster(rat);

        AttackProfile lowAccuracy = AttackProfile.basic(-100, 1, 1, 0, "hit");
        AttackResult miss = Combat.attackWith(game, game.player(), rat, lowAccuracy, false);
        assertFalse(rat.isAsleep());
        assertFalse(miss.hit());

        AttackProfile highAccuracy = AttackProfile.basic(100, 2, 2, 0, "hit");
        AttackResult hit = Combat.attackWith(game, game.player(), rat, highAccuracy, false);
        assertTrue(hit.hit());
        assertTrue(rat.hp() < rat.maxHp());
        assertTrue(rat.isAsleep() == false);
    }

    @Test
    void reportedMissAndHitDoNotThrow() {
        GameSession game = new GameSession(8L,
                new FixedFloorSource().add("Test",
                        "########",
                        "#......#",
                        "#.@....#",
                        "########"),
                "Tester");
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(3, 2), false);
        game.addMonster(rat);

        AttackResult miss = Combat.attackWith(game, game.player(), rat,
                AttackProfile.basic(-100, 1, 1, 0, "hit"), false);
        AttackResult hit = Combat.attackWith(game, game.player(), rat,
                AttackProfile.basic(100, 100, 100, 100, "crush"), false);

        assertFalse(miss.hit());
        assertTrue(hit.hit());
    }
}
