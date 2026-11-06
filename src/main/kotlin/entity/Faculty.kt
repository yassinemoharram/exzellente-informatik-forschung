package entity


import java.util.Stack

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
    fun addResearch(researchCard: ResearchCard):Unit{
        researchActivity[researchCard.suit]?.push(researchCard)
    }
    /** Resets actionPoints */
    fun resetActionPoints():Unit{
        actionPoints = 2
    }
}