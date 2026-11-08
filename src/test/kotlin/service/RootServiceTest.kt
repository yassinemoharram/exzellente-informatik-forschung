package service

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals


/**
 * Testet die Registrierung von Refreshables im RootService
 */
class RootServiceTest {

    private lateinit var rootService: RootService

    /**
     * Wird vor jedem Test ausgeführt
      */
    @BeforeTest
    fun setUpGame() {
        rootService = RootService()
    }

    /**
     * überprüft ob ein einzelnes Refreshable bei GameService und PlayerActionService registriert wird
     */
    @Test
    fun testRootServiceSingleRefreshable() {
        val testRefreshable = object : Refreshable {}

        rootService.addRefreshable(testRefreshable)

        val gameRefreshables = mutableListOf<Refreshable>()
        rootService.gameService.onAllRefreshables {
            gameRefreshables.add(this)
        }

        assertEquals(listOf<Refreshable>(testRefreshable), gameRefreshables)

        val playerRefreshables = mutableListOf<Refreshable>()
        rootService.playerActionService.onAllRefreshables {
            playerRefreshables.add(this)
        }

        assertEquals(listOf<Refreshable>(testRefreshable), playerRefreshables)
    }

    /**
     * überprüft dasselbe mit 2 Refreshables
     */
    @Test
    fun testRootServiceMultiRefreshable() {
        val testRefreshable1 = object : Refreshable {}
        val testRefreshable2 = object : Refreshable {}

        rootService.addRefreshables(testRefreshable1, testRefreshable2)

        val gameRefreshables = mutableListOf<Refreshable>()
        rootService.gameService.onAllRefreshables {
            gameRefreshables.add(this)
        }

        assertEquals(
            listOf(testRefreshable1, testRefreshable2),
            gameRefreshables
        )

        val playerRefreshables = mutableListOf<Refreshable>()
        rootService.playerActionService.onAllRefreshables {
            playerRefreshables.add(this)
        }

        assertEquals(
            listOf(testRefreshable1, testRefreshable2),
            playerRefreshables
        )
    }
}