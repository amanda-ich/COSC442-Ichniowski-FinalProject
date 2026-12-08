package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.engine.GameRules;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class NpcCoverageTest {

    @Test
    void roleMetadataAndPositionAreExposed() {
        Npc archivist = new Npc(Npc.Role.ARCHIVIST, new Position(2, 3));
        assertEquals(Npc.Role.ARCHIVIST, archivist.role());
        assertEquals("Archivist Dehlinger", archivist.name());
        assertEquals(new Position(2, 3), archivist.position());
        assertEquals("Archivist Dehlinger", archivist.subject());
        assertEquals("Archivist Dehlinger", archivist.object());
        assertNull(archivist.text());
    }

    @Test
    void objectFixturesAndSignTextUseFixtureGrammar() {
        Npc statue = new Npc(Npc.Role.TIGER_STATUE, new Position(1, 1));
        assertEquals("The tiger statue", statue.subject());
        assertEquals("the tiger statue", statue.object());
        assertFalse(statue.role().isPerson());

        Npc sign = new Npc(Npc.Role.SIGN, new Position(4, 5), "Read this.");
        assertEquals("Read this.", sign.text());
        assertEquals(GameRules.NORMAL_ACTION_COST, sign.act(null));
        assertEquals(0, sign.takeDamage(100));
    }

    @Test
    void meleeAttackAndConstructorValidation() {
        Npc npc = new Npc(Npc.Role.ZOMBIE_KID, new Position(1, 1));
        assertEquals("gesture at", npc.meleeAttack().verb());
        assertEquals(0, npc.meleeAttack().minDamage());
        assertThrows(NullPointerException.class,
                () -> new Npc(null, new Position(1, 1)));
    }
}
