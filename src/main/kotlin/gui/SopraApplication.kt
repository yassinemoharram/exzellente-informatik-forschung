package gui


import service.BrettVorbereitung
import service.RootService
import tools.aqua.bgw.core.BoardGameApplication

/**
 * Entry point of the GUI. Owns the RootService and the scenes.
 */
class SopraApplication : BoardGameApplication("SoPra Game") {

    val rootService = RootService()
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

    init {
        /** The EXIT button of the menu was never wired before */
        mainMenuScene.exitButton.onMouseClicked = { exit() }
        resultScene.exitButton.onMouseClicked = { exit() }   // US-21
        resultScene.newGameButton.onMouseClicked = {
            showMenuScene(mainMenuScene)
        }
        /** Once the services notify the GUI (Refreshable in the diagram):*/
        rootService.addRefreshables(helloScene, mainMenuScene)

        showMenuScene(titleScene)

    }
}
