package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.combat.AttackProfile;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CompanionTest {

    @Test
    void constructorAndLevelSyncApplyScaling() {
        Companion doc = new Companion(new Position(3, 4));
        assertEquals(Companion.NAME, doc.name());
        assertEquals(new Position(3, 4), doc.position());
        assertEquals(Companion.BASE_HP, doc.maxHp());
        assertEquals(1, doc.level());
        assertEquals(6, doc.accuracy());

        AttackProfile levelOne = doc.meleeAttack();
        assertEquals(6, levelOne.accuracy());
        assertEquals(2, levelOne.minDamage());
        assertEquals(5, levelOne.maxDamage());
        assertEquals("bite", levelOne.verb());

        doc.syncLevel(1);
        assertEquals(1, doc.level());
        assertEquals(Companion.BASE_HP, doc.maxHp());

        doc.syncLevel(4);
        assertEquals(4, doc.level());
        assertEquals(Companion.BASE_HP + 9, doc.maxHp());
        assertEquals(Companion.BASE_HP + 9, doc.hp());
        assertEquals(8, doc.accuracy());
        assertEquals(3, doc.meleeAttack().minDamage());
        assertEquals(6, doc.meleeAttack().maxDamage());
    }

    @Test
    void regenerationAndKillsAreTracked() {
        Companion doc = new Companion(new Position(1, 1));
        doc.takeDamage(5);
        for (int i = 1; i < Companion.REGEN_INTERVAL; i++) {
            doc.regenerate();
            assertEquals(15, doc.hp());
        }
        doc.regenerate();
        assertEquals(16, doc.hp());

        assertEquals(0, doc.kills());
        doc.recordKill();
        doc.recordKill();
        assertEquals(2, doc.kills());
        assertEquals(Companion.NAME, doc.subject());
        assertEquals(Companion.NAME, doc.object());
    }
}
