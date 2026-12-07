package edu.towson.cosc442.halls7800.world;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class PositionTest {

    @Test
    void stepEastIncreasesColumn() {
        new Position(4, 2);
        Position test1 = new Position(3, 2).step(Direction.EAST);
        Assertions.assertEquals("(4,2)", ((Position) (test1)).toString());
        Assertions.assertEquals(126, ((int) (((Position) (test1)).hashCode())));
    }

    @Test
    void stepNorthDecreasesRow() {
        new Position(3, 1);
        Position test2 = new Position(3, 2).step(Direction.NORTH);
        Assertions.assertEquals("(3,1)", ((Position) (test2)).toString());
        Assertions.assertEquals(94, ((int) (((Position) (test2)).hashCode())));
    }
}
