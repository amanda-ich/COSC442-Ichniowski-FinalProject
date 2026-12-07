package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.progression.Perk;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PlayerTest {
    private Player player;

    @BeforeEach
    void setUp() {
        player = new Player("Tester", new Position(2, 3));
    }

    @Test
    void testAccuracy() {
        assertEquals(Player.BASE_ACCURACY, player.accuracy());
        Weapon dagger = new Weapon(Weapon.Kind.DAGGER, 1, true);
        player.inventory().add(dagger);
        player.setWeapon(dagger);
        assertEquals(Player.BASE_ACCURACY + 3, player.accuracy());
    }

    @Test
    void testAct() {
        assertThrows(IllegalStateException.class, () -> player.act(null));
    }

    @Test
    void testAddExperience() {
        player.addExperience(12);
        assertEquals(12, player.experience());
        assertThrows(IllegalArgumentException.class, () -> player.addExperience(-1));
    }

    @Test
    void testAddGold() {
        player.addGold(25);
        assertEquals(25, player.gold());
        assertThrows(IllegalArgumentException.class, () -> player.addGold(-1));
    }

    @Test
    void testArmor() {
        assertEquals(0, player.armor());
        Armor armor = new Armor(Armor.Kind.CHAIN_MAIL, 1, true);
        player.inventory().add(armor);
        player.setWornArmor(armor);
        assertEquals(5, player.armor());
    }

    @Test
    void testAttackCost() {
        assertEquals(100, player.attackCost());
        Weapon greatHammer = new Weapon(Weapon.Kind.GREAT_HAMMER, 0, true);
        player.inventory().add(greatHammer);
        player.setWeapon(greatHammer);
        assertEquals(150, player.attackCost());
    }

    @Test
    void testChoosePerk() {
        assertFalse(player.choosePerk(Perk.PRECISION, new ScriptedRng()));
        player.gainExperience(20, new ScriptedRng(0, 0, 0, 0, 0, 0, 0));
        assertFalse(player.perkChoices().isEmpty());
        Perk choice = player.perkChoices().get(0);
        assertTrue(player.choosePerk(choice, new ScriptedRng(0, 0, 0, 0, 0, 0, 0)));
        assertTrue(player.hasPerk(choice));
        assertFalse(player.choosePerk(choice, new ScriptedRng()));
    }

    @Test
    void testEat() {
        player.eat(100);
        assertEquals(Player.STARTING_SATIETY + 100, player.satiety());
        player.eat(Player.MAX_SATIETY);
        assertEquals(Player.MAX_SATIETY, player.satiety());
        player.eat(-100);
        assertEquals(Player.MAX_SATIETY, player.satiety());
    }

    @Test
    void testEvasion() {
        assertEquals(3, player.evasion());
        Armor armor = new Armor(Armor.Kind.CHAIN_MAIL, 0, true);
        player.inventory().add(armor);
        player.setWornArmor(armor);
        assertEquals(2, player.evasion());
        player.applyEffect(EffectType.STUNNED, 1, 0);
        assertEquals(0, player.evasion());
    }

    @Test
    void testExperience() {
        assertEquals(0, player.experience());
        player.addExperience(9);
        assertEquals(9, player.experience());
    }

    @Test
    void testGainExperience() {
        List<String> messages = player.gainExperience(20, new ScriptedRng(0, 0, 0, 0, 0, 0, 0));
        assertEquals(3, player.level());
        assertEquals(Player.STARTING_HP + 10, player.maxHp());
        assertTrue(messages.stream().anyMatch(m -> m.contains("level 3")));
        assertTrue(messages.stream().anyMatch(m -> m.contains("perk")));
    }

    @Test
    void testGold() {
        assertEquals(0, player.gold());
        player.addGold(10);
        assertEquals(10, player.gold());
    }

    @Test
    void testHasPerk() {
        assertFalse(player.hasPerk(Perk.FOOTWORK));
        player.gainExperience(20, new ScriptedRng(0, 0, 0, 0, 0, 0, 0));
        Perk choice = player.perkChoices().get(0);
        assertTrue(player.choosePerk(choice, new ScriptedRng(0, 0, 0, 0, 0, 0, 0)));
        assertTrue(player.hasPerk(choice));
    }

    @Test
    void testHunger() {
        assertEquals(Player.Hunger.FED, player.hunger());
        for (int i = 0; i < 1201; i++) {
            player.tickHunger();
        }
        assertEquals(Player.Hunger.HUNGRY, player.hunger());
        for (int i = 0; i < 200; i++) {
            player.tickHunger();
        }
        assertEquals(Player.Hunger.WEAK, player.hunger());
        for (int i = 0; i < 100; i++) {
            player.tickHunger();
        }
        assertEquals(Player.Hunger.STARVING, player.hunger());
    }

    @Test
    void testInventory() {
        assertEquals(0, player.inventory().size());
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 0, true);
        assertTrue(player.inventory().add(weapon));
        assertEquals(1, player.inventory().size());
    }

    @Test
    void testIsEquipped() {
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 0, true);
        player.inventory().add(weapon);
        player.setWeapon(weapon);
        assertTrue(player.isEquipped(weapon));
        assertFalse(player.isEquipped(new Weapon(Weapon.Kind.DAGGER, 0, true)));
        assertFalse(player.isEquipped(null));
    }

    @Test
    void testIsPlayer() {
        assertTrue(player.isPlayer());
        assertEquals("You", player.subject());
        assertEquals("you", player.object());
    }

    @Test
    void testKills() {
        assertEquals(0, player.kills());
        player.recordKill();
        player.recordKill();
        assertEquals(2, player.kills());
    }

    @Test
    void testLevel() {
        assertEquals(1, player.level());
        player.gainExperience(20, new ScriptedRng(0, 0, 0, 0, 0, 0, 0));
        assertEquals(3, player.level());
    }

    @Test
    void testMeleeAttack() {
        assertTrue(player.meleeAttack().verb().equals("punch"));
        assertEquals(1, player.meleeAttack().minDamage());
        assertEquals(4, player.meleeAttack().maxDamage());
    }

    @Test
    void testNaturalRegeneration() {
        player.takeDamage(10);
        for (int i = 0; i < Player.REGEN_INTERVAL - 1; i++) {
            assertEquals(0, player.naturalRegeneration());
        }
        assertEquals(1, player.naturalRegeneration());
        assertEquals(21, player.hp());
    }

    @Test
    void testPerkChoices() {
        assertTrue(player.perkChoices().isEmpty());
        player.gainExperience(20, new ScriptedRng(0, 0, 0, 0, 0, 0, 0));
        assertEquals(3, player.perkChoices().size());
    }

    @Test
    void testPerks() {
        assertTrue(player.perks().isEmpty());
        player.gainExperience(20, new ScriptedRng(0, 0, 0, 0, 0, 0, 0));
        player.choosePerk(player.perkChoices().get(0), new ScriptedRng());
        assertEquals(1, player.perks().size());
        assertThrows(UnsupportedOperationException.class,
                () -> player.perks().clear());
    }

    @Test
    void testRecordKill() {
        player.recordKill();
        assertEquals(1, player.kills());
    }

    @Test
    void testSatiety() {
        assertEquals(Player.STARTING_SATIETY, player.satiety());
        player.eat(500);
        assertEquals(Player.STARTING_SATIETY + 500, player.satiety());
    }

    @Test
    void testSetWeapon() {
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 0, true);
        player.setWeapon(null);
        assertNull(player.weapon());
        assertThrows(IllegalArgumentException.class, () -> player.setWeapon(weapon));
        player.inventory().add(weapon);
        player.setWeapon(weapon);
        assertEquals(weapon, player.weapon());
    }

    @Test
    void testSetWornArmor() {
        Armor armor = new Armor(Armor.Kind.LEATHER, 0, true);
        assertThrows(IllegalArgumentException.class, () -> player.setWornArmor(armor));
        player.inventory().add(armor);
        player.setWornArmor(armor);
        assertEquals(armor, player.wornArmor());
        player.setWornArmor(null);
        assertNull(player.wornArmor());
    }

    @Test
    void testSpendGold() {
        player.addGold(10);
        assertFalse(player.spendGold(-1));
        assertFalse(player.spendGold(11));
        assertTrue(player.spendGold(4));
        assertEquals(6, player.gold());
    }

    @Test
    void testThrownDamageBonus() {
        assertEquals(0, player.thrownDamageBonus());
        player.gainExperience(20, new ScriptedRng(0, 0, 0, 0, 0, 0, 0));
        Perk sharpshooter = player.perkChoices().contains(Perk.SHARPSHOOTER)
                ? Perk.SHARPSHOOTER : player.perkChoices().get(0);
        player.choosePerk(sharpshooter, new ScriptedRng());
        assertEquals(sharpshooter == Perk.SHARPSHOOTER ? 2 : 0, player.thrownDamageBonus());
    }

    @Test
    void testTickHunger() {
        assertNull(player.tickHunger());
        for (int i = 0; i < 1201; i++) {
            player.tickHunger();
        }
        assertEquals(Player.Hunger.HUNGRY, player.hunger());
        for (int i = 0; i < 200; i++) {
            player.tickHunger();
        }
        assertEquals(Player.Hunger.WEAK, player.hunger());
    }

    @Test
    void testWeapon() {
        assertNull(player.weapon());
        Weapon mace = new Weapon(Weapon.Kind.MACE, 0, true);
        player.inventory().add(mace);
        player.setWeapon(mace);
        assertEquals(mace, player.weapon());
    }

    @Test
    void testWornArmor() {
        assertNull(player.wornArmor());
        Armor leather = new Armor(Armor.Kind.LEATHER, 0, true);
        player.inventory().add(leather);
        player.setWornArmor(leather);
        assertEquals(leather, player.wornArmor());
    }
}
