package gui

import service.RootService
import tools.aqua.bgw.core.BoardGameApplication

/**
 * Entry point of the GUI. Owns the RootService and the two existing scenes
 * (future: ResultScene, see class diagram).
 */
class SopraApplication : BoardGameApplication("SoPra Game") {

    val rootService = RootService()
    private val helloScene = HelloScene()

    private val mainMenuScene = MainMenuScene(rootService) { names ->
        helloScene.setPlayerNames(names)
        showGameScene(helloScene)
        hideMenuScene()
    }

    init {
        // The EXIT button of the menu was never wired before.
        mainMenuScene.exitButton.onMouseClicked = { exit() }

        // Once the services notify the GUI (Refreshable in the diagram):
        // rootService.addRefreshables(helloScene, mainMenuScene)

        showMenuScene(mainMenuScene)
    }
}
