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
import java.awt.Image
import javax.swing.text.html.CSS.Attribute.FONT_SIZE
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

    private companion object {
        const val PANEL_WIDTH = 700
        const val PANEL_HEIGHT = 700

        /** First score row and the distance between two rows. */
        const val ROW_START_Y = 170
        const val ROW_STEP = 70

        /** Timing: one tick = 50 ms. */
        const val TICK_MS = 50
        const val COUNT_TICKS = 70      /** counting takes about 2.5 seconds */
        const val PAUSE_TICKS = 20 /** suspense pause: about 1 second */
        const val EASE_POWER = 3  /** higher = faster then slows at then end */

        /** Fireworks. */
        val BURST_TICKS = listOf(0, 10, 22, 34, 48)   /** at which tick a new burst starts */
        const val PARTICLES_PER_BURST = 30
        const val PARTICLE_SIZE = 10
        const val PARTICLE_LIFE = 40                  /** ticks until a particle has faded away */
        const val GRAVITY = 0.25                      /** makes the particles fall down a bit */
        val FIREWORK_COLORS = listOf(
            Color(0xFF5555), Color(0xFFE132), Color(0x55FF88), Color(0x55AAFF), Color(0xFF66FF)
        )

        val FONT_COLOR = Color(0xFFFFFF)
        val WINNER_COLOR = Color(0xFFE132)
        const val FONT_NAME = "JetBrains Mono ExtraBold"
        val EXIT_COLOR = Color(0x8A4A4A)
        val SKIP_COLOR = Color(0x49585D)


    }

    /** The phases of the show. */
    private enum class Phase { COUNTING, PAUSE, FIREWORKS, DONE }

    /** One result row: a player and his final total */
    private class Row(val faculty: Faculty, val points: Int)

    /** One flying firework square. */
    private class Particle(
        val view: Pane<UIComponent>,
        var x: Double,
        var y: Double,
        var vx: Double,
        var vy: Double,
        var life: Int
    )


    /** Screen parts */


    private val contentPanel = Pane<UIComponent>(
        width = PANEL_WIDTH,
        height = PANEL_HEIGHT,
        posX = 1920 / 2 - PANEL_WIDTH / 2,
        posY = 1080 / 2 - PANEL_HEIGHT / 2,
        visual = ImageVisual("result_panel.png")
    )

    private val titelArtwork = Pane<UIComponent>(
        width = 600,
        height = 90,
        posX = 660,
        posY = 205 ,
        visual = ImageVisual("label_final_results.png")
    )

    private val standingHeading = Pane<UIComponent>(
        width = 410,
        height = 38,
        posX = 660,
        posY = 310,
        visual = ImageVisual("label_final_standing.png")
    )

    private val totalScoreHeading = Pane<UIComponent>(
        width = 160,
        height = 38,
        posX = 1100,
        posY = 310,
        visual = ImageVisual("label_total_score.png")
    )
    /** One label per player, filled in [showResult]. We keep them to change/remove them later */
    private val scoreLabels = mutableListOf<Label>()
    private val playerNameLabels = mutableListOf<Label>()


    private val winnerLabel = Label(
        text = "",
        width = 600,
        height = 80,
        posX = 50,
        posY = 500,
        alignment = Alignment.CENTER,
        font = Font(26, WINNER_COLOR, FONT_NAME)
    )

    /** Public so the application can wire it, like the exit button of the main menu */
    val exitButton = Button(
        text = "",
        width = 280,
        height = 60,
        posX = 50,
        posY = 600,
        font = Font(22, FONT_COLOR, FONT_NAME),
        visual = ImageVisual("button_exit.png")
    )

    /** Jumps to the final result. Only visible while the show is running */
    private val skipButton = Button(
        text = "",
        width = 280,
        height = 60,
        posX = 370,
        posY = 600,
        font = Font(22, FONT_COLOR, FONT_NAME),
        visual = ImageVisual("button_skip.png")
    ).apply {
        isVisible = false
        onMouseClicked = { skip() }
    }
    /** newGameButton to replay the game */
    val newGameButton = Button(
        text = "",
        width = 280,
        height = 60,
        posX = 370,
        posY = 600,
        visual = ImageVisual("button_new_game.png")
    ).apply {
        isVisible = false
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


    /** Public function */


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
        playerNameLabels.forEach { contentPanel.remove(it) }
        playerNameLabels.clear()
        scoreLabels.forEach { contentPanel.remove(it) }
        scoreLabels.clear()

        winnerLabel.text = ""

        this.winners = winners
        rows = scores.entries.sortedByDescending { it.value }.map { Row(it.key, it.value) }
        shown = IntArray(rows.size)

        /** All rows start at 0 points, in white */
        rows.forEachIndexed { i, row ->
            val rowY = ROW_START_Y + ROW_STEP * i

            val nameLabel = Label(
                text = "${i + 1}. ${row.faculty.name}",
                width = 410,
                height = 60,
                posX = 50,
                posY = rowY,
                alignment = Alignment.CENTER,
                font = Font(24, FONT_COLOR, FONT_NAME)
            )

            val pointsLabel = Label(
                text = rowText(0),
                width = 160,
                height = 60,
                posX = 490,
                posY = rowY,
                alignment = Alignment.CENTER,
                font = Font(24, FONT_COLOR, FONT_NAME)
            )

            playerNameLabels.add(nameLabel)
            scoreLabels.add(pointsLabel)

            contentPanel.add(nameLabel)
            contentPanel.add(pointsLabel)
        }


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
                shown[i] = value
                scoreLabels[i].text = rowText( value)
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
            shown[i] = row.points
            scoreLabels[i].text = rowText(row.points)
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
                Particle(view, centerX, centerY, cos(angle) * speed, sin(angle) * speed, PARTICLE_LIFE)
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

    private fun rowText( value: Int): String =
        "$value points"

    init {
        background = ImageVisual("result_background.png")
        contentPanel.addAll(
            winnerLabel,
            exitButton,
            skipButton,
            newGameButton
        )
        addComponents(contentPanel)
        addComponents(titelArtwork, standingHeading, totalScoreHeading)
    }
}