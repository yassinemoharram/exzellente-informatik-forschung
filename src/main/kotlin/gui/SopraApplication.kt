package gui

import service.ScoreService
import entity.FacultyGame
import service.BrettVorbereitung
import service.RootService
import tools.aqua.bgw.core.BoardGameApplication

/**
 * Entry point of the GUI. Owns the RootService and the scenes.
 */
class SopraApplication : BoardGameApplication("SoPra Game") {

    val rootService = RootService()
    private val helloScene = HelloScene(rootService)
    private val resultScene = ResultScene()// US-21
    private val scoreService = ScoreService()
    /**
    private val testPlayer1 = Faculty("Player 1")
    private val testPlayer2 = Faculty("Player 2")
    private val testPlayer3 = Faculty("Player 3")

    private val testScores = mapOf(
        testPlayer1 to 24,
        testPlayer2 to 17,
        testPlayer3 to 24
    )
    private val titleScene = TitleScene {
        showMenuScene(resultScene)
        resultScene.showResult(
            testScores,
            listOf(testPlayer1, testPlayer3) // tests a tie
        )
    }*/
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
     * Result screen caller will be used later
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
        resultScene.newGameButton.onMouseClicked = {
            showMenuScene(mainMenuScene)
        }
        helloScene.onGameEnded = { game ->
            showResults(game)
        }
        /** Once the services notify the GUI (Refreshable in the diagram):*/
        rootService.addRefreshables(helloScene, mainMenuScene)

        showMenuScene(titleScene)

    }
}
