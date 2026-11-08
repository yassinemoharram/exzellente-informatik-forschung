package gui

import entity.ResearchArea
import entity.ResearchTopic
import tools.aqua.bgw.visual.ImageVisual

/**
 * The full raster image containing the suits as rows (plus one special row for blank/back)
 * and values as columns (starting with the ace). As the ordering in the image is not the same
 * as the order in which the suits are declared in [67], mappings via [row] and [column]
 * are required.
 */
private const val CARDS_FILE = "card_deck.png"

private const val IMG_HEIGHT = 200
private const val IMG_WIDTH = 130

/**
 * Provides access to the src/main/resources/card_deck.png file that contains all card images
 * in a raster. The returned [ImageVisual] objects of [frontImageFor], [blankImage],
 * and [backImage] are 130x200 pixels.
 */
class CardImageLoader {

    /**
     * Provides a blank (white) card
     */
    val blankImage : ImageVisual get() = getImageByCoordinates(0, 4)

    /**
     * Provides the back side image of the card deck
     */
    val backImage: ImageVisual get() = getImageByCoordinates(2, 4)

    /**
     * Gives the picture of the front side of one card.
     *
     * @param suit the research area of the card (decides the row in the image file)
     * @param value the topic of the card (decides the column in the image file)
     * @return the picture of exactly this card, 130 x 200 pixels
     */
    fun frontImageFor(suit: ResearchArea, value: ResearchTopic) =
        getImageByCoordinates(value.column, suit.row)

    /**
     * retrieves from the full raster image [CARDS_FILE] the corresponding sub-image
     * for the given column [x] and row [y]
     *
     * @param x column in the raster image, starting at 0
     * @param y row in the raster image, starting at 0
     *
     */
    private fun getImageByCoordinates (x: Int, y: Int) = ImageVisual(
        CARDS_FILE,
        IMG_WIDTH,
        IMG_HEIGHT,
        x * IMG_WIDTH,
        y * IMG_HEIGHT,
    )

}

/**
 * As the [CARDS_FILE] does not have the same ordering of suits
 * as they are in [], this extension property provides
 * a corresponding mapping to be used when addressing the row.
 *
 */
private val ResearchArea.row get() = when (this) {
    ResearchArea.THEORETICAL -> 0
    ResearchArea.SE -> 1
    ResearchArea.IT_SECURITY -> 2
    ResearchArea.AI -> 3


}


/**
 * As the [CARDS_FILE] does not have the same ordering of values
 * as they are in [ResearchTopic], this extension property provides
 * a corresponding mapping to be used when addressing the column.
 */
private val ResearchTopic.column get() = when (this) {
    ResearchTopic.ACE -> 0
    ResearchTopic.TWO -> 1
    ResearchTopic.THREE -> 2
    ResearchTopic.FOUR -> 3
    ResearchTopic.FIVE -> 4
    ResearchTopic.SIX -> 5
    ResearchTopic.SEVEN -> 6
    ResearchTopic.EIGHT -> 7
    ResearchTopic.NINE -> 8
    ResearchTopic.TEN -> 9
    ResearchTopic.JACK -> 10
    ResearchTopic.QUEEN -> 11
    ResearchTopic.KING -> 12
}
