package service
interface Refreshable {

    fun refreshAfterActionPointsChanged() {}

    fun refreshAfterTurnChanged() {}

    fun refreshLiteratureCards() {}

    fun refreshHandCardViews() {}

    fun refreshAfterKonkurrenzAusbremsen() {}
}