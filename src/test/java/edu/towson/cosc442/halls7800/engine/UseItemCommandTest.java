package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Assertions;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UseItemCommandTest {

    private GameSession game;

    @BeforeEach
    void setUp() {
        game = new GameSession(7L, new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");
    }

    @Test
    void drinkingAnUnknownPotionIdentifiesIt() {
        Potion potion = new Potion(Potion.Kind.HASTE, 1);
        boolean test1 = game.player().inventory().add(potion);
        Assertions.assertTrue(test1);
        int slot = game.player().inventory().indexOf(potion);
        boolean test2 = game.identification().isKnown(Potion.Kind.HASTE);
        Assertions.assertFalse(test2);
        CommandResult result = game.submit(new UseItemCommand(slot));
        Assertions.assertEquals("CommandResult[performed=true, timeCost=50, message=It was a potion of haste! Everything around you slows down.]", ((CommandResult) (result)).toString());
        Assertions.assertEquals(869715857, ((int) (((CommandResult) (result)).hashCode())));
        boolean test4 = result.performed();
        Assertions.assertTrue(test4);
        boolean test3 = game.identification().isKnown(Potion.Kind.HASTE);
        Assertions.assertTrue(test3);
        Assertions.assertTrue(test1);
        Assertions.assertFalse(test2);
        Assertions.assertEquals("CommandResult[performed=true, timeCost=50, message=It was a potion of haste! Everything around you slows down.]", ((CommandResult) (result)).toString());
        Assertions.assertEquals(869715857, ((int) (((CommandResult) (result)).hashCode())));
        Assertions.assertTrue(test4);
    }
}
