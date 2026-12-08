package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.combat.DamageType;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class MonsterCoverageTest {

    @Test
    void constructorTracksTypeStateAndStartingSleep() {
        Monster sleeping = new Monster(MonsterType.ROOTKIT_LURKER,
                new Position(3, 4), false);
        assertTrue(sleeping.isAsleep());
        assertEquals(Monster.State.SLEEPING, sleeping.state());
        assertEquals(MonsterType.ROOTKIT_LURKER, sleeping.type());
        assertTrue(sleeping.isBoss() == false);

        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(1, 1), true);
        assertTrue(rat.isAsleep());
        rat.alert();
        assertEquals(Monster.State.HUNTING, rat.state());
        rat.setState(Monster.State.WANDERING);
        assertEquals(Monster.State.WANDERING, rat.state());
    }

    @Test
    void alertOnlyChangesSleepingOrWanderingAndStateNullIsRejected() {
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(1, 1), false);
        rat.alert();
        assertEquals(Monster.State.HUNTING, rat.state());
        rat.alert();
        assertEquals(Monster.State.HUNTING, rat.state());
        assertThrows(NullPointerException.class, () -> rat.setState(null));
    }

    @Test
    void fearGoldGenerationAndBossPhaseStateAreTracked() {
        Monster monster = new Monster(MonsterType.GIANT_RAT, new Position(2, 2), false);
        monster.frighten(5);
        assertEquals(Monster.State.FLEEING, monster.state());
        assertEquals(5, monster.fearTurns());
        monster.countDownFear();
        assertEquals(4, monster.fearTurns());
        monster.countDownFear();

        monster.setStolenGold(12);
        assertEquals(12, monster.stolenGold());
        monster.setGeneration(2);
        monster.incrementGeneration();
        assertEquals(3, monster.generation());
        monster.advanceBossPhase();
        assertEquals(1, monster.bossPhase());
        monster.countFleeingTurn();
        assertEquals(1, monster.turnsFleeing());
    }

    @Test
    void fearCanBeStrengthenedAndDoesNotShrink() {
        Monster monster = new Monster(MonsterType.GIANT_RAT, new Position(2, 2), false);
        monster.frighten(2);
        monster.frighten(5);
        assertEquals(5, monster.fearTurns());
        monster.frighten(1);
        assertEquals(5, monster.fearTurns());
    }

    @Test
    void immunityAttacksAndBossDetectionUseMonsterType() {
        Monster fire = new Monster(MonsterType.FIREWALL_ELEMENTAL,
                new Position(1, 1), false);
        assertTrue(fire.isImmuneTo(DamageType.FIRE));
        assertTrue(fire.isImmuneTo(DamageType.POISON));
        assertTrue(fire.rangedAttack() == null);
        assertTrue(fire.meleeAttack().verb().length() > 0);

        Monster poison = new Monster(MonsterType.MEMORY_LEAK_OOZE,
                new Position(1, 1), false);
        assertTrue(poison.isImmuneTo(DamageType.POISON));

        Monster boss = new Monster(MonsterType.HOLLOW_REGISTRAR,
                new Position(1, 1), false);
        assertTrue(boss.isBoss());
    }

    @Test
    void lastKnownAndWanderPositionsCanBeSetAndCleared() {
        Monster monster = new Monster(MonsterType.GIANT_RAT, new Position(2, 2), false);
        assertNull(monster.lastKnownPlayerPosition());
        assertNull(monster.wanderTarget());
        monster.setLastKnownPlayerPosition(new Position(5, 5));
        monster.setWanderTarget(new Position(4, 4));
        assertEquals(new Position(5, 5), monster.lastKnownPlayerPosition());
        assertEquals(new Position(4, 4), monster.wanderTarget());
        monster.setLastKnownPlayerPosition(null);
        monster.setWanderTarget(null);
        assertNull(monster.lastKnownPlayerPosition());
        assertNull(monster.wanderTarget());
    }
}
