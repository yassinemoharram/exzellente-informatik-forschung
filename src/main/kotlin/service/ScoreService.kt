package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
/**
 * Calculates the final scores of a finished game and finds the winner(s).
 *
 * The score of a faculty is made up of:
 * - the research points it collected by publishing,
 * - a majority bonus for every research area (most / second most published cards),
 * - a breadth bonus for publishing in all four research areas,
 * - a focus bonus for publishing many cards in one research area,
 * - an open research bonus for every card still lying on its research stacks.
 *
 * The service only reads the game and changes nothing in it. The bonus values are
 * defined in one place, in the companion object.
 *
 * @see calculateScores
 * @see getWinners
 */
class ScoreService {



    /**
     * Calculates the final score of every faculty.
     *
     * A faculty starts with the points it collected by publishing. Then the majority bonus
     * is added for every research area, and after that the breadth, focus and open research
     * bonuses.
     *
     * @param game the finished game
     * @return the total score of every faculty, in the order of [FacultyGame.faculties]
     */
    fun calculateScores(game: FacultyGame): Map<Faculty, Int> {
        val faculties = game.faculties
        val scores = faculties.associateWith { it.researchPoints }.toMutableMap()

        addMajorityBonuses(faculties, scores)

        for (faculty in faculties) {
            scores[faculty] = scores.getValue(faculty) +
                    breadthBonus(faculty) +
                    focusBonus(faculty) +
                    openResearchBonus(faculty)
        }
        return scores
    }
    /**
     * Finds the winner(s): all faculties that have the highest score.
     *
     * If several faculties share the highest score, all of them are winners (a tie).
     *
     * @param scores the total scores, as returned by [calculateScores]
     * @return the winners, or an empty list if there are no scores at all
     */
    fun getWinners(scores: Map<Faculty, Int>): List<Faculty> {
        val best = scores.values.maxOrNull() ?: return emptyList()
        return scores.filterValues { it == best }.keys.toList()
    }
    /**counts publish*/
    private fun publishedCount(faculty: Faculty, area: ResearchArea): Int =
        faculty.publications.count { it.suit == area }
    /** majority bonus */
    private fun addMajorityBonuses(faculties: List<Faculty>, scores: MutableMap<Faculty, Int>) {
        for (area in ResearchArea.entries) {
            val counts = faculties.associateWith { publishedCount(it, area) }

            val ranking = counts.values.filter { it > 0 }.distinct().sortedDescending()
            val most = ranking.getOrNull(0)
            val second = ranking.getOrNull(1)

            for ((faculty, count) in counts) {
                val bonus = when (count) {
                    most -> MOST_CARDS_BONUS
                    second -> SECOND_MOST_BONUS
                    else -> 0
                }
                scores[faculty] = scores.getValue(faculty) + bonus
            }
        }
    }
    /** breadthbonus */
    private fun breadthBonus(faculty: Faculty): Int =
        if (ResearchArea.entries.all { publishedCount(faculty, it) >= 1 }) BREADTH_BONUS else 0
    /** focus bonus */
    private fun focusBonus(faculty: Faculty): Int =
        if (ResearchArea.entries.any { publishedCount(faculty, it) >= FOCUS_MIN_CARDS }) FOCUS_BONUS else 0
    /**
     * Gives the open research bonus: one point for every card that still lies on one of the
     * faculty's research stacks. Hand cards and published cards do not count.
     *
     * @param faculty the faculty to check
     * @return the number of cards on the four research stacks, times the bonus per card
     */
    private fun openResearchBonus(faculty: Faculty): Int =
        faculty.researchActivity.values.sumOf { it.size } * OPEN_CARD_BONUS

    /**
     * The bonus values from the rules. Kept in one place, so they are easy to change.
     */
    private companion object {
        const val MOST_CARDS_BONUS = 5
        const val SECOND_MOST_BONUS = 2
        const val BREADTH_BONUS = 3
        const val FOCUS_BONUS = 4
        const val FOCUS_MIN_CARDS = 8
        const val OPEN_CARD_BONUS = 1
    }
}
