package edu.towson.cosc442.halls7800.engine;

import edu.towson.cosc442.halls7800.combat.Combat;
import edu.towson.cosc442.halls7800.effect.EffectManager;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.world.LineOfSight;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.List;

/**
 * Throws one missile or potion from a pack slot at the nearest visible monster within range.
 * Missiles land where they hit or stop and can be picked up again; potions shatter.
 *
 * @param slot the pack slot index (0 = 'a')
 */
public record ThrowCommand(int slot) implements Command {

    @Override
    public String encode() {
        return "T:" + slot;
    }

    @Override
    public CommandResult execute(GameSession session) {
        Player player = session.player();
        Item item = player.inventory().get(slot);
        if (item == null) {
            return CommandResult.rejected("You don't have that item.");
        }
        if (!(item instanceof ThrownWeapon) && !(item instanceof Potion)) {
            return CommandResult.rejected("That isn't made for throwing.");
        }
        Monster target = nearestTarget(session);
        if (target == null) {
            return CommandResult.rejected("There is nothing in range to throw at.");
        }
        Item thrown = player.inventory().removeOne(item);
        List<Position> flight = LineOfSight.trajectory(session.floor(), player.position(), target.position(),
                ThrownWeapon.RANGE);
        Position landing = flight.isEmpty() ? player.position() : flight.get(flight.size() - 1);
        if (thrown instanceof Potion potion) {
            if (landing.equals(target.position())) {
                shatterOnMonster(session, potion, target, landing);
            } else {
                if (potion.kind() == Potion.Kind.LIQUID_FIRE) {
                    Hazards.ignite(session, landing);
                }
                session.message("The " + potion.name(session.identification()) + " falls short and shatters.");
            }
        } else {
            ThrownWeapon missile = (ThrownWeapon) thrown;
            if (landing.equals(target.position())) {
                Combat.attackWith(session, player, target, missile.profile(player.accuracy()), true);
                session.placeItem(target.position(), missile);
            } else {
                session.placeItem(landing, missile);
                session.message("The " + missile.name(session.identification()) + " falls short.");
            }
        }
        return CommandResult.acted(player.actionCost());
    }

    private static void shatterOnMonster(GameSession session, Potion potion, Monster target, Position position) {
        Potion.Kind kind = potion.kind();
        String name = potion.name(session.identification());
        target.alert();
        target.setLastKnownPlayerPosition(session.player().position());
        EffectManager.Outcome outcome = switch (kind) {
            case POISON -> target.applyEffect(EffectType.POISONED, 6, 2);
            case CONFUSION -> target.applyEffect(EffectType.CONFUSED, 8, 0);
            case BLINDNESS -> target.applyEffect(EffectType.BLINDED, 10, 0);
            case LIQUID_FIRE -> target.applyEffect(EffectType.BURNING, 4, 2);
            default -> null;
        };
        if (kind == Potion.Kind.LIQUID_FIRE) {
            Hazards.ignite(session, position);
        }
        if (outcome == null) {
            session.message("The " + name + " shatters on " + target.object() + ", but the potion is wasted.");
        } else if (outcome == EffectManager.Outcome.APPLIED || outcome == EffectManager.Outcome.STACKED) {
            boolean newlyKnown = session.identification().learn(kind);
            String prefix = newlyKnown ? "It was a potion of " + kind.displayName() + "! " : "";
            String effect = switch (kind) {
                case POISON -> "poisons it";
                case CONFUSION -> "confuses it";
                case BLINDNESS -> "blinds it";
                case LIQUID_FIRE -> "sets it on fire";
                default -> throw new IllegalStateException("Unexpected potion effect: " + kind);
            };
            session.message(prefix + "The " + name + " shatters on " + target.object() + " and " + effect + ".");
        } else {
            session.message("The " + name + " shatters on " + target.object() + ", but has no effect.");
        }
    }

    /**
     * @param session the game
     * @return the closest visible monster within throwing range with a clear line, or {@code null}
     */
    static Monster nearestTarget(GameSession session) {
        Position from = session.player().position();
        Monster best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Monster m : session.monsters()) {
            int d = from.distanceTo(m.position());
            if (d <= ThrownWeapon.RANGE && d < bestDistance && session.currentFloor().isVisible(m.position())
                    && LineOfSight.isClear(session.floor(), from, m.position())) {
                best = m;
                bestDistance = d;
            }
        }
        return best;
    }
}
