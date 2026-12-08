package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class QuestTest {

    @Test
    void startsOnlyFromNotStartedAndTracksProgress() {
        Quest quest = new Quest(Quest.Id.LOST_REQUIREMENTS);
        assertEquals(Quest.State.NOT_STARTED, quest.state());
        assertFalse(quest.isOpen());

        quest.start();
        quest.start();
        assertEquals(Quest.State.ACTIVE, quest.state());
        assertTrue(quest.isOpen());

        quest.setProgress(-10);
        assertEquals(0, quest.progress());
        assertEquals(Quest.State.ACTIVE, quest.state());

        quest.setProgress(99);
        assertEquals(3, quest.progress());
        assertEquals(Quest.State.READY, quest.state());
        assertTrue(quest.isOpen());

        quest.setProgress(1);
        assertEquals(1, quest.progress());
        assertEquals(Quest.State.ACTIVE, quest.state());
    }

    @Test
    void completedQuestCannotReopenOrBeChanged() {
        Quest quest = new Quest(Quest.Id.DIPLOMA);
        quest.start();
        quest.setProgress(1);
        quest.complete();

        assertEquals(Quest.State.COMPLETED, quest.state());
        assertFalse(quest.isOpen());
        quest.setProgress(0);
        assertEquals(1, quest.progress());
        quest.start();
        assertEquals(Quest.State.COMPLETED, quest.state());
    }

    @Test
    void completeRequiresReadyState() {
        Quest quest = new Quest(Quest.Id.MUTATION_TRIAL);
        assertThrows(IllegalStateException.class, quest::complete);
        quest.start();
        assertThrows(IllegalStateException.class, quest::complete);
    }

    @Test
    void questMetadataIsAvailable() {
        assertEquals("The Diploma of Ascendance", Quest.Id.DIPLOMA.title());
        assertEquals("Archivist Dehlinger", Quest.Id.DIPLOMA.giver());
        assertTrue(Quest.Id.DIPLOMA.description().contains("Diploma"));
        assertEquals(1, Quest.Id.DIPLOMA.goal());
        assertThrows(NullPointerException.class, () -> new Quest(null));
    }
}
