package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Room;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.util.List;
import org.junit.jupiter.api.Test;

class MonsterPopulatorCoverageTest {

    @Test
    void groupCountAndTableRespectDepth() {
        assertEquals(4, MonsterPopulator.groupCount(1));
        assertEquals(11, MonsterPopulator.groupCount(8));
        assertFalse(MonsterPopulator.tableFor(1).isEmpty());
        assertFalse(MonsterPopulator.tableFor(5).isEmpty());
        assertFalse(MonsterPopulator.tableFor(8).isEmpty());
    }

    @Test
    void populateReturnsNoMonstersWithoutSpots() {
        Floor floor = new Floor(5, 5, 1, "Empty");
        MonsterPopulator populator = new MonsterPopulator();
        assertTrue(populator.populate(floor, new SplitMixRng(1L)).isEmpty());
    }

    @Test
    void populateCreatesDistinctMonstersAwayFromEntrance() {
        Floor floor = new Floor(12, 12, 1, "Populated");
        floor.fill(Terrain.WALL);
        floor.setEntrance(new Position(2, 2));
        Room ordinary = new Room(0, 7, 7, 3, 3);
        ordinary.setRole(Room.Role.ORDINARY);
        floor.addRoom(ordinary);
        for (Position p : ordinary.interior()) {
            floor.setTerrain(p, Terrain.FLOOR);
        }

        MonsterPopulator populator = new MonsterPopulator();
        List<Monster> monsters = populator.populate(floor, new SplitMixRng(42L));

        assertFalse(monsters.isEmpty());
        for (Monster monster : monsters) {
            assertTrue(monster.position().distanceTo(floor.entrance()) > MonsterPopulator.SAFE_RADIUS);
        }
    }
}
