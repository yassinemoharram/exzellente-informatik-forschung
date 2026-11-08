package gui

import tools.aqua.bgw.visual.ImageVisual
import kotlin.math.pow
import entity.Faculty
import tools.aqua.bgw.animation.DelayAnimation
import tools.aqua.bgw.components.layoutviews.Pane
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.UIComponent
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.Color
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Shows the final scores of all players and the winner(s) after the game (US-21)
 *
 * The result is shown as a small show:
 *  1. all scores count up at the same speed (the highest one stops last),
 *  2. a short pause,
 *  3. the winner(s) are announced and fireworks fly
 * The "SKIP" button jumps to the final result at any time
 *
 * Everything runs in a "tick" loop: a short [DelayAnimation] ends, one step of the show
 * is done, and the next tick is started. Fill the scene with [showResult]
 */
class ResultScene : MenuScene(width = 1920, height = 1080) {



    /** The phases of the show. */
    private enum class Phase { COUNTING, PAUSE, FIREWORKS, DONE }

    /** One result row: a player and his final total and rank */
    private data class Row(
        val faculty: Faculty,
        val points: Int,
        val rank: Int
    )

    /** One flying firework square. */
    private class Particle(
        val view: Pane<UIComponent>,
        var x: Double,
        var y: Double,
        var vx: Double,
        var vy: Double,
        var life: Int
    )
    /** Where the picture parts and texts of one podium place are. */
    private class PodiumSlot(

        val blockFile: String, val blockX: Int, val blockY: Int, val blockW: Int, val blockH: Int,
        val nameCenterX: Int, val nameCenterY: Int, val pointsCenterX: Int
    )
    /** Index = rank: 0 = 1st (gold, middle), 1 = 2nd (silver, left), 2 = 3rd (bronze, right). */
    private val podiumSlots = listOf(
        /** Gold: rank 1 */
        PodiumSlot(
            "podium_block_gold.png",
            410, 218, 260, 402,
            540, 372, 540
        ),

        /** Silver: rank 2 */
        PodiumSlot(
            "podium_block_silver.png",
            160, 353, 260, 267,
            290, 414, 290
        ),

        /** Bronze: rank 3*/
        PodiumSlot(
            "podium_block_bronze.png",
            660, 388, 260, 232,
            790, 454, 790
        )
    )
    /** The "Final Results" panel (frame, title, icon). The rows are added on top of it. */
    private val resultsPanel = Pane<UIComponent>(
        width = 798,
        height = 458,
        posX = 1012,
        posY = 192,
        visual = img("final_results_panel.png")
    )


    /** The "Game Over!" banner at the top */
    private val gameOverBanner = Pane<UIComponent>(
        width = 720,
        height = 165,
        posX = 600,
        posY = 0,
        visual = ImageVisual("result_screen_assets/game_over_banner.png")
    )


    /** One label per player, filled in [showResult]. We keep them to change/remove them later */
    private val scoreLabels = mutableListOf<Label>()
    private val playerNameLabels = mutableListOf<Label>()
    private val rowViews = mutableListOf<Pane<UIComponent>>()
    private val rankLabels = mutableListOf<Label>()
    private val podiumViews = mutableListOf<Pane<UIComponent>>()
    private val podiumNameLabels = mutableListOf<Label>()
    private val podiumPointsByRank = mutableMapOf<Int, Label>()

    private val winnerLabel = Label(
        text = "",
        width = 840,
        height = 60,
        posX = 120,
        posY = 175,
        alignment = Alignment.CENTER,
        font = Font(26, WINNER_COLOR, FONT_NAME)
    )
    /** "Back to Main Menu" (public so SopraApplication can wire it). */
    val exitButton = Button(
        text = "", width = 640, height = 131, posX = 996, posY = 946,
        visual = img("button_back_to_main_menu.png")
    )

    /** "Play Again", visible when the show is over. */
    val newGameButton = Button(
        text = "", width = 638, height = 131, posX = 286, posY = 946,
        visual = img("button_play_again.png")
    ).apply {
        isVisible = false
    }

    /** skip button gets replaced when the firework/player points animation is finished */
    private val skipButton = Button(
        text = "",
        width = 638,
        height = 131,
        posX = 286,
        posY = 946,
        visual = img("skip_button.png")
    ).apply {
        isVisible = false
        onMouseClicked = { skip() }
    }

    /** State of the show */


    private var rows = listOf<Row>()
    private var winners = listOf<Faculty>()

    /** The number currently shown for every row (same order as [rows]) */
    private var shown = IntArray(0)

    private var phase = Phase.DONE

    /** Counts the ticks inside the current phase */
    private var phaseTicks = 0

    /** Every new show / skip changes this number, so old tick loops stop themselves */
    private var runId = 0

    private val particles = mutableListOf<Particle>()

    init {
        background = img("background_empty.png")
        addComponents(resultsPanel,  gameOverBanner)

        addComponents(winnerLabel, exitButton, skipButton, newGameButton)
    }

    /** Loads an image from the result screen folder. */
    private fun img(name: String) = ImageVisual(ASSET_DIR + name)


    /** Public function */

    /** Builds the podium for the top three players. Avatars first, then blocks, then texts. */
    private fun buildPodium() {
        val groupsByRank = rows
            .groupBy { it.rank }
            .toSortedMap()
            .filterKeys { it in 1..3 }

        val visualRanks = podiumOrder(groupsByRank.keys)

        val gap = -10 // slight overlap makes the blocks look like one podium
        val totalWidth = visualRanks.sumOf { podiumSlots[it - 1].blockW } +
                gap * (visualRanks.size - 1)

        var currentX = (1080 - totalWidth) / 2

        visualRanks.forEach { rank ->
            val names = groupsByRank.getValue(rank).map { it.faculty.name }
            addPodiumBlock(rank, names, currentX)
            currentX += podiumSlots[rank - 1].blockW + gap
        }
    }

    /**
     * Decides in which order the podium blocks are shown from left to right.
     *
     * Silver is left, gold in the center and bronze right when all three ranks exist.
     * If a rank is missing, the remaining blocks are packed together.
     *
     * @param ranks the ranks that exist (only 1 to 3)
     * @return the ranks in the order they are drawn
     */
    private fun podiumOrder(ranks: Set<Int>): List<Int> = when {
        ranks.containsAll(setOf(1, 2, 3)) -> listOf(2, 1, 3)
        ranks == setOf(1, 3) -> listOf(1, 3)
        ranks == setOf(1, 2) -> listOf(2, 1)
        else -> ranks.sorted()
    }

    /**
     * Creates one podium block with its name label and points label and adds them to the scene.
     *
     * @param rank the rank of this block (1 = gold, 2 = silver, 3 = bronze)
     * @param names the names of the players on this rank (more than one means a tie)
     * @param x the x position where the block is placed
     */
    private fun addPodiumBlock(rank: Int, names: List<String>, x: Int) {
        val slot = podiumSlots[rank - 1]
        val shift = x - slot.blockX

        val block = createBlock(slot, x)
        val nameLabel = createNameLabel(slot, names, shift)
        val pointsLabel = createPointsLabel(slot, shift)

        podiumViews.add(block)
        podiumNameLabels.add(nameLabel)
        podiumPointsByRank[rank] = pointsLabel

        addComponents(block, nameLabel, pointsLabel)
    }

    /** Creates the podium block image at the given x position. */
    private fun createBlock(slot: PodiumSlot, x: Int) = Pane<UIComponent>(
        width = slot.blockW,
        height = slot.blockH,
        posX = x,
        posY = slot.blockY,
        visual = img(slot.blockFile)
    )

    /**
     * Creates the name plaque of a block.
     * Names are already listed in the winner message above, so the plaque
     * stays short when several players share a place.
     */
    private fun createNameLabel(slot: PodiumSlot, names: List<String>, shift: Int): Label {
        val text = if (names.size == 1) names.single() else "${names.size}-way tie"
        val width = labelWidth(slot)

        val fontSize = when {
            names.size > 1 -> 21
            text.length > 14 -> 20
            else -> 24
        }

        return Label(
            text = text,
            width = width,
            height = 30,
            posX = slot.nameCenterX + shift - width / 2,
            posY = slot.nameCenterY - 28,
            alignment = Alignment.CENTER,
            font = Font(fontSize, PODIUM_TEXT_COLOR, PODIUM_FONT)
        )
    }

    /** Creates the points label of a block. The text is filled in while the points count up. */
    private fun createPointsLabel(slot: PodiumSlot, shift: Int): Label {
        val width = labelWidth(slot)

        return Label(
            text = rowText(0),
            width = width,
            height = 28,
            posX = slot.pointsCenterX + shift - width / 2,
            posY = slot.nameCenterY + 2,
            alignment = Alignment.CENTER,
            font = Font(20, PODIUM_TEXT_COLOR, PODIUM_FONT)
        )
    }

    /** Both labels of a block are 72% as wide as the block. */
    private fun labelWidth(slot: PodiumSlot): Int = (slot.blockW * 0.72).toInt()
    /**
     * Shows the scores (best first) and the winner(s) as a small show
     *
     * @param scores total score of every player
     * @param winners all players with the highest score (more than one = tie)
     */
    fun showResult(scores: Map<Faculty, Int>, winners: List<Faculty>) {
        /** A new show: stop an older one and clean up everything it left behind */
        runId++
        clearParticles()
        clearRows()
        winnerLabel.text = ""

        this.winners = winners

        val sortedScores = scores.entries.sortedByDescending { it.value }
        var previousPoints: Int? = null
        var previousRank = 0

        rows = sortedScores.mapIndexed { index, entry ->
            val rank = if (entry.value == previousPoints) {
                previousRank
            } else {
                index + 1
            }

            previousPoints = entry.value
            previousRank = rank

            Row(
                faculty = entry.key,
                points = entry.value,
                rank = rank
            )
        }

        shown = IntArray(rows.size)

        rows.forEachIndexed { i, row ->
            val imageY = ROW_IMAGE_Y[i]

            val rowView = Pane<UIComponent>(
                width = 736, height = 70, posX = 1043, posY = imageY,
                visual = img(ROW_IMAGES[(row.rank - 1).coerceAtMost(3)])
            )
            val rankLabel = Label(
                text = "${row.rank}.", width = 80, height = 60, posX = 1121, posY = imageY + 5,
                alignment = Alignment.CENTER, font = Font(24, FONT_COLOR, FONT_NAME)
            )
            val nameLabel = Label(
                text = row.faculty.name, width = 340, height = 60, posX = 1236, posY = imageY + 5,
                alignment = Alignment.CENTER_LEFT, font = Font(24, FONT_COLOR, FONT_NAME)
            )
            val pointsLabel = Label(
                text = rowText(0), width = 180, height = 60, posX = 1588, posY = imageY + 5,
                alignment = Alignment.CENTER_RIGHT, font = Font(24, FONT_COLOR, FONT_NAME)
            )

            rowViews.add(rowView)
            rankLabels.add(rankLabel)
            playerNameLabels.add(nameLabel)
            scoreLabels.add(pointsLabel)
            addComponents(rowView, rankLabel, nameLabel, pointsLabel)
        }
        buildPodium()
        phase = Phase.COUNTING
        phaseTicks = 0
        skipButton.isVisible = true
        newGameButton.isVisible = false
        scheduleTick(runId)
    }


    /** The tick loop */


    /** Waits one tick, then does one step of the show and (if it is not over) schedules the next */
    private fun scheduleTick(run: Int) {
        val animation = DelayAnimation(TICK_MS)
        animation.onFinished = {
            // If a new show started or the user skipped, this loop is outdated and just ends
            if (run == runId && step()) {
                scheduleTick(run)
            }
        }
        playAnimation(animation)
    }

    /** One step of the show. Returns true if there is another tick to come */
    private fun step(): Boolean {
        when (phase) {
            Phase.COUNTING -> countStep()
            Phase.PAUSE -> pauseStep()
            Phase.FIREWORKS -> fireworksStep()
            Phase.DONE -> return false
        }
        return phase != Phase.DONE
    }

    /** All numbers climb at the same speed; every row stops at its own final value */
    private fun countStep() {
        phaseTicks++

        val maxScore = rows.maxOfOrNull { it.points } ?: 0
        /** The common speed limit: it grows from 0 up to the highest score,
         * fast at the start and slower and slower at the end (ease-out) */
        val progress = phaseTicks.toDouble() / COUNT_TICKS
        val eased = 1.0 - (1.0 - progress).pow(EASE_POWER)
        val limit = (maxScore * eased).toInt()

        rows.forEachIndexed { i, row ->
            val value = minOf(row.points, limit)
            if (value != shown[i]) {
                setShown(i, value)

            }
        }

        if (phaseTicks >= COUNT_TICKS) {
            phase = Phase.PAUSE
            phaseTicks = 0
        }
    }

    /** Everything stands still for a moment: who won? */
    private fun pauseStep() {
        phaseTicks++
        if (phaseTicks >= PAUSE_TICKS) {
            revealWinners()
            if (winners.isEmpty()) {
                finish()
            } else {
                phase = Phase.FIREWORKS
                phaseTicks = 0
            }
        }
    }

    /** Starts bursts at the planned ticks and moves all particles. Ends when everything faded */
    private fun fireworksStep() {
        if (phaseTicks in BURST_TICKS) {
            launchBurst()
        }
        phaseTicks++

        moveParticles()

        if (phaseTicks > BURST_TICKS.last() && particles.isEmpty()) {
            finish()
        }
    }


    /** Reveal, skip, finish */


    /** Shows the winner text and turns the rows of the winners yellow */
    private fun revealWinners() {
        winnerLabel.text = when {
            winners.isEmpty() -> ""
            winners.size == 1 -> "Winner: ${winners.first().name}"
            else -> "Tie! Winners: ${winners.joinToString { it.name }}"
        }

        rows.forEachIndexed { i, row ->
            if (row.faculty in winners) {
                playerNameLabels[i].font = Font(24, WINNER_COLOR, FONT_NAME)
                scoreLabels[i].font = Font(26, WINNER_COLOR, FONT_NAME)
            }
        }
    }

    /** Jumps to the end: final numbers, winner shown, no more fireworks */
    private fun skip() {
        if (phase == Phase.DONE) return

        runId++   // the running tick loop stops by itself
        rows.forEachIndexed { i, row ->
            setShown(i, row.points)
        }
        clearParticles()
        revealWinners()
        finish()
    }

    private fun finish() {
        phase = Phase.DONE
        skipButton.isVisible = false
        newGameButton.isVisible = true
    }

    /** Fireworks */


    /** One burst: many small squares fly out from one point in all directions */
    private fun launchBurst() {
        /** Bursts happen at the left or the right side, so the scores stay readable */
        val centerX = if (Random.nextBoolean()) Random.nextDouble(150.0, 500.0)
        else Random.nextDouble(1420.0, 1770.0)
        val centerY = Random.nextDouble(150.0, 600.0)
        val color = FIREWORK_COLORS.random()

        repeat(PARTICLES_PER_BURST) {
            val angle = Random.nextDouble(0.0, 2 * PI)
            val speed = Random.nextDouble(2.0, 9.0)

            val view = Pane<UIComponent>(
                posX = centerX,
                posY = centerY,
                width = PARTICLE_SIZE,
                height = PARTICLE_SIZE,
                visual = ColorVisual(color)
            )

            particles.add(
                Particle(view, centerX, centerY, cos(angle) * speed,
                    sin(angle) * speed, PARTICLE_LIFE)
            )
            addComponents(view)
        }
    }

    /** Moves every particle one step, lets it fade, and removes it when it is used up */
    private fun moveParticles() {
        val iterator = particles.iterator()
        while (iterator.hasNext()) {
            val particle = iterator.next()

            particle.x += particle.vx
            particle.y += particle.vy
            particle.vy += GRAVITY      /** falls down more and more */
            particle.life--

            if (particle.life <= 0) {
                removeComponents(particle.view)
                iterator.remove()
            } else {
                particle.view.posX = particle.x
                particle.view.posY = particle.y
                particle.view.opacity = particle.life.toDouble() / PARTICLE_LIFE
            }
        }
    }

    /** Removes all particles from the screen and from the list */
    private fun clearParticles() {
        particles.forEach { removeComponents(it.view) }
        particles.clear()
    }


    /** Helper */
    /** Removes all result rows from the screen and from the lists. */
    private fun clearRows() {
        rowViews.forEach { removeComponents(it) }
        rankLabels.forEach { removeComponents(it) }
        playerNameLabels.forEach { removeComponents(it) }
        scoreLabels.forEach { removeComponents(it) }
        rowViews.clear()
        rankLabels.clear()
        playerNameLabels.clear()
        scoreLabels.clear()
        podiumViews.forEach { removeComponents(it) }
        podiumNameLabels.forEach { removeComponents(it) }
        podiumPointsByRank.values.forEach { removeComponents(it) }
        podiumViews.clear()
        podiumNameLabels.clear()
        podiumPointsByRank.clear()
    }
    private fun rowText( value: Int): String =
        "$value points"
    /** Shows [value] in the row and, for the top three, also on the podium. */
    private fun setShown(i: Int, value: Int) {
        shown[i] = value
        scoreLabels[i].text = rowText(value)
        podiumPointsByRank[rows[i].rank]?.text = rowText(value)
    }
    private companion object {


        /** Timing: one tick = 50 ms. */
        const val TICK_MS = 50
        const val COUNT_TICKS = 70      /** counting takes about 2.5 seconds */
        const val PAUSE_TICKS = 20 /** suspense pause: about 1 second */
        const val EASE_POWER = 3  /** higher = faster slows at then end */

        /** Fireworks. */
        val BURST_TICKS = listOf(0, 10, 22, 34, 48)   /** at which tick a new burst starts */
        const val PARTICLES_PER_BURST = 30
        const val PARTICLE_SIZE = 10
        const val PARTICLE_LIFE = 40                  /** ticks until a particle has faded away */
        const val GRAVITY = 0.25                      /** makes the particles fall down a bit */
        val FIREWORK_COLORS = listOf(
                Color(0xFF5555), Color(0xFFE132), Color(0x55FF88),
                Color(0x55AAFF), Color(0xFF66FF)


            )

        val FONT_COLOR = Color(0xFFFFFF)
        val WINNER_COLOR = Color(0xFFE132)
        const val FONT_NAME = "JetBrains Mono ExtraBold"

        /** Folder of the images inside src/main/resources */
        const val ASSET_DIR = "result_screen_assets/"
        val PODIUM_TEXT_COLOR = Color(0x17130D)
        const val PODIUM_FONT = "Serif"
        /** The four result rows: the picture and its y position. */
        val ROW_IMAGES = listOf(
            "result_row_gold_highlight.png", "result_row_silver.png",
            "result_row_bronze.png", "result_row_plain.png"
        )
        val ROW_IMAGE_Y = listOf(304, 382, 460, 538)

    }
}