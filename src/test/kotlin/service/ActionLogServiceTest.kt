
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
