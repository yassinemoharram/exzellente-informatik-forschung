package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea
/**
 * Calculates the final scores at the end of the game and finds the winner(s).
 *
 * The points a faculty earned by publishing (including the first-publication bonus) are
 * already stored in [Faculty.researchPoints]. This service adds the four end-of-game
 * bonuses (majority, breadth, focus and open research) on top of them.
 *
 * It only reads the game and never changes it.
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
    /**
     * Counts how many published cards of [faculty] belong to the research area [area].
     *
     * @param faculty the faculty whose publication stack is checked
     * @param area the research area to count
     * @return the number of published cards in this area
     */
    private fun publishedCount(faculty: Faculty, area: ResearchArea): Int =
        faculty.publications.count { it.suit == area }
    /**
     * Gives the majority bonus for every research area.
     *
     * In each area, the faculty with the most published cards gets the "most" bonus and the
     * faculty with the second most gets the "second most" bonus. Faculties without published
     * cards in that area get nothing. If several faculties are tied for the most, all of them
     * get the "most" bonus, and the next lower count gets the "second most" bonus.
     *
     * @param faculties all faculties of the game
     * @param scores the scores to add the bonuses to
     */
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
    /**
     * Gives the breadth bonus: a faculty that has published at least one card in every
     * research area gets it, once.
     *
     * @param faculty the faculty to check
     * @return the bonus, or 0 if the faculty has not published in all areas
     */
    private fun breadthBonus(faculty: Faculty): Int =
        if (ResearchArea.entries.all { publishedCount(faculty, it) >= 1 }) BREADTH_BONUS else 0
    /**
     * Gives the focus bonus: a faculty that has published enough cards in at least one
     * research area gets it, once (not once per area).
     *
     * @param faculty the faculty to check
     * @return the bonus, or 0 if no area has enough published cards
     */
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
