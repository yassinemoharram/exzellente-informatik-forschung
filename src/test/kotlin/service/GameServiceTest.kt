package service


import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

import kotlin.test.assertFailsWith

class GameServiceTest {

    // testDrawCard() Überprüft ob das Ziehen einer Karte richtig funktioniert
    @Test
    fun testDrawCard() {
        val rootService = RootService()
        val game = FacultyGame()
        rootService.currentGame = game

        // Test wie im War Beispiel(Spielzustand vorbereiten und Ergebnis prüfen)
        // wir legen hier extra eine Testkarte auf den Nachziehstapel um das Spiel vorzubereiten
        val card = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        game.drawStack.push(card)

        // Zieht genau diese Karte über unseren GameService
        val drawnCard = rootService.gameService.drawCard()

        //prüft ob uns die Methode auch wirklich unsere reingelegte Testkarte zurückgibt
        assertEquals(card, drawnCard)
        // Prüft ob die Karte auch aus dem Stapel entfernt wurde (der Stapel muss jetzt leer sein )
        assertTrue(game.drawStack.isEmpty())
    }

    // überprüft was passiert, wenn man von einem leeren Stapel ziehen will
    @Test
    fun testDrawCardEmptyStack() {
        val rootService = RootService()
        val game = FacultyGame()
        rootService.currentGame = game

        //assertFailsWith schaut nach, ob der Code in den Klammern wie erwartet abstürzt
        // Der Test ist nur erfolgreich, wenn drawCard() wegen dem leeren Stapel eine IllegalStateException auslöst
        assertFailsWith<IllegalStateException> {
            rootService.gameService.drawCard()
        }


    }


}