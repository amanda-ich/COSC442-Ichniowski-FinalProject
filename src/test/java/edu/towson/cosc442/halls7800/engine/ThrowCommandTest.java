package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class ThrowCommandTest {

    private static final Position PLAYER_POSITION = new Position(1, 1);
    private static final Position TARGET_POSITION = new Position(4, 1);

    @Test
    void poisonPotionConsumesOneStackItemAppliesAndIdentifiesOnHit() {
        GameSession game = gameWithTarget(MonsterType.GIANT_RAT, false);
        Monster target = game.monsters().get(0);
        target.applyEffect(EffectType.POISONED, 3, 1);
        Potion potion = addPotion(game, Potion.Kind.POISON, 2);

        CommandResult result = throwPotion(game, potion);

        assertTrue(result.performed(), result.message());
        assertEquals(game.player().actionCost(), result.timeCost());
        assertEquals(1, potion.quantity());
        assertEquals(6, target.effects().remaining(EffectType.POISONED));
        assertEquals(3, target.effects().magnitude(EffectType.POISONED));
        assertEquals(Monster.State.HUNTING, target.state());
        assertEquals(PLAYER_POSITION, target.lastKnownPlayerPosition());
        assertTrue(game.identification().isKnown(Potion.Kind.POISON));
        assertTrue(game.contents().itemsAt(TARGET_POSITION).isEmpty());
        assertTrue(game.messages().lastText().contains("poisons it"));
    }

    @Test
    void confusionAndBlindnessPotionsApplyTheirDrinkingDurations() {
        for (Potion.Kind kind : new Potion.Kind[] {Potion.Kind.CONFUSION, Potion.Kind.BLINDNESS}) {
            GameSession game = gameWithTarget(MonsterType.GIANT_RAT, false);
            Monster target = game.monsters().get(0);
            Potion potion = addPotion(game, kind, 1);

            throwPotion(game, potion);

            EffectType effect = kind == Potion.Kind.CONFUSION ? EffectType.CONFUSED : EffectType.BLINDED;
            int duration = kind == Potion.Kind.CONFUSION ? 8 : 10;
            assertEquals(duration, target.effects().remaining(effect));
            assertTrue(game.identification().isKnown(kind));
        }
    }

    @Test
    void liquidFireBurnsMonsterAndIgnitesGrassOnHit() {
        GameSession game = gameWithTarget(MonsterType.GIANT_RAT, false);
        game.floor().setTerrain(TARGET_POSITION, Terrain.TALL_GRASS);
        Monster target = game.monsters().get(0);
        Potion potion = addPotion(game, Potion.Kind.LIQUID_FIRE, 1);
        int hp = target.hp();

        throwPotion(game, potion);

        assertEquals(4, target.effects().remaining(EffectType.BURNING));
        assertEquals(2, target.effects().magnitude(EffectType.BURNING));
        assertEquals(hp, target.hp());
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(TARGET_POSITION));
        assertTrue(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
    }

    @Test
    void resistedEffectsDoNotIdentifyButStillAlertTheMonster() {
        assertPotionResistance(MonsterType.MEMORY_LEAK_OOZE, Potion.Kind.POISON, EffectType.POISONED);
        assertPotionResistance(MonsterType.FIREWALL_ELEMENTAL, Potion.Kind.LIQUID_FIRE, EffectType.BURNING);

        GameSession wetGame = gameWithTarget(MonsterType.GIANT_RAT, false);
        Monster wetTarget = wetGame.monsters().get(0);
        wetTarget.applyEffect(EffectType.WET, 5, 0);
        Potion fire = addPotion(wetGame, Potion.Kind.LIQUID_FIRE, 1);

        throwPotion(wetGame, fire);

        assertFalse(wetTarget.effects().has(EffectType.BURNING));
        assertFalse(wetGame.identification().isKnown(Potion.Kind.LIQUID_FIRE));
        assertEquals(Monster.State.HUNTING, wetTarget.state());
        assertEquals(PLAYER_POSITION, wetTarget.lastKnownPlayerPosition());
    }

    @Test
    void beneficialPotionIsWastedWithoutBeingIdentified() {
        GameSession game = gameWithTarget(MonsterType.GIANT_RAT, false);
        Monster target = game.monsters().get(0);
        Potion potion = addPotion(game, Potion.Kind.HASTE, 1);

        throwPotion(game, potion);

        assertEquals(target.maxHp(), target.hp());
        assertFalse(game.identification().isKnown(Potion.Kind.HASTE));
        assertTrue(game.messages().lastText().contains("wasted"));
        assertTrue(game.contents().itemsAt(TARGET_POSITION).isEmpty());
    }

    @Test
    void liquidFireFallsShortAtGrassWithoutAffectingTargetOrDroppingPotion() {
        GameSession game = new GameSession(12L,
                new FixedFloorSource().add("Room", "#######", "#@:..##", "#######"), "Tester");
        Monster target = new Monster(MonsterType.GIANT_RAT, TARGET_POSITION, true);
        game.addMonster(target);
        game.floor().setTerrain(PLAYER_POSITION, Terrain.TALL_GRASS);
        game.floor().updateVisibility(java.util.List.of(PLAYER_POSITION, TARGET_POSITION));
        Potion potion = addPotion(game, Potion.Kind.LIQUID_FIRE, 1);
        assertTrue(game.currentFloor().isVisible(TARGET_POSITION));

        CommandResult result = throwPotion(game, potion);

        assertTrue(result.performed(), result.message());
        assertFalse(target.effects().has(EffectType.BURNING));
        assertTrue(target.isAsleep());
        assertNull(target.lastKnownPlayerPosition());
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(PLAYER_POSITION));
        assertTrue(game.messages().lastText().contains("falls short"));
        assertTrue(game.contents().itemsAt(PLAYER_POSITION).isEmpty());
        assertEquals(-1, game.player().inventory().indexOf(potion));
        assertFalse(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
    }

    @Test
    void noTargetRejectsThrowWithoutConsumingPotion() {
        GameSession game = new GameSession(12L,
                new FixedFloorSource().add("Room", "#######", "#@...##", "#######"), "Tester");
        Potion potion = addPotion(game, Potion.Kind.POISON, 1);

        CommandResult result = throwPotion(game, potion);

        assertFalse(result.performed());
        assertEquals(1, potion.quantity());
        assertTrue(game.player().inventory().indexOf(potion) >= 0);
    }

    @Test
    void thrownDartsStillLandOnTheTargetAndKeepTheirReplayToken() {
        GameSession game = gameWithTarget(MonsterType.GIANT_RAT, true);
        ThrownWeapon darts = new ThrownWeapon(ThrownWeapon.Kind.DART, 2);
        assertTrue(game.player().inventory().add(darts));
        int slot = game.player().inventory().indexOf(darts);
        ThrowCommand command = new ThrowCommand(slot);

        CommandResult result = command.execute(game);

        assertTrue(result.performed());
        assertEquals(1, darts.quantity());
        assertEquals("T:" + slot, command.encode());
        assertEquals(command, CommandCodec.decode(command.encode()));
        assertTrue(game.contents().itemsAt(TARGET_POSITION).stream().anyMatch(ThrownWeapon.class::isInstance));
    }

    private static void assertPotionResistance(MonsterType type, Potion.Kind kind, EffectType effect) {
        GameSession game = gameWithTarget(type, false);
        Monster target = game.monsters().get(0);
        Potion potion = addPotion(game, kind, 1);

        throwPotion(game, potion);

        assertFalse(target.effects().has(effect));
        assertFalse(game.identification().isKnown(kind));
        assertEquals(Monster.State.HUNTING, target.state());
        assertEquals(PLAYER_POSITION, target.lastKnownPlayerPosition());
    }

    private static GameSession gameWithTarget(MonsterType type, boolean asleep) {
        GameSession game = new GameSession(12L,
                new FixedFloorSource().add("Room", "#######", "#@...##", "#######"), "Tester");
        game.addMonster(new Monster(type, TARGET_POSITION, asleep));
        return game;
    }

    private static Potion addPotion(GameSession game, Potion.Kind kind, int quantity) {
        Potion potion = new Potion(kind, quantity);
        assertTrue(game.player().inventory().add(potion));
        return potion;
    }

    private static CommandResult throwPotion(GameSession game, Potion potion) {
        ThrowCommand command = new ThrowCommand(game.player().inventory().indexOf(potion));
        assertEquals("T:" + game.player().inventory().indexOf(potion), command.encode());
        return command.execute(game);
    }
}
