package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class LineOfSightTest {

    @Test
    void lineIncludesEndpointsAndUsesBresenhamForCardinalAndDiagonalLines() {
        assertEquals(List.of(new Position(1, 1)), LineOfSight.line(
                new Position(1, 1), new Position(1, 1)));
        assertEquals(List.of(
                new Position(1, 1), new Position(2, 1), new Position(3, 1)),
                LineOfSight.line(new Position(1, 1), new Position(3, 1)));
        assertEquals(List.of(
                new Position(1, 1), new Position(2, 2), new Position(3, 3)),
                LineOfSight.line(new Position(1, 1), new Position(3, 3)));
    }

    @Test
    void isClearRejectsWallsAndOutOfBoundsIntermediateTiles() {
        Floor floor = new Floor(5, 5, 1, "Test");
        floor.fillRect(0, 0, 4, 4, Terrain.FLOOR);
        assertTrue(LineOfSight.isClear(floor, new Position(1, 1), new Position(3, 1)));

        floor.setTerrain(new Position(2, 1), Terrain.WALL);
        assertFalse(LineOfSight.isClear(floor, new Position(1, 1), new Position(3, 1)));
        assertFalse(LineOfSight.isClear(floor, new Position(1, 1), new Position(6, 1)));
    }

    @Test
    void trajectoryStopsAtWallsOutOfBoundsAndRangeLimit() {
        Floor floor = new Floor(5, 5, 1, "Test");
        floor.fillRect(0, 0, 4, 4, Terrain.FLOOR);

        assertEquals(List.of(new Position(2, 1), new Position(3, 1)),
                LineOfSight.trajectory(floor, new Position(1, 1),
                        new Position(4, 1), 2));

        floor.setTerrain(new Position(3, 1), Terrain.WALL);
        assertEquals(List.of(new Position(2, 1)),
                LineOfSight.trajectory(floor, new Position(1, 1),
                        new Position(4, 1), 5));
    }
}
