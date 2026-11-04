package service

import entity.Faculty
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BrettVorbereitungTest {

    @Test
    fun generateDeckCreatesEveryCardInEnumOrder() {
        val preparation = BrettVorbereitung()
        val expectedDeck = ResearchArea.entries.flatMap { area ->
            ResearchTopic.entries.map { topic -> ResearchCard(area, topic) }
        }

        assertEquals(52, preparation.generateDeck().size)
        assertEquals(expectedDeck, preparation.generateDeck())
        assertEquals(expectedDeck.size, preparation.generateDeck().toSet().size)
    }

    @Test
    fun shuffleDeckPreservesCardsAndDoesNotChangeOriginalDeck() {
        val preparation = BrettVorbereitung()
        val deck = preparation.generateDeck()
        val originalDeck = deck.toList()

        val shuffledDeck = preparation.shuffleDeck(deck)

        assertEquals(originalDeck, deck)
        assertEquals(originalDeck.size, shuffledDeck.size)
        assertEquals(originalDeck.toSet(), shuffledDeck.toSet())
    }

    @Test
    fun prepareBoardCreatesFacultiesDealsFiveCardsAndKeepsRemainingCards() {
        val preparation = BrettVorbereitung()

        preparation.prepareBoard(listOf("Ada", "Grace"))

        val faculties = preparation.facultyGame.faculties
        assertEquals(listOf("Ada", "Grace"), faculties.map(Faculty::name))
        assertEquals(listOf(5, 5), faculties.map { it.handCards.size })
        //36 Karten bleiben nach dem Austeilen und der zentralen Literatur übrig
        assertEquals(36, preparation.facultyGame.drawStack.size)


        // Alle Karten zählen(Handkarten, Nachziehstapel und zentrale Literatur)
        val dealtAndUndealtCards = faculties.flatMap { it.handCards } +
                preparation.facultyGame.drawStack +
                preparation.facultyGame.centralLiterature

        assertEquals(52, dealtAndUndealtCards.size)
        assertEquals(52, dealtAndUndealtCards.toSet().size)

    }

    @Test
    fun prepareBoardRejectsEmptyPlayerList() {
        val preparation = BrettVorbereitung()

        assertFailsWith<IllegalArgumentException> {
            preparation.prepareBoard(emptyList())
        }
    }

    @Test
    fun prepareBoardRejectsMorePlayersThanAvailableCardsAllow() {
        val preparation = BrettVorbereitung()

        assertFailsWith<IllegalArgumentException> {
            preparation.prepareBoard((1..11).map { "Player $it" })
        }
    }
}
