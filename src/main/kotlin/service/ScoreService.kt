package service

import entity.Faculty
import entity.FacultyGame
import entity.ResearchArea

/** Berechnet den Endstand aus Forschungspunkten und den veröffentlichten Karten. */
class ScoreService {

    //its just an easier way to change the bonus numbers
    private companion object {
        const val MOST_CARDS_BONUS = 5
        const val SECOND_MOST_BONUS = 2
        const val BREADTH_BONUS = 3
        const val FOCUS_BONUS = 4
        const val FOCUS_MIN_CARDS = 8
        const val OPEN_CARD_BONUS = 1
    }

    /**
     * it's a fuction that takes the player and gives u his score by mapping it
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
    fun getWinners(scores: Map<Faculty, Int>): List<Faculty> {
        val best = scores.values.maxOrNull() ?: return emptyList()
        return scores.filterValues { it == best }.keys.toList()
    }
    /** Zählt die veröffentlichten Karten eines Spielers in einem Forschungsbereich. */
    private fun publishedCount(faculty: Faculty, area: ResearchArea): Int =
        faculty.publications.count { it.suit == area }

    /** Vergibt Mehrheitsboni anhand der veröffentlichten Karten pro Forschungsbereich. */
    private fun addMajorityBonuses(faculties: List<Faculty>, scores: MutableMap<Faculty, Int>) {
        for (area in ResearchArea.entries) {
            val counts = faculties.associateWith { publishedCount(it, area) }

            val ranking = counts.values.filter { it > 0 }.distinct().sortedDescending()
            val most = ranking.getOrNull(0)
            val second = ranking.getOrNull(1)

            for ((faculty, count) in counts) {
                val bonus = when {
                    count == most -> MOST_CARDS_BONUS
                    count == second -> SECOND_MOST_BONUS
                    else -> 0
                }
                scores[faculty] = scores.getValue(faculty) + bonus
            }
        }
    }

    /** Vergibt den Breitenbonus, wenn ein Spieler in allen Bereichen publiziert hat. */
    private fun breadthBonus(faculty: Faculty): Int =
        if (ResearchArea.entries.all { publishedCount(faculty, it) >= 1 }) BREADTH_BONUS else 0

    /** Vergibt den Fokusbonus ab acht Publikationen in einem Forschungsbereich. */
    private fun focusBonus(faculty: Faculty): Int =
        if (ResearchArea.entries.any { publishedCount(faculty, it) >= FOCUS_MIN_CARDS }) FOCUS_BONUS else 0

    private fun openResearchBonus(faculty: Faculty): Int =
        faculty.researchActivity.values.sumOf { it.size } * OPEN_CARD_BONUS
}
