package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Food;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PickUpCommandTest {
    private GameSession game;

    @BeforeEach
    void setUp() {
        game = new GameSession(11L,
                new FixedFloorSource().add("Room", "#####", "#@..#", "#####"),
                "Tester");
    }

    @Test
    void rejectedWhenNothingIsUnderPlayer() {
        CommandResult result = new PickUpCommand().execute(game);
        assertFalse(result.performed());
        assertEquals("There is nothing here to pick up.", result.message());
    }

    @Test
    void goldIsAddedToPurseAndRemovedFromTheFloor() {
        Position here = game.player().position();
        game.placeItem(here, new Gold(7));

        CommandResult result = new PickUpCommand().execute(game);

        assertTrue(result.performed());
        assertEquals(7, game.player().gold());
        assertTrue(game.itemsAt(here).isEmpty());
        assertTrue(result.message().contains("7 gold"));
    }

    @Test
    void itemIsMovedFromFloorIntoPack() {
        Position here = game.player().position();
        Food food = new Food(Food.Kind.ENERGY_BAR, 1);
        game.placeItem(here, food);

        CommandResult result = new PickUpCommand().execute(game);

        assertTrue(result.performed());
        assertFalse(game.player().inventory().ofType(Food.class).isEmpty());
        assertTrue(game.itemsAt(here).isEmpty());
        assertTrue(result.message().contains("pick up"));
    }

    @Test
    void fullInventoryRejectsPickup() {
        Position here = game.player().position();
        for (int i = 0; i < game.player().inventory().capacity(); i++) {
            game.player().inventory().add(new Weapon(Weapon.Kind.DAGGER, i, true));
        }
        assertTrue(game.player().inventory().isFull());
        game.placeItem(here, new Weapon(Weapon.Kind.SHORT_SWORD, 0, true));

        CommandResult result = new PickUpCommand().execute(game);

        assertFalse(result.performed());
        assertEquals("Your pack is full.", result.message());
    }
}
