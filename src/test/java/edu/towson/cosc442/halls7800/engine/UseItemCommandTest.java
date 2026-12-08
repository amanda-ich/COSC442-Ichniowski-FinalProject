package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Assertions;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Food;
import edu.towson.cosc442.halls7800.item.KeyItem;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.effect.EffectType;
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

    @Test
    void missingItemAndUnusableKeyAreRejected() {
        CommandResult missing = game.submit(new UseItemCommand(99));
        Assertions.assertFalse(missing.performed());
        Assertions.assertTrue(missing.message().contains("don't have"));

        KeyItem key = new KeyItem(1);
        game.player().inventory().add(key);
        CommandResult keyResult = game.submit(new UseItemCommand(
                game.player().inventory().indexOf(key)));
        Assertions.assertFalse(keyResult.performed());
        Assertions.assertTrue(keyResult.message().contains("locked door"));
    }

    @Test
    void weaponAndArmorEquipAndUnequip() {
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 0, true);
        Armor armor = new Armor(Armor.Kind.LEATHER, 0, true);
        game.player().inventory().add(weapon);
        game.player().inventory().add(armor);

        CommandResult wield = game.submit(new UseItemCommand(
                game.player().inventory().indexOf(weapon)));
        assertTrue(wield.performed());
        assertTrue(game.player().weapon() == weapon);

        CommandResult unequip = game.submit(new UseItemCommand(
                game.player().inventory().indexOf(weapon)));
        assertTrue(unequip.performed());
        assertTrue(game.player().weapon() == null);

        CommandResult wear = game.submit(new UseItemCommand(
                game.player().inventory().indexOf(armor)));
        assertTrue(wear.performed());
        assertTrue(game.player().wornArmor() == armor);
    }

    @Test
    void potionBranchesApplyHealingCleansingAndPoison() {
        game.player().takeDamage(20);
        Potion healing = new Potion(Potion.Kind.HEALING, 1);
        game.player().inventory().add(healing);
        healing = game.player().inventory().ofType(Potion.class).stream()
                .filter(p -> p.kind() == Potion.Kind.HEALING)
                .findFirst().orElseThrow();
        CommandResult healed = new UseItemCommand(
                game.player().inventory().indexOf(healing)).execute(game);
        assertTrue(healed.performed());
        assertTrue(game.player().hp() > 10);

        Potion poison = new Potion(Potion.Kind.POISON, 1);
        game.player().inventory().add(poison);
        new UseItemCommand(game.player().inventory().indexOf(poison)).execute(game);
        assertTrue(game.player().effects().has(EffectType.POISONED));

        Potion cleansing = new Potion(Potion.Kind.CLEANSING, 1);
        game.player().inventory().add(cleansing);
        CommandResult cleaned = new UseItemCommand(
                game.player().inventory().indexOf(cleansing)).execute(game);
        assertTrue(cleaned.performed());
        assertFalse(game.player().effects().has(EffectType.POISONED));
    }

    @Test
    void scrollReadIsRejectedWhileBlindAndDocumentationRevealsFloor() {
        Scroll scroll = new Scroll(Scroll.Kind.DOCUMENTATION, 1);
        game.player().inventory().add(scroll);
        game.player().applyEffect(EffectType.BLINDED, 1, 0);

        CommandResult blind = new UseItemCommand(
                game.player().inventory().indexOf(scroll)).execute(game);
        assertFalse(blind.performed());
        assertTrue(blind.message().contains("blind"));

        game.player().effects().remove(EffectType.BLINDED);
        CommandResult read = new UseItemCommand(
                game.player().inventory().indexOf(scroll)).execute(game);
        assertTrue(read.performed());
        assertTrue(read.message().contains("complete map"));
    }

    @Test
    void eatingFoodRestoresSatietyAndTakesAnAction() {
        Food food = new Food(Food.Kind.TRAIL_RATION, 1);
        game.player().inventory().add(food);
        food = game.player().inventory().ofType(Food.class).stream()
                .filter(f -> f.kind() == Food.Kind.TRAIL_RATION)
                .findFirst().orElseThrow();
        int before = game.player().satiety();
        int beforeQuantity = food.quantity();

        CommandResult result = new UseItemCommand(
                game.player().inventory().indexOf(food)).execute(game);

        assertTrue(result.performed());
        assertTrue(game.player().satiety() >= before);
        int afterQuantity = game.player().inventory().ofType(Food.class).stream()
                .filter(f -> f.kind() == Food.Kind.TRAIL_RATION)
                .mapToInt(Food::quantity)
                .sum();
        assertTrue(afterQuantity < beforeQuantity);
    }
}
