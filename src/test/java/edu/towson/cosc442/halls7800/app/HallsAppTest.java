package edu.towson.cosc442.halls7800.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HallsAppTest {

    @Test
    void parseSeedHandlesNumbersWordsAndRandom() {
        assertEquals(12345L, HallsApp.parseSeed("12345"));
        assertEquals("towson".trim().toLowerCase().hashCode(),
                HallsApp.parseSeed(" Towson "));
        assertTrue(HallsApp.parseSeed(null) >= 1);
        assertTrue(HallsApp.parseSeed("") >= 1);
        assertTrue(HallsApp.parseSeed("random") >= 1);
    }
}
