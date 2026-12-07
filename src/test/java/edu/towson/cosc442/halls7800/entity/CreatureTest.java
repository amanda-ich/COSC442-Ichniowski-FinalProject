package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.combat.AttackProfile;
import edu.towson.cosc442.halls7800.combat.DamageType;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.engine.GameRules;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CreatureTest {

    private static class TestCreature extends Creature {
        private final boolean fireImmune;

        TestCreature(String name, Position position, int maxHp) {
            this(name, position, maxHp, false);
        }

        TestCreature(String name, Position position, int maxHp, boolean fireImmune) {
            super(name, position, maxHp);
            this.fireImmune = fireImmune;
        }

        @Override
        public AttackProfile meleeAttack() {
            return AttackProfile.basic(accuracy(), 1, 3, 5, "hit");
        }

        @Override
        public boolean isImmuneTo(DamageType type) {
            return type == DamageType.FIRE && fireImmune;
        }

        @Override
        protected int act(GameSession session) {
            return 1;
        }
    }

    @Test
    void constructorAndBasicStatsRejectInvalidValues() {
        TestCreature creature = new TestCreature("tester", new Position(1, 2), 10);
        assertEquals("tester", creature.name());
        assertEquals(new Position(1, 2), creature.position());
        assertEquals(10, creature.hp());
        assertEquals(10, creature.maxHp());
        assertTrue(creature.isAlive());
        assertTrue(creature.isActive());
        assertThrows(NullPointerException.class,
                () -> new TestCreature(null, new Position(1, 1), 10));
        assertThrows(NullPointerException.class,
                () -> new TestCreature("x", null, 10));
        assertThrows(IllegalArgumentException.class,
                () -> new TestCreature("x", new Position(1, 1), 0));
        assertThrows(IllegalArgumentException.class, () -> creature.setMaxHp(0));
        assertThrows(IllegalArgumentException.class, () -> creature.setBaseActionCost(0));
    }

    @Test
    void damageAndHealingStayWithinHpBounds() {
        TestCreature creature = new TestCreature("rat", new Position(1, 1), 10);
        assertEquals(4, creature.takeDamage(4));
        assertEquals(6, creature.hp());
        assertEquals(0, creature.takeDamage(-5));
        assertEquals(6, creature.hp());
        assertEquals(4, creature.heal(4));
        assertEquals(10, creature.hp());
        assertEquals(0, creature.heal(5));

        creature.takeDamage(10);
        assertFalse(creature.isAlive());
        assertFalse(creature.isActive());
    }

    @Test
    void setMaxHpKeepsCurrentHpAtOrBelowTheNewMaximum() {
        TestCreature creature = new TestCreature("rat", new Position(1, 1), 10);
        creature.takeDamage(7);
        creature.setMaxHp(5);
        assertEquals(5, creature.maxHp());
        assertEquals(3, creature.hp());
    }

    @Test
    void combatRatingsAndEvasionRespectEffects() {
        TestCreature creature = new TestCreature("rat", new Position(1, 1), 10);
        creature.setBaseAccuracy(7);
        creature.setBaseEvasion(4);
        creature.setBaseArmor(2);
        assertEquals(7, creature.accuracy());
        assertEquals(4, creature.evasion());
        assertEquals(2, creature.armor());
        assertEquals(GameRules.NORMAL_ACTION_COST, creature.actionCost());

        creature.applyEffect(EffectType.STUNNED, 2, 0);
        assertEquals(0, creature.evasion());
        assertTrue(creature.isHelpless());
    }

    @Test
    void immunityResistsOnlyMatchingEffects() {
        TestCreature immune = new TestCreature("elemental", new Position(1, 1), 10, true);
        assertEquals(edu.towson.cosc442.halls7800.effect.EffectManager.Outcome.RESISTED,
                immune.applyEffect(EffectType.BURNING, 3, 2));
        assertTrue(immune.applyEffect(EffectType.POISONED, 3, 2)
                != edu.towson.cosc442.halls7800.effect.EffectManager.Outcome.RESISTED);
    }

    @Test
    void sentenceGrammarAndToStringCoverSubjectVerbBranches() {
        TestCreature creature = new TestCreature("giant rat", new Position(2, 4), 10);
        assertEquals("The giant rat", creature.subject());
        assertEquals("the giant rat", creature.object());
        assertEquals("hits", creature.verb("hit"));
        assertEquals("is", creature.verb("are"));
        assertEquals("has", creature.verb("have"));
        assertEquals("pushes", creature.verb("push"));
        assertEquals("giant rat@(2,4) 10/10", creature.toString());

        assertEquals("You", new Player("Tester", new Position(1, 1)).subject());
    }
}
