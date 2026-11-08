package entity

import java.util.Stack
/**
 * Everything that belongs to one running game.
 *
 * It holds the draw stack, the discard stack, the central literature and all faculties.
 * It also remembers whose turn it is and how many turns are left in the last round.
 */
class FacultyGame{
    /** Die Position der Fakultät in [faculties], die gerade am Zug ist */
    var facultyAtTurn : Int = 0
    /**
     * Die Anzahl der verbleibenden Zügen in der letzten Runde
     * -1 bedeutet, dass die letzte Runde noch nicht begonnen hat
     */
    var endgameTurnsLeft : Int = -1
    /** Nachziehstapel. */
    val drawStack : Stack<ResearchCard> = Stack()
    /** Der Ablagestapel */
    val discardStack : Stack<ResearchCard> = Stack()
    /**  Zentrale Literatur */
    val centralLiterature : MutableList<ResearchCard> = mutableListOf()
    /**Fakultäten */
    val faculties : MutableList<Faculty> = mutableListOf()
    /**
     * Die nächste Fakultät ist dran und bekommt ihre Aktionspunkte
     * Wenn die letzte Runde beginnt, wird der Zähler für die verbleibenden Züge um 1 verringert
     */
    fun nextFaculty(){
        facultyAtTurn=(facultyAtTurn+1) % faculties.size
        faculties[facultyAtTurn].resetActionPoints()
        if (endgameTurnsLeft >  0) {
            endgameTurnsLeft--
        }



    }
}