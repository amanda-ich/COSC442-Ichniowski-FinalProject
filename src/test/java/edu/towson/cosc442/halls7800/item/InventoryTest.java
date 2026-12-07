package edu.towson.cosc442.halls7800.item;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class InventoryTest {

    @Test
    void matchingPotionsShareOneSlot() {
        Inventory pack = new Inventory(5);

        Assertions.assertFalse(((Inventory) (pack)).isFull());
        boolean firstPotionAdded = pack.add(new Potion(Potion.Kind.HEALING, 1));
        Assertions.assertTrue(firstPotionAdded);
        boolean secondPotionAdded = pack.add(new Potion(Potion.Kind.HEALING, 2));
        Assertions.assertTrue(secondPotionAdded);
        int slotCount = pack.size();
        Assertions.assertEquals(1, ((int) (slotCount)));
        int potionQuantity = pack.get(0).quantity();
        Assertions.assertEquals(3, ((int) (potionQuantity)));
        Assertions.assertFalse(((Inventory) (pack)).isFull());
        Assertions.assertTrue(firstPotionAdded);
        Assertions.assertTrue(secondPotionAdded);
        Assertions.assertEquals(1, ((int) (slotCount)));
    }
}
