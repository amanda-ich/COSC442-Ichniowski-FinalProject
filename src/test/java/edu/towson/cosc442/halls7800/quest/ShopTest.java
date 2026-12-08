package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Food;
import edu.towson.cosc442.halls7800.item.Identification;
import edu.towson.cosc442.halls7800.item.ItemGenerator;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ShopTest {
    private Player player;
    private Identification identification;
    private Shop shop;

    @BeforeEach
    void setUp() {
        player = new Player("Tester", new Position(1, 1));
        identification = new Identification(new SplitMixRng(1L));
        shop = new Shop(new ItemGenerator(), new SplitMixRng(2L));
    }

    @Test
    void stockIsImmutableFromOutside() {
        assertEquals(12, shop.stock().size());
        assertThrows(UnsupportedOperationException.class,
                () -> shop.stock().clear());
    }

    @Test
    void buyRejectsInvalidIndexAndInsufficientGold() {
        assertTrue(shop.buy(-1, player, identification).contains("Don't have"));
        assertTrue(shop.buy(999, player, identification).contains("Don't have"));
        assertTrue(shop.buy(0, player, identification).contains("gold"));
    }

    @Test
    void successfulBuyAddsItemRemovesStockAndIdentifiesIt() {
        player.addGold(1000);
        Potion potion = (Potion) shop.stock().get(0);
        int stockSize = shop.stock().size();
        String message = shop.buy(0, player, identification);

        assertTrue(message.contains("You buy"));
        assertEquals(stockSize - 1, shop.stock().size());
        assertTrue(player.inventory().contains(potion));
        assertTrue(identification.isKnown(potion.kind()));
    }

    @Test
    void fullPackRejectsPurchaseWithoutChargingOrRemovingStock() {
        fillPackWithWeapons();
        player.addGold(1000);
        Potion potion = (Potion) shop.stock().get(0);
        int gold = player.gold();

        String message = shop.buy(0, player, identification);

        assertTrue(message.contains("pack's full"));
        assertEquals(gold, player.gold());
        assertEquals(potion, shop.stock().get(0));
        assertEquals(12, shop.stock().size());
        assertFalse(player.inventory().contains(potion));
        assertFalse(identification.isKnown(potion.kind()));
    }

    @Test
    void fullPackCanStillBuyItemThatStacks() {
        Potion existing = new Potion(Potion.Kind.HEALING, 1);
        player.inventory().add(existing);
        while (player.inventory().size() < player.inventory().capacity()) {
            player.inventory().add(new Weapon(Weapon.Kind.DAGGER, 0, true));
        }
        player.addGold(1000);
        Potion stocked = (Potion) shop.stock().get(0);
        int gold = player.gold();

        String message = shop.buy(0, player, identification);

        assertTrue(message.contains("You buy"));
        assertEquals(gold - Shop.buyPrice(stocked), player.gold());
        assertEquals(2, existing.quantity());
        assertFalse(shop.stock().contains(stocked));
    }

    @Test
    void sellRejectsMissingEquippedAndQuestItems() {
        Potion potion = new Potion(Potion.Kind.HEALING, 1);
        assertTrue(shop.sell(potion, player, identification).contains("don't seem"));

        player.inventory().add(potion);
        edu.towson.cosc442.halls7800.item.Weapon dagger =
                new edu.towson.cosc442.halls7800.item.Weapon(
                        edu.towson.cosc442.halls7800.item.Weapon.Kind.DAGGER, 0, true);
        player.inventory().add(dagger);
        player.setWeapon(dagger);
        assertTrue(shop.sell(dagger, player, identification).contains("Take it off"));

        QuestItem diploma = new QuestItem(QuestItem.Kind.DIPLOMA, 1);
        player.inventory().add(diploma);
        assertTrue(shop.sell(diploma, player, identification).contains("couldn't"));

        QuestItem pages = new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1);
        player.inventory().add(pages);
        assertEquals(0, Shop.sellPrice(pages));
    }

    @Test
    void sellMovesStackToStockAndPaysGold() {
        Food food = new Food(Food.Kind.TRAIL_RATION, 2);
        player.inventory().add(food);
        int stockSize = shop.stock().size();
        int price = Shop.sellPrice(food);

        String message = shop.sell(food, player, identification);

        assertTrue(message.contains("You sell"));
        assertFalse(player.inventory().contains(food));
        assertEquals(price, player.gold());
        assertEquals(stockSize + 1, shop.stock().size());
        assertTrue(shop.stock().contains(food));
    }

    @Test
    void buyAndSellPricesAndLabelsCoverTypes() {
        Potion potion = new Potion(Potion.Kind.HEALING, 2);
        assertEquals(Math.max(1, potion.value() * 2 * Shop.BUY_PERCENT / 100), Shop.buyPrice(potion));
        assertEquals(potion.value() * 2 * Shop.SELL_PERCENT / 100, Shop.sellPrice(potion));
        assertTrue(Shop.label(potion).startsWith("potion"));
        assertTrue(Shop.label(new QuestItem(QuestItem.Kind.DIPLOMA, 1)).contains("Diploma"));
    }

    private void fillPackWithWeapons() {
        for (int i = 0; i < player.inventory().capacity(); i++) {
            assertTrue(player.inventory().add(new Weapon(Weapon.Kind.DAGGER, i, true)));
        }
    }
}
