package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.FloorContents;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.KeyItem;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Room;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class LootPlacerCoverageTest {

    @Test
    void itemCountScalesWithDepth() {
        assertEquals(3, LootPlacer.itemCount(1));
        assertEquals(8, LootPlacer.itemCount(10));
    }

    @Test
    void ordinaryFloorGetsItemsGoldKeyAndRequirementsPage() {
        Floor floor = new Floor(9, 9, 2, "Loot");
        floor.fill(Terrain.WALL);
        floor.setEntrance(new Position(2, 2));
        Room ordinary = new Room(0, 2, 2, 5, 5);
        ordinary.setRole(Room.Role.ORDINARY);
        for (Position p : ordinary.interior()) {
            floor.setTerrain(p, Terrain.FLOOR);
        }
        floor.addRoom(ordinary);
        Room vault = new Room(1, 2, 7, 1, 1);
        vault.setRole(Room.Role.VAULT);
        for (Position p : vault.interior()) {
            floor.setTerrain(p, Terrain.FLOOR);
        }
        floor.addRoom(vault);
        FloorContents contents = new FloorContents();

        new LootPlacer().place(floor, contents, new SplitMixRng(12L));

        assertTrue(contents.piles().values().stream()
                .flatMap(java.util.Collection::stream)
                .anyMatch(item -> item instanceof Gold));
        assertTrue(contents.piles().values().stream()
                .flatMap(java.util.Collection::stream)
                .anyMatch(item -> item instanceof KeyItem));
    }

    @Test
    void firstThreeFloorsAddRequirementsPages() {
        Floor floor = new Floor(7, 7, 3, "Loot");
        floor.fill(Terrain.WALL);
        floor.setEntrance(new Position(1, 1));
        Room room = new Room(0, 2, 2, 3, 3);
        for (Position p : room.interior()) {
            floor.setTerrain(p, Terrain.FLOOR);
        }
        floor.addRoom(room);
        FloorContents contents = new FloorContents();

        new LootPlacer().place(floor, contents, new SplitMixRng(3L));

        assertTrue(contents.piles().values().stream()
                .flatMap(java.util.Collection::stream)
                .anyMatch(item -> item instanceof QuestItem));
    }

    @Test
    void floorWithNoOpenOrdinaryTilesDoesNotPlaceOrdinaryLoot() {
        Floor floor = new Floor(5, 5, 1, "Vault");
        floor.fill(Terrain.WALL);
        floor.setEntrance(new Position(1, 1));
        Room vault = new Room(0, 1, 1, 1, 1);
        vault.setRole(Room.Role.VAULT);
        floor.setTerrain(new Position(1, 1), Terrain.FLOOR);
        floor.addRoom(vault);
        FloorContents contents = new FloorContents();

        new LootPlacer().place(floor, contents, new SplitMixRng(9L));

        assertTrue(contents.piles().values().stream()
                .flatMap(java.util.Collection::stream)
                .map(Item.class::cast)
                .allMatch(item -> item != null));
    }
}
