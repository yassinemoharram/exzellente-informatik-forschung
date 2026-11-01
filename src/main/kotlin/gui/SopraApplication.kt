package gui

import service.RootService
import tools.aqua.bgw.core.BoardGameApplication

class SopraApplication : BoardGameApplication("SoPra Game") {

    val rootService = RootService()
    private val helloScene = HelloScene()

    private val mainMenuScene = MainMenuScene(rootService) {names ->
        helloScene.setPlayerNames(names)
        showGameScene(helloScene)
        hideMenuScene()
    }

    init {

        showMenuScene(mainMenuScene)


    }
}