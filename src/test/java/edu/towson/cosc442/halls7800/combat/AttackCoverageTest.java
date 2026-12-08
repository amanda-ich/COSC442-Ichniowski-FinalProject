package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import org.junit.jupiter.api.Test;

class AttackCoverageTest {

    @Test
    void basicProfileUsesPhysicalDamageAndCanAddAccuracy() {
        AttackProfile basic = AttackProfile.basic(7, 2, 6, 12, "strike");
        assertEquals(7, basic.accuracy());
        assertEquals(2, basic.minDamage());
        assertEquals(6, basic.maxDamage());
        assertEquals(DamageType.PHYSICAL, basic.damageType());
        assertEquals(12, basic.critPercent());
        assertNull(basic.onHitEffect());
        assertEquals("strike", basic.verb());

        AttackProfile adjusted = basic.withAccuracyBonus(-3);
        assertEquals(4, adjusted.accuracy());
        assertEquals(basic.minDamage(), adjusted.minDamage());
        assertEquals(basic.damageType(), adjusted.damageType());
    }

    @Test
    void attackProfileRejectsNegativeOrReversedDamageRanges() {
        assertThrows(IllegalArgumentException.class,
                () -> AttackProfile.basic(5, -1, 4, 10, "hit"));
        assertThrows(IllegalArgumentException.class,
                () -> AttackProfile.basic(5, 5, 4, 10, "hit"));
    }

    @Test
    void customProfilePreservesEffectFields() {
        AttackProfile profile = new AttackProfile(
                8, 1, 4, DamageType.FIRE, 20,
                EffectType.BURNING, 75, 3, 2, "burn");
        assertEquals(DamageType.FIRE, profile.damageType());
        assertEquals(EffectType.BURNING, profile.onHitEffect());
        assertEquals(75, profile.onHitPercent());
        assertEquals(3, profile.effectDuration());
        assertEquals(2, profile.effectMagnitude());
        assertEquals("burn", profile.verb());
    }

    @Test
    void missAndSuccessfulResultsHaveTheExpectedFields() {
        AttackResult miss = AttackResult.miss();
        assertFalse(miss.hit());
        assertFalse(miss.critical());
        assertEquals(0, miss.damage());
        assertEquals(0, miss.absorbed());
        assertFalse(miss.immune());
        assertFalse(miss.killed());
        assertNull(miss.inflicted());

        AttackResult inflicted = new AttackResult(true, true, 5, 2, false, true, EffectType.POISONED);
        assertTrue(inflicted.hit());
        assertTrue(inflicted.critical());
        assertEquals(5, inflicted.damage());
        assertEquals(2, inflicted.absorbed());
        assertFalse(inflicted.immune());
        assertTrue(inflicted.killed());
        assertEquals(EffectType.POISONED, inflicted.inflicted());
    }

    @Test
    void damageTypesDistinguishArmorReduction() {
        assertTrue(DamageType.PHYSICAL.reducedByArmor());
        assertFalse(DamageType.FIRE.reducedByArmor());
        assertFalse(DamageType.POISON.reducedByArmor());
        assertFalse(DamageType.ARCANE.reducedByArmor());
    }
}
