package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CombatResolverCoverageTest {

    @Test
    void hitChanceIsCappedAndBaseChanceIsPreserved() {
        assertEquals(95, CombatResolver.hitChance(100, 0));
        assertEquals(70, CombatResolver.hitChance(6, 6));
        assertEquals(5, CombatResolver.hitChance(-100, 100));
    }

    @Test
    void missReturnsWithoutChangingDefender() {
        Player attacker = new Player("Attacker", new Position(1, 1));
        Monster defender = new Monster(MonsterType.GIANT_RAT, new Position(2, 1), false);
        ScriptedRng rng = new ScriptedRng(99);

        AttackResult result = CombatResolver.resolve(
                attacker, defender, AttackProfile.basic(0, 1, 4, 0, "hit"), rng);

        assertFalse(result.hit());
        assertEquals(defender.maxHp(), defender.hp());
    }

    @Test
    void criticalIgnoresArmorAndDealsOneAndHalfTimesDamage() {
        Player attacker = new Player("Attacker", new Position(1, 1));
        Monster defender = new Monster(MonsterType.STACK_OVERFLOW_CONSTRUCT, new Position(2, 1), false);
        ScriptedRng rng = new ScriptedRng(0, 0, 0);

        AttackResult result = CombatResolver.resolve(
                attacker, defender, AttackProfile.basic(100, 4, 4, 100, "hit"), rng);

        assertTrue(result.hit());
        assertTrue(result.critical());
        assertEquals(6, result.damage());
    }

    @Test
    void sleepingDefenderIsAlwaysHitAndCriticallyHit() {
        Player attacker = new Player("Attacker", new Position(1, 1));
        Monster defender = new Monster(MonsterType.GIANT_RAT, new Position(2, 1), true);
        ScriptedRng rng = new ScriptedRng(0);

        AttackResult result = CombatResolver.resolve(
                attacker, defender, AttackProfile.basic(-100, 2, 2, 0, "hit"), rng);

        assertTrue(result.hit());
        assertTrue(result.critical());
        assertEquals(3, result.damage());
    }

    @Test
    void immunityTakesNoDamageAndNoEffect() {
        Player attacker = new Player("Attacker", new Position(1, 1));
        Monster defender = new Monster(MonsterType.FIREWALL_ELEMENTAL, new Position(2, 1), false);
        ScriptedRng rng = new ScriptedRng(0, 0, 0);
        AttackProfile fire = new AttackProfile(
                100, 4, 4, DamageType.FIRE, 0,
                EffectType.BURNING, 100, 3, 2, "burn");

        AttackResult result = CombatResolver.resolve(attacker, defender, fire, rng);

        assertTrue(result.hit());
        assertTrue(result.immune());
        assertEquals(0, result.damage());
        assertEquals(defender.maxHp(), defender.hp());
    }

    @Test
    void shieldAbsorbsDamageAndReportsAbsorbedAmount() {
        Player attacker = new Player("Attacker", new Position(1, 1));
        Monster defender = new Monster(MonsterType.GIANT_RAT, new Position(2, 1), false);
        defender.applyEffect(EffectType.SHIELDED, 5, 3);
        ScriptedRng rng = new ScriptedRng(0, 0, 0, 1);

        AttackResult result = CombatResolver.resolve(
                attacker, defender, AttackProfile.basic(100, 4, 4, 0, "hit"), rng);

        assertTrue(result.hit());
        assertEquals(1, result.damage());
        assertEquals(3, result.absorbed());
    }

    @Test
    void onHitEffectIsInflictedOnlyWhenRollSucceedsAndTargetSurvives() {
        Player attacker = new Player("Attacker", new Position(1, 1));
        Monster defender = new Monster(MonsterType.GIANT_RAT, new Position(2, 1), false);
        ScriptedRng rng = new ScriptedRng(0, 0, 0, 1, 99);
        AttackProfile poison = new AttackProfile(
                100, 4, 4, DamageType.POISON, 0,
                EffectType.POISONED, 100, 3, 1, "poison");

        AttackResult result = CombatResolver.resolve(attacker, defender, poison, rng);

        assertTrue(result.hit());
        assertEquals(EffectType.POISONED, result.inflicted());
        assertTrue(defender.effects().has(EffectType.POISONED));
    }
}
