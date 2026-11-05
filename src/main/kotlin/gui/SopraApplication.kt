package gui

import entity.FacultyGame          // US-21
import service.BrettVorbereitung
import service.RootService
import service.ScoreService        // US-21
import tools.aqua.bgw.core.BoardGameApplication

/**
 * Entry point of the GUI. Owns the RootService and the scenes.
 */
class SopraApplication : BoardGameApplication("SoPra Game") {

    val rootService = RootService()
    private val scoreService = ScoreService()   // US-21
    private val helloScene = HelloScene(rootService)
    private val resultScene = ResultScene()     // US-21

    private val mainMenuScene = MainMenuScene(rootService) { names ->
        val preparation = BrettVorbereitung()
        preparation.prepareBoard(names)

        rootService.currentGame = preparation.facultyGame

        helloScene.setPlayerNames(names)
        helloScene.refreshLiteratureCards()
        showGameScene(helloScene)
        hideMenuScene()
        
    }
    private val titleScene = TitleScene {
        showMenuScene(mainMenuScene)
    }
    /**
     * US-21: Calculates the final scores of [game] and shows the result screen.
     * To be called when the game is over
     */
    fun showResults(game: FacultyGame) {
        val scores = scoreService.calculateScores(game)
        resultScene.showResult(scores, scoreService.getWinners(scores))
        showMenuScene(resultScene)
    }

    init {
        /** The EXIT button of the menu was never wired before */
        mainMenuScene.exitButton.onMouseClicked = { exit() }
        resultScene.exitButton.onMouseClicked = { exit() }   // US-21

        /** Once the services notify the GUI (Refreshable in the diagram):*/
        rootService.addRefreshables(helloScene, mainMenuScene)

        showMenuScene(titleScene)

    }
}
