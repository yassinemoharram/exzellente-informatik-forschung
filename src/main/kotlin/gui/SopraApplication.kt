package gui

import service.RootService
import tools.aqua.bgw.core.BoardGameApplication
import service.BrettVorbereitung

/**
 * Entry point of the GUI. Owns the RootService and the two existing scenes
 * (future: ResultScene, see class diagram).
 */
class SopraApplication : BoardGameApplication("SoPra Game") {

    val rootService = RootService()
    private val helloScene = HelloScene(rootService)


    private val mainMenuScene = MainMenuScene(rootService) { names ->

        //Das Spiel mit den Spielern und Karten vorbereiten
        val preparation = BrettVorbereitung()
        preparation.prepareBoard(names)

        //Das vorbereitete Spiel im RootService speichern
        rootService.currentGame = preparation.facultyGame

        //Spieler auf dem Spielfeld anzeigen
        helloScene.setPlayerNames(names)
        helloScene.refreshLiteratureCards()

        showGameScene(helloScene)
        hideMenuScene()
    }


    init {
        // The EXIT button of the menu was never wired before.
        mainMenuScene.exitButton.onMouseClicked = { exit() }

        // Once the services notify the GUI (Refreshable in the diagram):
        rootService.addRefreshables(helloScene, mainMenuScene)

        showMenuScene(mainMenuScene)
    }

}
