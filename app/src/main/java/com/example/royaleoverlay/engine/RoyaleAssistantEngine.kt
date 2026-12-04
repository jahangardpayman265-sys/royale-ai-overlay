package com.example.royaleoverlay.engine

import com.example.royaleoverlay.data.CardRole
import com.example.royaleoverlay.data.RoyaleCardDef
import com.example.royaleoverlay.data.RoyaleCatalog
import kotlin.math.min

enum class LaneMode {
    AUTO,
    LEFT,
    RIGHT
}

data class ActiveDeckSlot(
    val card: RoyaleCardDef,
    val evolved: Boolean = false
)

data class RoyaleDecision(
    val slotIndex: Int,
    val activeSlot: ActiveDeckSlot,
    val targetLane: String,
    val cardNormX: Float,
    val cardNormY: Float,
    val targetNormX: Float,
    val targetNormY: Float,
    val telemetryLine: String,
    val badgeTitle: String
)

class RoyaleAssistantEngine {

    private var estimatedOpponentElixir: Double = 5.0
    private var lastTickMs: Long = 0L
    private var elixirMultiplier: Double = 1.0
    private var deckSlots: List<ActiveDeckSlot> = emptyList()
    private var nextLaneToggleLeft: Boolean = true
    private val opponentPlayedLog = ArrayDeque<Pair<String, Int>>(16)

    init {
        setDeck(RoyaleCatalog.defaultDeckIds, setOf("skeletons", "cannon"))
    }

    fun setDeck(cardIds: List<String>, evolvedIds: Set<String>) {
        val resolved = cardIds.mapNotNull { RoyaleCatalog.byId(it) }
            .ifEmpty { RoyaleCatalog.defaultDeckIds.mapNotNull { RoyaleCatalog.byId(it) } }
            .take(8)
        deckSlots = resolved.map { def ->
            ActiveDeckSlot(
                card = def,
                evolved = def.hasEvolution && evolvedIds.contains(def.id)
            )
        }
    }

    fun resetMatch(startingOpponentElixir: Double = 5.0, multiplier: Double = 1.0) {
        estimatedOpponentElixir = startingOpponentElixir.coerceIn(0.0, 10.0)
        elixirMultiplier = multiplier.coerceIn(1.0, 3.0)
        lastTickMs = System.currentTimeMillis()
        nextLaneToggleLeft = true
        opponentPlayedLog.clear()
    }

    fun setElixirMultiplier(multiplier: Double) {
        updateOpponentElixir()
        elixirMultiplier = multiplier.coerceIn(1.0, 3.0)
    }

    fun getMultiplierLabel(): String = when {
        elixirMultiplier >= 2.9 -> "3x"
        elixirMultiplier >= 1.9 -> "2x"
        else -> "1x"
    }

    fun adjustOpponentElixir(delta: Double) {
        updateOpponentElixir()
        estimatedOpponentElixir = (estimatedOpponentElixir + delta).coerceIn(0.0, 10.0)
    }

    fun recordOpponentCardCost(cost: Int, label: String = "Opp Card") {
        updateOpponentElixir()
        val safeCost = cost.coerceIn(1, 10)
        estimatedOpponentElixir = (estimatedOpponentElixir - safeCost).coerceIn(0.0, 10.0)
        if (opponentPlayedLog.size >= 16) opponentPlayedLog.removeFirst()
        opponentPlayedLog.addLast("$label ($safeCost)" to safeCost)
    }

    fun getEstimatedOpponentElixirInt(): Int {
        updateOpponentElixir()
        return estimatedOpponentElixir.toInt().coerceIn(0, 10)
    }

    fun getEstimatedOpponentElixirExact(): Double {
        updateOpponentElixir()
        return estimatedOpponentElixir
    }

    fun getRecentOpponentSummary(): String =
        opponentPlayedLog.takeLast(3).joinToString(" • ") { it.first }.ifEmpty { "No opp card tagged" }

    private fun updateOpponentElixir() {
        val now = System.currentTimeMillis()
        if (lastTickMs == 0L) {
            lastTickMs = now
            return
        }
        val elapsedSec = ((now - lastTickMs).coerceAtLeast(0L)) / 1000.0
        lastTickMs = now
        val ratePerSec = (1.0 / 2.8) * elixirMultiplier
        estimatedOpponentElixir = min(10.0, estimatedOpponentElixir + elapsedSec * ratePerSec)
    }

    fun decideMove(
        availableElixir: Int,
        laneMode: LaneMode,
        defendMode: Boolean
    ): RoyaleDecision? {
        updateOpponentElixir()
        val hand = deckSlots.take(4)
        if (hand.isEmpty()) return null

        val affordable = hand.mapIndexedNotNull { idx, slot ->
            if (slot.card.elixirCost <= availableElixir) idx to slot else null
        }
        if (affordable.isEmpty()) return null

        val chosenLaneLeft = when (laneMode) {
            LaneMode.LEFT -> true
            LaneMode.RIGHT -> false
            LaneMode.AUTO -> {
                val pick = nextLaneToggleLeft
                nextLaneToggleLeft = !nextLaneToggleLeft
                pick
            }
        }

        val oppElix = getEstimatedOpponentElixirInt()
        val (slotIdx, bestSlot) = affordable.maxByOrNull { (_, slot) ->
            var score = slot.card.basePriority
            if (slot.evolved) score += 18
            if (slot.card.isChampion) score += 10
            if (defendMode && (slot.card.role == CardRole.BUILDING || slot.card.role == CardRole.SUPPORT || slot.card.role == CardRole.SWARM)) {
                score += 24
            }
            if (!defendMode && slot.card.role == CardRole.WIN_CONDITION) {
                score += 20
            }
            if (oppElix <= 2 && slot.card.role == CardRole.WIN_CONDITION) {
                score += 16
            }
            if (oppElix >= 8 && defendMode) {
                score += 12
            }
            score
        } ?: return null

        val laneLabel = if (chosenLaneLeft) "LEFT LANE" else "RIGHT LANE"
        val tx = when (bestSlot.card.role) {
            CardRole.BUILDING -> if (chosenLaneLeft) 0.36f else 0.64f
            CardRole.SPELL -> if (chosenLaneLeft) 0.25f else 0.75f
            else -> if (chosenLaneLeft) 0.26f else 0.74f
        }
        val ty = when (bestSlot.card.role) {
            CardRole.SPELL -> if (defendMode) 0.54f else 0.28f
            CardRole.BUILDING -> 0.64f
            CardRole.WIN_CONDITION -> if (defendMode) 0.58f else 0.44f
            else -> if (defendMode) 0.56f else 0.66f
        }

        val cardNormX = 0.25f + slotIdx * 0.165f
        val cardNormY = 0.88f

        val evoTag = if (bestSlot.evolved) " [EVO]" else ""
        val badgeTitle = "AI TARGETING: ${bestSlot.card.name.uppercase()}$evoTag • $laneLabel"
        val telemetryLine = "Opp ~$oppElix/10 ⚡ (${getMultiplierLabel()}) • Cost ${bestSlot.card.elixirCost}"

        return RoyaleDecision(
            slotIndex = slotIdx,
            activeSlot = bestSlot,
            targetLane = laneLabel,
            cardNormX = cardNormX,
            cardNormY = cardNormY,
            targetNormX = tx,
            targetNormY = ty,
            telemetryLine = telemetryLine,
            badgeTitle = badgeTitle
        )
    }
}
