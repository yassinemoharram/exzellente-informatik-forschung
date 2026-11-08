package entity


import java.util.Stack

/**
 * 1 player of the game it is a computer science faculty that does research
 *
 * A faculty has a name, action points for its turn, research points, a hand of cards,
 * four open research stacks (one for each research area) and a pile of published cards
 *
 * @property name the name of the faculty, as entered in the start menu
 */
class Faculty(val name:String){
    /** die verbleibenden Aktionspunkte des Spielers */
    var actionPoints:Int = 0
    /** die research Punkte ,der spieler gesammelt hat */
    var researchPoints:Int = 0

    /** die 4 stapel vor dem Spieler, jeweils eine pro Bereich*/
    val researchActivity : Map<ResearchArea, Stack<ResearchCard>> = ResearchArea.entries.associateWith { Stack() }
    /** aktuelle Karten im Hand */
    val handCards : MutableList<ResearchCard> = mutableListOf()
    /** Cards this faculty has published and that count toward final publication scoring. */
    val publications :MutableList<ResearchCard> = mutableListOf()

    /**
     * Legt eine Karte oben auf den Forschungsstapel ihres bereich
     *
     * @param researchCard die Karte, die abgelegt werden soll
     */
    fun addResearch(researchCard: ResearchCard){
        researchActivity[researchCard.suit]?.push(researchCard)
    }
    /** Resets actionPoints */
    fun resetActionPoints(){
        actionPoints = 2
    }
}