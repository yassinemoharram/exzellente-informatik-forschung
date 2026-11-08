
package service

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ActionLogServiceTest {

    @Test
    fun testEmptyLog() {
        val log = ActionLogService()

        assertTrue(log.getEntries().isEmpty())
    }

    @Test
    fun testAddEntry() {
        val log = ActionLogService()

        log.addEntry("Spieler 1 zieht eine Karte.")

        assertEquals(
            listOf("Spieler 1 zieht eine Karte."),
            log.getEntries()
        )
    }

    /** Prüft, dass Publikationen gemeinsam mit anderen Aktionen im Log erhalten bleiben. */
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
}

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
