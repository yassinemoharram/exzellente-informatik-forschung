package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
import entity.ResearchCard
import entity.ResearchTopic
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests for [ScoreService].
 *
 * The private methods (published count, majority, breadth, focus and open research bonus)
 * are tested through [ScoreService.calculateScores].
 */
class ScoreServiceTest {

    private val scoreService = ScoreService()

    /** A game with two faculties, A and B. */
    private fun twoPlayers(): Triple<FacultyGame, Faculty, Faculty> {
        val game = FacultyGame()
        val a = Faculty("A")
        val b = Faculty("B")
        game.faculties.addAll(listOf(a, b))
        return Triple(game, a, b)
    }
    /** Puts [count] different published cards of [area] on the publication stack of [faculty]. */
    private fun publish(faculty: Faculty, area: ResearchArea, count: Int) {
        ResearchTopic.entries.take(count).forEach { faculty.publications.add(ResearchCard(area, it)) }
    }
    /** A game with exactly the given faculties. */
    private fun gameWith(vararg faculties: Faculty): FacultyGame {
        val game = FacultyGame()
        game.faculties.addAll(faculties)
        return game
    }
    /**
     * The faculty with the most published cards in an area gets 5 points, the one with the
     * second most gets 2 points.
     */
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
    /**
     * Every card that lies on a research stack and is not published gives 1 point.
     */
    @Test
    fun openResearchCardsGiveOnePointEach() {
        val (game, a, _) = twoPlayers()
        a.addResearch(ResearchCard(ResearchArea.SE, ResearchTopic.TWO))
        a.addResearch(ResearchCard(ResearchArea.AI, ResearchTopic.THREE))

        assertEquals(2, scoreService.calculateScores(game)[a])
    }
    /**
     * Two faculties have the same highest score, so both of them must be winners.
     */
    @Test
    fun tieGivesTwoWinners() {
        val (game, a, b) = twoPlayers()
        a.researchPoints = 10
        b.researchPoints = 10

        val winners = scoreService.getWinners(scoreService.calculateScores(game))

        assertEquals(listOf(a, b), winners)
    }
    /**
     * Only one faculty has the highest score, so only this faculty is the winner.
     */
    @Test
    fun singleWinnerIsReturned() {
        val (_, a, b) = twoPlayers()

        val winners = scoreService.getWinners(mapOf(a to 12, b to 9))

        assertEquals(listOf(a), winners)
    }
    /**
     * If there are no scores at all, there is nobody who could win.
     */
    @Test
    fun noScoresGiveNoWinners() {
        assertTrue(scoreService.getWinners(emptyMap()).isEmpty())
    }
    /**
     * If everybody has 0 points, everybody shares the highest score and so everybody wins.
     */
    @Test
    fun everybodyWinsIfAllScoresAreZero() {
        val (_, a, b) = twoPlayers()

        assertEquals(listOf(a, b), scoreService.getWinners(mapOf(a to 0, b to 0)))
    }

    /**
     * A game without any faculties has no scores, and calculating them must not crash.
     */
    @Test
    fun gameWithoutFacultiesGivesNoScores() {
        assertTrue(scoreService.calculateScores(FacultyGame()).isEmpty())
    }

    /**
     * Without any cards on the table, the score is just the research points collected
     * during the game (the points from publishing).
     */
    @Test
    fun researchPointsAreTheStartingScore() {
        val (game, a, b) = twoPlayers()
        a.researchPoints = 7
        b.researchPoints = 3

        val scores = scoreService.calculateScores(game)

        assertEquals(7, scores[a])
        assertEquals(3, scores[b])
    }

    /**
     * All four bonuses are given to the same faculty and added to its research points:
     * 10 research points, 4 majorities (+5 each), breadth (+3), focus (+4) and
     * 2 open research cards (+1 each) make 39 points.
     */
    @Test
    fun allBonusesAreAddedTogether() {
        val (game, a, _) = twoPlayers()
        a.researchPoints = 10
        publish(a, ResearchArea.AI, 8)                 // majority +5, focus +4
        publish(a, ResearchArea.IT_SECURITY, 1)        // majority +5
        publish(a, ResearchArea.SE, 1)                 // majority +5
        publish(a, ResearchArea.THEORETICAL, 1)        // majority +5, breadth +3
        a.addResearch(ResearchCard(ResearchArea.AI, ResearchTopic.ACE))    // open +1
        a.addResearch(ResearchCard(ResearchArea.SE, ResearchTopic.ACE))    // open +1

        // 10 + 4 x 5 + 3 + 4 + 2
        assertEquals(39, scoreService.calculateScores(game)[a])
    }


    /**
     * With three faculties, only the first and the second place get a bonus.
     * The faculty in third place gets nothing.
     */
    @Test
    fun thirdPlaceGetsNoMajorityBonus() {
        val a = Faculty("A")
        val b = Faculty("B")
        val c = Faculty("C")
        publish(a, ResearchArea.AI, 3)
        publish(b, ResearchArea.AI, 2)
        publish(c, ResearchArea.AI, 1)

        val scores = scoreService.calculateScores(gameWith(a, b, c))

        assertEquals(5, scores[a])
        assertEquals(2, scores[b])
        assertEquals(0, scores[c])
    }
    /**
     * If two faculties are tied for the most cards, the next lower count still gets the
     * 2 points for the second most. (This is our reading of the rules, which do not
     * describe ties.)
     */
    @Test
    fun tieForMostGivesNextLowerCountTheSecondBonus() {
        val a = Faculty("A")
        val b = Faculty("B")
        val c = Faculty("C")
        publish(a, ResearchArea.AI, 2)
        publish(b, ResearchArea.AI, 2)
        publish(c, ResearchArea.AI, 1)

        val scores = scoreService.calculateScores(gameWith(a, b, c))

        assertEquals(5, scores[a])
        assertEquals(5, scores[b])
        assertEquals(2, scores[c])
    }
    /**
     * If nobody has published a card, nobody gets a majority bonus.
     * Having 0 cards must never count as "the most".
     */
    @Test
    fun nobodyGetsMajorityBonusWithoutPublishedCards() {
        val (game, a, b) = twoPlayers()

        val scores = scoreService.calculateScores(game)

        assertEquals(0, scores[a])
        assertEquals(0, scores[b])
    }
    /**
     * The majority is decided for every research area on its own. A leads in AI and
     * B leads in SE, so both get 5 points for one area and 2 points for the other.
     */
    @Test
    fun majorityIsCalculatedForEveryAreaSeparately() {
        val (game, a, b) = twoPlayers()
        publish(a, ResearchArea.AI, 2)    // A leads in AI
        publish(b, ResearchArea.AI, 1)
        publish(a, ResearchArea.SE, 1)
        publish(b, ResearchArea.SE, 2)    // B leads in SE

        val scores = scoreService.calculateScores(game)

        // each: 5 (most in one area) + 2 (second most in the other area)
        assertEquals(7, scores[a])
        assertEquals(7, scores[b])
    }


    /**
     * A faculty that has published cards in all four research areas gets the breadth
     * bonus of 3 points (on top of the 5 points for each area it leads).
     */
    @Test
    fun breadthBonusForAllFourAreas() {
        val (game, a, _) = twoPlayers()
        ResearchArea.entries.forEach { a.publications.add(ResearchCard(it, ResearchTopic.TWO)) }

        // 4 areas x 5 (most cards, B has none) + 3 breadth
        assertEquals(23, scoreService.calculateScores(game)[a])
    }
    /**
     * Published cards in only three of the four areas are not enough for the breadth
     * bonus. Only the three majority bonuses are given.
     */
    @Test
    fun noBreadthBonusWithOnlyThreeAreas() {
        val (game, a, _) = twoPlayers()
        publish(a, ResearchArea.AI, 1)
        publish(a, ResearchArea.SE, 1)
        publish(a, ResearchArea.IT_SECURITY, 1)

        // only 3 x 5 for the majorities, no breadth bonus
        assertEquals(15, scoreService.calculateScores(game)[a])
    }

    /**
     * Eight published cards in one research area give the focus bonus of 4 points
     * (on top of the 5 points for leading in that area).
     */
    @Test
    fun focusBonusForEightCardsInOneArea() {
        val (game, a, _) = twoPlayers()
        ResearchTopic.entries.take(8).forEach { a.publications.add(ResearchCard(ResearchArea.AI, it)) }

        // 5 for the AI majority + 4 focus
        assertEquals(9, scoreService.calculateScores(game)[a])
    }
    /**
     * If two faculties are tied for the most published cards in an area, both of them
     * get the 5 points.
     */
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
    /**
     * Seven published cards are one card too few: there is no focus bonus, only the
     * majority bonus.
     */
    @Test
    fun noFocusBonusWithSevenCards() {
        val (game, a, _) = twoPlayers()
        publish(a, ResearchArea.AI, 7)

        // only the 5 for the AI majority
        assertEquals(5, scoreService.calculateScores(game)[a])
    }

    /**
     * Even with eight or more cards in two different areas, the focus bonus is only given
     * once. (This is our reading of the rules.)
     */
    @Test
    fun focusBonusIsGivenOnlyOnce() {
        val (game, a, _) = twoPlayers()
        publish(a, ResearchArea.AI, 8)
        publish(a, ResearchArea.SE, 8)

        // 2 x 5 for the majorities + 4 focus (once, not twice)
        assertEquals(14, scoreService.calculateScores(game)[a])
    }

    /**
     * The cards on all four research stacks are counted, not only on one of them.
     */
    @Test
    fun openResearchCountsAllFourStacks() {
        val (game, a, _) = twoPlayers()
        ResearchArea.entries.forEach { a.addResearch(ResearchCard(it, ResearchTopic.TWO)) }

        assertEquals(4, scoreService.calculateScores(game)[a])
    }
    /**
     * Cards in the hand are not laid out on the table, so they give no points.
     * (This is our reading of the rules.)
     */
    @Test
    fun handCardsGiveNoOpenResearchPoints() {
        val (game, a, _) = twoPlayers()
        a.handCards.add(ResearchCard(ResearchArea.AI, ResearchTopic.TWO))

        assertEquals(0, scoreService.calculateScores(game)[a])
    }
}