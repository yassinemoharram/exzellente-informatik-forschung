
package service

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests the functionality of ActionLogService.
 *
 * Verifies that log entries are stored in the correct order
 * and that registered refreshables are notified when new
 * entries are added.
 */
class ActionLogServiceTest {

    /**
     * Tests that a newly created action log contains no entries.
     */
    @Test
    fun testEmptyLog() {
        val log = ActionLogService()

        assertTrue(log.getEntries().isEmpty())
    }

    /**
     * Tests that a single action can be added to the log.
     *
     * Verifies that the stored entry matches the original message.
     */
    @Test
    fun testAddEntry() {
        val log = ActionLogService()

        log.addEntry("Spieler 1 zieht eine Karte.")

        assertEquals(
            listOf("Spieler 1 zieht eine Karte."),
            log.getEntries()
        )
    }

    /**
     * Tests that multiple actions are stored in chronological order.
     *
     * Verifies that all entries remain available in the order
     * in which they were added.
     */
    @Test
    fun testMultipleEntries() {
        val log = ActionLogService()

        log.addEntry("Spieler 1 zieht eine Karte.")
        log.addEntry("Spieler 2 publiziert drei Karten.")

        assertEquals(
            listOf(
                "Spieler 1 zieht eine Karte.",
                "Spieler 2 publiziert drei Karten."
            ),
            log.getEntries()
        )
    }

    /**
     * Tests that action log entries are preserved across
     * multiple player turns.
     *
     * Verifies the total number of entries and their order.
     */
    @Test
    fun testLogAfterMultipleTurns() {
        val log = ActionLogService()

        log.addEntry("Spieler 1 zieht eine Karte.")
        log.addEntry("Spieler 1 beendet seinen Zug.")
        log.addEntry("Spieler 2 zieht eine Karte.")

        assertEquals(3, log.getEntries().size)

        assertEquals(
            "Spieler 1 zieht eine Karte.",
            log.getEntries()[0]
        )

        assertEquals(
            "Spieler 2 zieht eine Karte.",
            log.getEntries()[2]
        )
    }

    /**
     * Tests that adding a new log entry triggers a refresh notification.
     *
     * Verifies that the registered Refreshable receives
     * the refreshAfterLogEntry callback.
     */
    @Test
    fun testRefreshAfterLogEntry() {
        val log = ActionLogService()

        var refreshCalled = false

        val refreshable = object : Refreshable {
            override fun refreshAfterLogEntry() {
                refreshCalled = true
            }
        }

        log.addRefreshable(refreshable)

        log.addEntry("Spieler 1 zieht eine Karte.")

        assertTrue(refreshCalled)
    }
}
