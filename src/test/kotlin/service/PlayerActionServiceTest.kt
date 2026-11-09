

package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

/**
 * Tests for the "Use Literature" action in PlayerActionService.
 * Verifies successful execution, action point requirements,
 * card selection, and preservation of the game state after invalid actions.
 */
class PlayerActionServiceTest {

    /**
    * Prüft Kosten, Kartenverschiebung, Punkte,
    * Logeintrag und Anzeigeaktualisierung.
    */
    @Test
    fun publishMovesCardsAwardsPointsAndWritesToLog() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.actionPoints = 2
        game.faculties.add(faculty)

        val cards = listOf(
            ResearchCard(ResearchArea.AI, ResearchTopic.ACE),
            ResearchCard(ResearchArea.AI, ResearchTopic.TWO),
            ResearchCard(ResearchArea.AI, ResearchTopic.THREE)
        )
        cards.forEach(faculty::addResearch)
        rootService.currentGame = game

        var refreshCalled = false
        rootService.addRefreshable(object : Refreshable {
            override fun refreshAfterPublication() {
                refreshCalled = true
            }
        })
        rootService.addRefreshable(object : Refreshable {})

        rootService.playerActionService.kartePublizieren(ResearchArea.AI)

        assertTrue(faculty.researchActivity.getValue(ResearchArea.AI).isEmpty())
        assertEquals(cards, faculty.publications)
        assertEquals(6, faculty.researchPoints)
        assertEquals(0, faculty.actionPoints)
        assertEquals(
            listOf("Spieler 1 hat im Bereich AI 3 Karten publiziert."),
            rootService.actionLogService.getEntries()
        )
        assertTrue(refreshCalled)
    }

    /** Bei einem leeren Forschungsstapel bleiben Karten und Aktionslog unverändert. */
    @Test
    fun publishWithEmptyResearchAreaDoesNotWriteToLog() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.actionPoints = 2
        game.faculties.add(faculty)
        rootService.currentGame = game

        rootService.playerActionService.kartePublizieren(ResearchArea.AI)

        assertEquals(2, faculty.actionPoints)
        assertTrue(faculty.publications.isEmpty())
        assertTrue(rootService.actionLogService.getEntries().isEmpty())
    }

    /** Mit nur einer Karte kann nicht publiziert werden. */
    @Test
    fun publishWithOnlyOneCardDoesNotChangeGameState() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.actionPoints = 2
        val card = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        faculty.addResearch(card)
        game.faculties.add(faculty)
        rootService.currentGame = game
        rootService.addRefreshable(object : Refreshable {})

        rootService.playerActionService.kartePublizieren(ResearchArea.AI)

        assertEquals(2, faculty.actionPoints)
        assertEquals(listOf(card), faculty.researchActivity.getValue(ResearchArea.AI))
        assertTrue(faculty.publications.isEmpty())
        assertEquals(0, faculty.researchPoints)
        assertTrue(rootService.actionLogService.getEntries().isEmpty())
    }

    /** Forschung ist erst möglich, wenn zwei Karten desselben Bereichs im Forschungsstapel liegen. */
    @Test
    fun hasResearchToPublishRequiresTwoCardsOfSameArea() {
        val rootService = RootService()
        val faculty = Faculty("Spieler 1")
        faculty.addResearch(ResearchCard(ResearchArea.AI, ResearchTopic.ACE))

        assertFalse(rootService.playerActionService.hasResearchToPublish(faculty))

        faculty.addResearch(ResearchCard(ResearchArea.IT_SECURITY, ResearchTopic.TWO))
        assertFalse(rootService.playerActionService.hasResearchToPublish(faculty))

        faculty.addResearch(ResearchCard(ResearchArea.AI, ResearchTopic.THREE))
        assertTrue(rootService.playerActionService.hasResearchToPublish(faculty))
    }

    /** Karten mit einem anderen Suit zählen nicht für die Mindestanzahl und werden nicht publiziert. */
    @Test
    fun publishRequiresTwoCardsOfSelectedSuit() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.actionPoints = 2
        val firstAiCard = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        val otherSuitCard = ResearchCard(ResearchArea.IT_SECURITY, ResearchTopic.TWO)
        faculty.researchActivity.getValue(ResearchArea.AI).push(firstAiCard)
        faculty.researchActivity.getValue(ResearchArea.AI).push(otherSuitCard)
        game.faculties.add(faculty)
        rootService.currentGame = game

        rootService.playerActionService.kartePublizieren(ResearchArea.AI)

        assertEquals(2, faculty.actionPoints)
        assertTrue(faculty.publications.isEmpty())

        val secondAiCard = ResearchCard(ResearchArea.AI, ResearchTopic.THREE)
        faculty.researchActivity.getValue(ResearchArea.AI).push(secondAiCard)
        rootService.playerActionService.kartePublizieren(ResearchArea.AI)

        assertEquals(0, faculty.actionPoints)
        assertEquals(listOf(firstAiCard, secondAiCard), faculty.publications)
        assertEquals(listOf(otherSuitCard), faculty.researchActivity.getValue(ResearchArea.AI))
        assertEquals(4, faculty.researchPoints)
    }

    /** Prüft die Punktestufen für Publikationen einschließlich des Erstpublikationsbonus. */
    @Test
    fun publishAwardsPointsBasedOnPublishedCardCount() {
        val expectedPointsByCardCount = mapOf(
            2 to 4,
            3 to 6,
            4 to 8,
            5 to 10,
            6 to 10
        )

        expectedPointsByCardCount.forEach { (cardCount, expectedPoints) ->
            val rootService = RootService()
            val game = FacultyGame()
            val faculty = Faculty("Spieler 1")
            faculty.actionPoints = 2
            game.faculties.add(faculty)
            List(cardCount) {
                ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
            }.forEach(faculty::addResearch)
            rootService.currentGame = game

            rootService.playerActionService.kartePublizieren(ResearchArea.AI)

            assertEquals(expectedPoints, faculty.researchPoints)
        }
    }

    /** Bei zu wenigen Aktionspunkten bleiben Forschungsstapel, Punkte und Aktionslog unverändert. */
    @Test
    fun publishWithInsufficientActionPointsDoesNotWriteToLog() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.actionPoints = 1
        val card = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        faculty.addResearch(card)
        game.faculties.add(faculty)
        rootService.currentGame = game
        rootService.addRefreshable(object : Refreshable {})

        rootService.playerActionService.kartePublizieren(ResearchArea.AI)

        assertEquals(1, faculty.actionPoints)
        assertEquals(listOf(card), faculty.researchActivity.getValue(ResearchArea.AI))
        assertTrue(faculty.publications.isEmpty())
        assertTrue(rootService.actionLogService.getEntries().isEmpty())
    }

    /**
    * Tests the successful execution of the "Use Literature" action.
    * Verifies that the selected card is removed from the central literature,
    * added to the corresponding research stack, and costs two action points.
    */
    @Test
    fun testUseLiterature() {
        val rootService = RootService()
        val game = FacultyGame()

        val faculty = Faculty("Spieler 1")
        faculty.resetActionPoints()

        game.faculties.add(faculty)

        val card = ResearchCard(
            ResearchArea.AI,
            ResearchTopic.ACE
        )

        game.centralLiterature.add(card)
        rootService.currentGame = game
        rootService.addRefreshable(object : Refreshable {})

        rootService.playerActionService.useLiterature(0)

        assertTrue(game.centralLiterature.isEmpty())
        assertEquals(0, faculty.actionPoints)
        assertEquals(card, faculty.researchActivity[ResearchArea.AI]?.peek())
    }

    /**
     * Tests that "Use Literature" is rejected when the player
     * has fewer than two action points.
     * Verifies that an IllegalArgumentException is thrown and
     * the game state remains unchanged.
     */
    @Test
    fun testNotEnoughActionPoints() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")

        faculty.actionPoints = 1
        game.faculties.add(faculty)

        val card = ResearchCard(
            ResearchArea.AI,
            ResearchTopic.ACE
        )

        game.centralLiterature.add(card)
        rootService.currentGame = game

        assertThrows(IllegalArgumentException::class.java) {
            rootService.playerActionService.useLiterature(0)
        }

        // Bei fehlgeschlagener Aktion darf sich nichts ändern.
        assertEquals(1, faculty.actionPoints)
        assertEquals(1, game.centralLiterature.size)
        assertTrue(faculty.researchActivity.getValue(ResearchArea.AI).isEmpty())
    }

    /**
     * Tests that "Use Literature" cannot be performed
     * when the central literature is empty.
     * Verifies that the action throws an IllegalArgumentException
     * without changing the player's action points or research stacks.
     */
    @Test
    fun testEmptyCentralLiterature() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")

        faculty.resetActionPoints()
        game.faculties.add(faculty)
        rootService.currentGame = game

        // Die zentrale Literatur ist leer.
        assertTrue(game.centralLiterature.isEmpty())

        // Die Aktion darf nicht ausgeführt werden.
        assertThrows(IllegalArgumentException::class.java) {
            rootService.playerActionService.useLiterature(0)
        }

        // Die Aktionspunkte bleiben unverändert.
        assertEquals(2, faculty.actionPoints)
        assertTrue(faculty.researchActivity.values.all { it.isEmpty() })
    }

    /**
     * Tests that remaining literature cards shift left
     * after a card is removed from the middle of the central literature.
     * Verifies that the order of the remaining cards is preserved
     * and the selected card is moved to the correct research stack.
     */
    @Test
    fun testRemainingLiteratureCardsShiftLeft() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.resetActionPoints()
        game.faculties.add(faculty)

        val card1 = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        val card2 = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        val card3 = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)

        game.centralLiterature.addAll(listOf(card1, card2, card3))
        rootService.currentGame = game

        // Die mittlere Karte verwenden.
        rootService.playerActionService.useLiterature(1)

        // Die übrigen Karten rücken nach links.
        assertEquals(2, game.centralLiterature.size)
        assertSame(card1, game.centralLiterature[0])
        assertSame(card3, game.centralLiterature[1])

        // Die ausgewählte Karte liegt auf dem Forschungsstapel.
        assertSame(card2, faculty.researchActivity[ResearchArea.AI]?.peek())
    }

    /**
     * Tests that an invalid central literature index is rejected.
     * Verifies that an IllegalArgumentException is thrown
     * and the player's action points, literature cards,
     * and research stacks remain unchanged.
     */
    @Test
    fun testInvalidLiteratureIndex() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.resetActionPoints()
        game.faculties.add(faculty)

        val card = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        game.centralLiterature.add(card)
        rootService.currentGame = game

        // Es gibt nur die Kartenposition 0, nicht 5.
        assertThrows(IllegalArgumentException::class.java) {
            rootService.playerActionService.useLiterature(5)
        }

        // Der Spielzustand darf sich nicht verändern.
        assertEquals(2, faculty.actionPoints)
        assertEquals(1, game.centralLiterature.size)
        assertSame(card, game.centralLiterature[0])
        assertTrue(faculty.researchActivity.values.all { it.isEmpty() })
    }

    /**
     * Fehlende Spiele werden bei Aktionen mit Fehlermeldung abgelehnt;
     * Aktionen ohne Fehlermeldungs-API werfen weiterhin eine Exception.
     */
    @Test
    fun actionsWithoutGameAreRejectedAndReported() {
        val rootService = RootService()
        var errorMessage: String? = null
        rootService.addRefreshables(
            object : Refreshable {},
            object : Refreshable {
                override fun meldeFehler(message: String) {
                    errorMessage = message
                }
            }
        )
        val service = rootService.playerActionService
        val card = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)

        service.neueIdeenGewinnen()
        assertEquals("Es wurde noch kein Spiel gestartet.", errorMessage)

        service.kartePublizieren(ResearchArea.AI)
        assertEquals("Es wurde noch kein Spiel gestartet.", errorMessage)
        assertNull(service.starteStrategieAnpassen(card))
        assertEquals("Es wurde noch kein Spiel gestartet.", errorMessage)
        assertFalse(service.beendeStrategieAnpassen(card))
        assertEquals("Es wurde noch kein Spiel gestartet.", errorMessage)
        assertFalse(service.istStrategieAnpassenAktiv())

        assertThrows(IllegalStateException::class.java) {
            service.useLiterature(0)
        }
        assertThrows(IllegalStateException::class.java) {
            service.discardCard(card)
        }

        val game = FacultyGame()
        game.faculties.add(Faculty("Spieler 1"))
        game.faculties.add(Faculty("Spieler 2"))
        rootService.currentGame = game
        assertFalse(service.beendeStrategieAnpassen(card))
        assertEquals("Strategie anpassen wurde noch nicht gestartet.", errorMessage)
    }

    /**
     * Strategie anpassen verhindert konkurrierende Aktionen, lehnt ungültige
     * Karten- und Aktionspunktzustände ab und lässt sich anschließend beenden.
     */
    @Test
    fun strategyLifecycleRejectsInvalidActionsAndCompletes() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.resetActionPoints()
        game.faculties.add(faculty)
        game.faculties.add(Faculty("Spieler 2"))
        rootService.currentGame = game
        val handCard = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        val drawnCards = listOf(
            ResearchCard(ResearchArea.SE, ResearchTopic.TWO),
            ResearchCard(ResearchArea.SE, ResearchTopic.THREE)
        )
        faculty.handCards.add(handCard)
        drawnCards.forEach(game.drawStack::push)
        var errorMessage: String? = null
        rootService.addRefreshables(
            object : Refreshable {},
            object : Refreshable {
                override fun meldeFehler(message: String) {
                    errorMessage = message
                }
            }
        )
        val service = rootService.playerActionService

        assertEquals(drawnCards.reversed(), service.starteStrategieAnpassen(handCard))
        assertNull(service.starteStrategieAnpassen(handCard))
        assertEquals("Strategie anpassen läuft bereits.", errorMessage)
        service.useLiterature(0)
        service.kartePublizieren(ResearchArea.AI)
        service.neueIdeenGewinnen()
        assertEquals("Bitte zuerst Strategie anpassen beenden.", errorMessage)
        assertFalse(service.beendeStrategieAnpassen(handCard))
        assertEquals("Bitte wähle eine der zwei gezogenen Karten aus.", errorMessage)

        faculty.actionPoints = 0
        assertFalse(service.beendeStrategieAnpassen(drawnCards.last()))
        assertEquals("Nicht genug AP vorhanden.", errorMessage)
        faculty.actionPoints = 2
        assertTrue(service.beendeStrategieAnpassen(drawnCards.first()))
        assertTrue(faculty.handCards.contains(drawnCards.last()))
        assertFalse(faculty.handCards.contains(drawnCards.first()))
        assertFalse(service.istStrategieAnpassenAktiv())
    }

    /**
     * Strategie anpassen lehnt fehlende Handkarten und einen zu kleinen
     * Nachziehstapel ab, ohne den Spielzustand zu verändern.
     */
    @Test
    fun startingStrategyRequiresHandCardAndTwoDrawCards() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.resetActionPoints()
        game.faculties.add(faculty)
        game.faculties.add(Faculty("Spieler 2"))
        rootService.currentGame = game
        var errorMessage: String? = null
        rootService.addRefreshable(object : Refreshable {
            override fun meldeFehler(message: String) {
                errorMessage = message
            }
        })
        val service = rootService.playerActionService
        val handCard = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)

        assertNull(service.starteStrategieAnpassen(handCard))
        assertEquals("Bitte wähle eine Handkarte aus.", errorMessage)

        faculty.handCards.add(handCard)
        game.drawStack.push(ResearchCard(ResearchArea.SE, ResearchTopic.TWO))
        assertNull(service.starteStrategieAnpassen(handCard))
        assertEquals("Nicht genug Karten im Nachziehstapel.", errorMessage)
        assertEquals(listOf(handCard), faculty.handCards)
        assertTrue(game.discardStack.isEmpty())
    }

    /**
     * Forschung verschiebt die Handkarte, ersetzt die älteste zentrale
     * Literaturkarte, startet die Endphase und benachrichtigt alle Callbacks.
     */
    @Test
    fun advanceResearchUpdatesFullLiteratureAndNotifiesRefreshables() {
        val rootService = RootService()
        val game = FacultyGame()
        val faculty = Faculty("Spieler 1")
        faculty.resetActionPoints()
        game.faculties.add(faculty)
        game.faculties.add(Faculty("Spieler 2"))
        rootService.currentGame = game
        val playedCard = ResearchCard(ResearchArea.AI, ResearchTopic.ACE)
        faculty.handCards.add(playedCard)
        val oldLiterature = List(6) { index ->
            ResearchCard(ResearchArea.SE, ResearchTopic.entries[index])
        }
        game.centralLiterature.addAll(oldLiterature)
        val replacement = ResearchCard(ResearchArea.IT_SECURITY, ResearchTopic.KING)
        game.drawStack.push(replacement)
        rootService.addRefreshable(object : Refreshable {})

        rootService.playerActionService.advanceResearch(playedCard)

        assertTrue(faculty.handCards.isEmpty())
        assertEquals(listOf(playedCard), faculty.researchActivity.getValue(ResearchArea.AI))
        assertEquals(oldLiterature.drop(1) + replacement, game.centralLiterature)
        assertEquals(oldLiterature.first(), game.discardStack.peek())
        assertEquals(1, faculty.actionPoints)
        assertEquals(1, game.endgameTurnsLeft)
    }
}
