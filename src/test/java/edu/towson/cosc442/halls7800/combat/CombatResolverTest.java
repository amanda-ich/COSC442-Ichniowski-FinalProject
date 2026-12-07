package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Assertions;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CombatResolverTest {

    private final Player player = new Player("Tester", new Position(1, 1));
    private final Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(2, 1), false);

    @Test
    void hitDealsRolledDamageMinusArmor() {
        // hit roll 10, no crit (50), damage roll index 3 -> 4, armor roll 1
        ScriptedRng rng = new ScriptedRng(10, 50, 3, 1);

        AttackResult result = CombatResolver.resolve(player, goblin, player.meleeAttack(), rng);

        Assertions.assertEquals("AttackResult[hit=true, critical=false, damage=3, absorbed=0, immune=false, killed=false, inflicted=null]", ((AttackResult) (result)).toString());
        Assertions.assertEquals(-1641110083, ((int) (((AttackResult) (result)).hashCode())));
        boolean test1 = result.hit();
        Assertions.assertTrue(test1);
        int test2 = result.damage();
        Assertions.assertEquals(3, ((int) (test2)));
        int test3 = goblin.hp();
        Assertions.assertEquals(6, ((int) (test3)));
        Assertions.assertEquals("AttackResult[hit=true, critical=false, damage=3, absorbed=0, immune=false, killed=false, inflicted=null]", ((AttackResult) (result)).toString());
        Assertions.assertEquals(-1641110083, ((int) (((AttackResult) (result)).hashCode())));
        Assertions.assertTrue(test1);
        Assertions.assertEquals(3, ((int) (test2)));
    }
}
