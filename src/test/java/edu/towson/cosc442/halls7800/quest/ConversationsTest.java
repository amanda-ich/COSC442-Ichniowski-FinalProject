package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConversationsTest {
    private GameSession game;

    @BeforeEach
    void setUp() {
        game = new GameSession(4L,
                new FixedFloorSource().add("Atrium",
                        "#########",
                        "#.......#",
                        "#.@.....#",
                        "#.......#",
                        "#########"),
                "Tester");
    }

    @Test
    void noticeBoardSignAndZombieConversationBranches() {
        Npc board = new Npc(Npc.Role.NOTICE_BOARD, new Position(1, 1));
        String notice = Conversations.talk(game, board);
        assertTrue(notice.contains("NOTICE BOARD") || notice.contains("Adventurers")
                || notice.contains("Tinkerer") || notice.contains("Guardians"));

        Npc sign = new Npc(Npc.Role.SIGN, new Position(1, 1), "Test the sign.");
        assertEquals("Test the sign.", Conversations.talk(game, sign));

        Npc zombie = new Npc(Npc.Role.ZOMBIE_KID, new Position(1, 1));
        assertTrue(Conversations.talk(game, zombie).contains("turtles"));
    }

    @Test
    void tinkererOpensShop() {
        Npc tinkerer = new Npc(Npc.Role.TINKERER, new Position(1, 1));
        String text = Conversations.talk(game, tinkerer);

        assertTrue(text.contains("Curio & Circuit"));
        assertTrue(game.isShopOpen());
    }

    @Test
    void archivistStartsAndCompletesRequirementsQuest() {
        Quest pages = game.quests().get(Quest.Id.LOST_REQUIREMENTS);
        Npc archivist = new Npc(Npc.Role.ARCHIVIST, new Position(1, 1));

        assertTrue(Conversations.talk(game, archivist).contains("Welcome"));
        assertEquals(Quest.State.ACTIVE, pages.state());
        assertTrue(Conversations.talk(game, archivist).contains("0 of 3"));

        game.player().inventory().add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1));
        game.player().inventory().add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1));
        game.player().inventory().add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1));
        game.quests().update(game);
        assertEquals(Quest.State.READY, pages.state());
        String reward = Conversations.talk(game, archivist);
        assertTrue(reward.contains("All three pages"));
        assertEquals(Quest.State.COMPLETED, pages.state());
        assertEquals(100, game.player().gold());
        assertTrue(game.identification().isKnown(Scroll.Kind.REFACTORING));
    }

    @Test
    void loremasterStartsActiveReadyAndCompletedQuest() {
        Quest survey = game.quests().get(Quest.Id.CARTOGRAPHY);
        Npc loremaster = new Npc(Npc.Role.LOREMASTER, new Position(1, 1));

        assertTrue(Conversations.talk(game, loremaster).contains("Every level"));
        assertEquals(Quest.State.ACTIVE, survey.state());
        assertTrue(Conversations.talk(game, loremaster).contains("surveyed"));

        survey.setProgress(3);
        String ready = Conversations.talk(game, loremaster);
        assertTrue(ready.contains("Wonderful"));
        assertEquals(Quest.State.COMPLETED, survey.state());
        assertEquals(60, game.player().gold());
        assertTrue(Conversations.talk(game, loremaster).contains("already"));
    }

    @Test
    void scribeStartsDeciphersAndCompletesTranslationQuest() {
        Quest translation = game.quests().get(Quest.Id.TRANSLATION);
        Npc scribe = new Npc(Npc.Role.SCRIBE, new Position(1, 1));

        assertTrue(Conversations.talk(game, scribe).contains("five kinds"));
        assertEquals(Quest.State.ACTIVE, translation.state());

        game.player().addGold(100);
        Scroll scroll = new Scroll(Scroll.Kind.REFACTORING, 1);
        game.player().inventory().add(scroll);
        String decipher = Conversations.talk(game, scribe);
        assertTrue(decipher.contains("Ah."));
        assertEquals(70, game.player().gold());
        assertFalse(game.identification().knownPotions().isEmpty()
                && game.identification().knownScrolls().isEmpty());

        translation.setProgress(5);
        String ready = Conversations.talk(game, scribe);
        assertTrue(ready.contains("Five scripts"));
        assertEquals(Quest.State.COMPLETED, translation.state());
        assertTrue(game.identification().isKnown(Scroll.Kind.INTROSPECTION));

        assertTrue(Conversations.talk(game, scribe).contains("Everything"));
    }

    @Test
    void locksmithStartsReadyAndCompletesVaultQuest() {
        Quest vault = game.quests().get(Quest.Id.SECURE_VAULTS);
        Npc locksmith = new Npc(Npc.Role.LOCKSMITH, new Position(1, 1));

        assertTrue(Conversations.talk(game, locksmith).contains("Every lock"));
        assertEquals(Quest.State.ACTIVE, vault.state());
        assertTrue(Conversations.talk(game, locksmith).contains("vault"));

        vault.setProgress(3);
        String ready = Conversations.talk(game, locksmith);
        assertTrue(ready.contains("Three vaults"));
        assertEquals(Quest.State.COMPLETED, vault.state());
        assertEquals(80, game.player().gold());
    }

    @Test
    void wardenReleasesMutantsAndRewardsReadyTrial() {
        Quest trial = game.quests().get(Quest.Id.MUTATION_TRIAL);
        Npc warden = new Npc(Npc.Role.WARDEN, new Position(4, 2));

        String start = Conversations.talk(game, warden);
        assertTrue(start.contains("strong test suite"));
        assertEquals(Quest.State.ACTIVE, trial.state());
        assertTrue(game.quests().mutantsReleased());

        assertTrue(Conversations.talk(game, warden).contains("mutants still survive"));

        trial.setProgress(3);
        String ready = Conversations.talk(game, warden);
        assertTrue(ready.contains("Every mutant killed"));
        assertEquals(Quest.State.COMPLETED, trial.state());
    }

    @Test
    void tigerStatueBlessesOnceAndTracksCompanionOrRestingState() {
        Npc statue = new Npc(Npc.Role.TIGER_STATUE, new Position(1, 1));
        game.player().takeDamage(10);

        String first = Conversations.talk(game, statue);
        assertTrue(first.contains("You rub"));
        assertFalse(game.quests().tigerBlessingUsed() == false);
        assertEquals(game.player().maxHp(), game.player().hp());

        String second = Conversations.talk(game, statue);
        assertTrue(second.contains("polished bright"));
    }
}
