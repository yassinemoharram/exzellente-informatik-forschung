package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import kotlin.test.Test
import kotlin.test.assertEquals

class ScoreServiceTest {

    private val scoreService = ScoreService()

    private fun twoPlayers(): Triple<FacultyGame, Faculty, Faculty> {
        val game = FacultyGame()
        val a = Faculty("A")
        val b = Faculty("B")
        game.faculties.addAll(listOf(a, b))
        return Triple(game, a, b)
    }

    /** Prüft die Mehrheitsboni für die meisten und zweitmeisten Publikationen eines Bereichs. */
    @Test
    fun majorityBonusGoesToMostAndSecondMost() {
        val (game, a, b) = twoPlayers()
        a.publications.addAll(
            listOf(ResearchTopic.TWO, ResearchTopic.THREE, ResearchTopic.FOUR)
                .map { ResearchCard(ResearchArea.AI, it) }
        )
        b.publications.add(ResearchCard(ResearchArea.AI, ResearchTopic.FIVE))

        val scores = scoreService.calculateScores(game)

        assertEquals(5, scores[a])
        assertEquals(2, scores[b])
    }

    @Test
    fun openResearchCardsGiveOnePointEach() {
        val (game, a, _) = twoPlayers()
        a.addResearch(ResearchCard(ResearchArea.SE, ResearchTopic.TWO))
        a.addResearch(ResearchCard(ResearchArea.AI, ResearchTopic.THREE))

        assertEquals(2, scoreService.calculateScores(game)[a])
    }

    @Test
    fun tieGivesTwoWinners() {
        val (game, a, b) = twoPlayers()
        a.researchPoints = 10
        b.researchPoints = 10

        val winners = scoreService.getWinners(scoreService.calculateScores(game))

        assertEquals(listOf(a, b), winners)
    }
    /** Prüft den Breitenbonus für Publikationen in allen vier Forschungsbereichen. */
    @Test
    fun breadthBonusForAllFourAreas() {
        val (game, a, _) = twoPlayers()
        ResearchArea.entries.forEach { a.publications.add(ResearchCard(it, ResearchTopic.TWO)) }

        // 4 areas x 5 (most cards, B has none) + 3 breadth
        assertEquals(23, scoreService.calculateScores(game)[a])
    }

    /** Prüft den Fokusbonus ab acht Publikationen in einem Forschungsbereich. */
    @Test
    fun focusBonusForEightCardsInOneArea() {
        val (game, a, _) = twoPlayers()
        ResearchTopic.entries.take(8).forEach { a.publications.add(ResearchCard(ResearchArea.AI, it)) }

        // 5 for the AI majority + 4 focus
        assertEquals(9, scoreService.calculateScores(game)[a])
    }

    /** Prüft, dass bei Gleichstand beide Spieler den Mehrheitsbonus erhalten. */
    @Test
    fun tiedForMostBothGetFive() {
        val (game, a, b) = twoPlayers()
        listOf(ResearchTopic.TWO, ResearchTopic.THREE).forEach {
            a.publications.add(ResearchCard(ResearchArea.AI, it))
            b.publications.add(ResearchCard(ResearchArea.AI, it))
        }

        val scores = scoreService.calculateScores(game)

        assertEquals(5, scores[a])
        assertEquals(5, scores[b])
    }
}