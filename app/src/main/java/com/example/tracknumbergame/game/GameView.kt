package com.example.tracknumbergame.game

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.SystemClock
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.example.tracknumbergame.app.GameConfig
import com.example.tracknumbergame.data.LevelConfig
import kotlin.random.Random

class GameView(
    context: Context,
    private val levelConfig: LevelConfig,
    private val listener: Listener? = null
) : SurfaceView(context), SurfaceHolder.Callback, Runnable {

    interface Listener {
        fun onGameFinished(result: GameResult)
    }

    private data class RoadMetrics(
        val roadLeft: Float,
        val roadRight: Float,
        val laneWidth: Float,
        val playerY: Float
    )

    private data class FloatingText(
        val text: String,
        val x: Float,
        var y: Float,
        var alpha: Int,
        val color: Int
    ) {
        val isDead: Boolean get() = alpha <= 0
        fun tick() { y -= 3f; alpha = (alpha - 7).coerceAtLeast(0) }
    }

    private var running = false
    private var gameThread: Thread? = null
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val state = GameState().also { s ->
        s.speed = GameConfig.baseSpeed * levelConfig.speedMultiplier
        s.player.units = levelConfig.startingUnits
        s.nextGateSpawnProgress = levelConfig.firstGateSpawnProgress
        s.level.levelIndex = levelConfig.levelIndex
    }
    private var laneRenderIndex = GameConfig.centerLane.toFloat()
    private var laneMarkerOffset = 0f
    private var parallaxOffset = 0f

    // ── Visual effects ────────────────────────────────────────────────────────
    private var shakeFrames = 0
    private var shakeX = 0f
    private var shakeY = 0f
    private var flashAlpha = 0
    private var flashColor = Color.WHITE
    private val floatingTexts = mutableListOf<FloatingText>()

    // ── Sound ─────────────────────────────────────────────────────────────────
    private var toneGen: ToneGenerator? = null
    private var battleSoundCooldown = 0

    init {
        holder.addCallback(this)
        isFocusable = true
    }

    // ── Surface lifecycle ─────────────────────────────────────────────────────
    override fun surfaceCreated(holder: SurfaceHolder) {
        toneGen = try { ToneGenerator(AudioManager.STREAM_MUSIC, 55) } catch (e: Exception) { null }
        running = true
        gameThread = Thread(this, "GameLoop").also { it.start() }
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        running = false
        gameThread?.join()
        gameThread = null
        toneGen?.release()
        toneGen = null
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) = Unit

    // ── Game loop ─────────────────────────────────────────────────────────────
    override fun run() {
        while (running) {
            val start = SystemClock.uptimeMillis()
            update()
            drawFrame()
            val elapsed = SystemClock.uptimeMillis() - start
            val sleep = 16L - elapsed
            if (sleep > 0) SystemClock.sleep(sleep)
        }
    }

    private fun update() {
        if (state.gameOver) return

        laneRenderIndex += (state.laneIndex - laneRenderIndex) * 0.25f
        laneMarkerOffset = (laneMarkerOffset + state.speed * 10f) % 160f
        parallaxOffset = (parallaxOffset + state.speed * 2.5f) % 200f

        // Tick effects
        if (shakeFrames > 0) {
            shakeFrames--
            shakeX = Random.nextFloat() * 14f - 7f
            shakeY = Random.nextFloat() * 8f - 4f
        } else { shakeX = 0f; shakeY = 0f }
        if (flashAlpha > 0) flashAlpha = (flashAlpha - 18).coerceAtLeast(0)
        if (battleSoundCooldown > 0) battleSoundCooldown--
        floatingTexts.forEach { it.tick() }
        floatingTexts.removeAll { it.isDead }

        when (state.phase) {
            GamePhase.RUNNING  -> updateRunningPhase()
            GamePhase.BATTLE   -> updateBattlePhase()
            GamePhase.FINISHED -> Unit
        }
    }

    private fun updateRunningPhase() {
        state.progress += state.speed
        state.score = state.progress.toInt() + (state.player.units * 10)

        if (state.progress >= state.nextGateSpawnProgress &&
            state.progress < levelConfig.finishProgress - 80f) {
            spawnGateRow()
            state.nextGateSpawnProgress += levelConfig.gateSpawnInterval
        }

        val metrics = getRoadMetrics()
        if (metrics != null) {
            val gateSpeed = state.speed * GameConfig.gateScrollMultiplier
            state.gates.forEach { it.y += gateSpeed }
            resolveGateRows(metrics)
            state.gates.removeAll { g ->
                g.y > height + GameConfig.gateHeight ||
                        (g.consumed && g.y > metrics.playerY + GameConfig.gateHeight)
            }
        }

        if (state.progress >= levelConfig.finishProgress) {
            state.phase = GamePhase.BATTLE
            state.enemy.active = true
            state.enemy.units = levelConfig.enemyStrength
            state.enemy.health = levelConfig.enemyStrength
            state.gates.clear()
        }
    }

    private fun updateBattlePhase() {
        state.battleTickCounter++
        if (state.battleTickCounter >= GameConfig.battleTickIntervalFrames) {
            state.battleTickCounter = 0
            if (state.player.units > 0)
                state.player.units = (state.player.units - 1).coerceAtLeast(0)
            if (state.enemy.health > 0) {
                state.enemy.health = (state.enemy.health - 1).coerceAtLeast(0)
                state.enemy.units = state.enemy.health
            }
            triggerShake(4)
            if (battleSoundCooldown <= 0) {
                playTone(ToneGenerator.TONE_DTMF_3, 28)
                battleSoundCooldown = 5
            }
        }

        if (state.enemy.health <= 0 || state.player.units <= 0) {
            val victory = state.enemy.health <= 0 && state.player.units > 0
            playTone(
                if (victory) ToneGenerator.TONE_PROP_BEEP2 else ToneGenerator.TONE_PROP_NACK,
                280
            )
            finishRun(
                GameResult(
                    victory = victory,
                    unitsRemaining = state.player.units,
                    enemyUnits = levelConfig.enemyStrength,
                    score = state.score + (state.player.units * 25),
                    levelId = levelConfig.id,
                    levelStartingUnits = levelConfig.startingUnits
                )
            )
        }
    }

    private fun finishRun(result: GameResult) {
        if (state.result != null) return
        state.result = result
        state.phase = GamePhase.FINISHED
        state.gameOver = true
        state.level.finished = result.victory
        listener?.onGameFinished(result)
    }

    private fun spawnGateRow() {
        val rowId = state.nextGateRowId++
        val row = levelConfig.gateRows[rowId % levelConfig.gateRows.size]
        row.forEachIndexed { lane, gr ->
            state.gates += GateState(
                rowId = rowId, laneIndex = lane,
                operator = gr.operator, modifier = gr.modifier,
                y = -GameConfig.gateHeight
            )
        }
    }

    private fun resolveGateRows(metrics: RoadMetrics) {
        state.gates.filterNot { it.consumed }.map { it.rowId }.distinct().forEach { rowId ->
            val rowGates = state.gates.filter { it.rowId == rowId }
            if (rowGates.isEmpty()) return@forEach
            if (rowGates.first().y < metrics.playerY - (GameConfig.gateHeight / 2f)) return@forEach

            val selected = rowGates.firstOrNull { it.laneIndex == state.laneIndex } ?: rowGates.first()
            val before = state.player.units
            state.player.units = selected.applyTo(before)
            val diff = state.player.units - before

            // Pop text + flash + shake + sound
            val cx = metrics.roadLeft + metrics.laneWidth * (selected.laneIndex + 0.5f)
            val (popCol, flashCol, isNeg) = when (selected.operator) {
                GateState.Operator.SUBTRACT -> Triple(Color.rgb(255, 90, 90),  Color.rgb(180, 30, 30), true)
                GateState.Operator.MULTIPLY -> Triple(Color.rgb(255, 215, 0),  Color.rgb(160, 120, 0), false)
                GateState.Operator.ADD      -> Triple(Color.rgb(80, 230, 120), Color.rgb(30, 140, 55), false)
            }
            spawnFloatingText(selected.label, cx, metrics.playerY - 50f, popCol)
            spawnFloatingText(if (diff >= 0) "+$diff" else "$diff", cx, metrics.playerY - 100f, popCol)
            triggerFlash(flashCol, if (isNeg) 90 else 55)
            if (isNeg) { triggerShake(9); playTone(ToneGenerator.TONE_PROP_NACK, 65) }
            else playTone(ToneGenerator.TONE_PROP_BEEP, 50)

            rowGates.forEach { it.consumed = true }
        }
    }

    private fun getRoadMetrics(): RoadMetrics? {
        if (width <= 0 || height <= 0) return null
        val rl = width * 0.16f; val rr = width * 0.84f
        return RoadMetrics(rl, rr, (rr - rl) / GameConfig.laneCount, height * 0.78f)
    }

    // ── Effect helpers ────────────────────────────────────────────────────────
    private fun triggerShake(frames: Int) { shakeFrames = frames }
    private fun triggerFlash(color: Int, alpha: Int) { flashColor = color; flashAlpha = alpha }
    private fun spawnFloatingText(text: String, x: Float, y: Float, color: Int) {
        floatingTexts += FloatingText(text, x, y, 255, color)
    }
    private fun playTone(tone: Int, durationMs: Int) {
        try { toneGen?.startTone(tone, durationMs) } catch (_: Exception) {}
    }

    // ── Drawing ───────────────────────────────────────────────────────────────
    private fun drawFrame() {
        if (!holder.surface.isValid) return
        val canvas = holder.lockCanvas() ?: return
        try {
            canvas.drawColor(Color.rgb(35, 45, 60))
            val m = getRoadMetrics()
            if (m != null) {
                drawParallax(canvas, m)
                canvas.save()
                canvas.translate(shakeX, shakeY)
                drawRoad(canvas, m)
                state.gates.filterNot { it.consumed }.forEach { drawGate(canvas, it, m) }
                drawPlayer(canvas, m)
                drawFloatingTexts(canvas)
                if (flashAlpha > 0) {
                    paint.color = Color.argb(flashAlpha,
                        Color.red(flashColor), Color.green(flashColor), Color.blue(flashColor))
                    canvas.drawRect(m.roadLeft, 0f, m.roadRight, height.toFloat(), paint)
                }
                if (state.phase == GamePhase.BATTLE) drawEnemyEncounter(canvas, m)
                canvas.restore()
                drawHud(canvas, m)
            }
        } finally {
            holder.unlockCanvasAndPost(canvas)
        }
    }

    private fun drawParallax(canvas: Canvas, m: RoadMetrics) {
        paint.color = Color.rgb(26, 35, 48)
        canvas.drawRect(0f, 0f, m.roadLeft, height.toFloat(), paint)
        canvas.drawRect(m.roadRight, 0f, width.toFloat(), height.toFloat(), paint)
        paint.color = Color.rgb(36, 56, 42)
        val dh = 22f; val dg = 78f
        var py = -parallaxOffset
        while (py < height + dh) {
            canvas.drawRect(10f, py, m.roadLeft - 10f, py + dh, paint)
            canvas.drawRect(m.roadRight + 10f, py, width - 10f, py + dh, paint)
            py += dh + dg
        }
    }

    private fun drawRoad(canvas: Canvas, m: RoadMetrics) {
        paint.color = Color.rgb(45, 45, 52)
        canvas.drawRect(m.roadLeft, 0f, m.roadRight, height.toFloat(), paint)

        paint.color = Color.rgb(105, 110, 120)
        for (i in 1 until GameConfig.laneCount) {
            val x = m.roadLeft + m.laneWidth * i
            canvas.drawRect(x - 2f, 0f, x + 2f, height.toFloat(), paint)
        }

        paint.color = Color.rgb(215, 215, 215)
        val mh = 48f; val mg = 112f
        var y = -laneMarkerOffset
        while (y < height + mh) {
            for (i in 0 until GameConfig.laneCount) {
                val cx = m.roadLeft + m.laneWidth * (i + 0.5f)
                canvas.drawRect(cx - 5f, y, cx + 5f, y + mh, paint)
            }
            y += mh + mg
        }

        // Finish line preview near end of track
        val progressRatio = state.progress / levelConfig.finishProgress
        val finishScreenY = height * (1f - progressRatio) * 0.55f
        if (finishScreenY in 0f..(height * 0.4f)) {
            paint.color = Color.rgb(255, 215, 0)
            canvas.drawRect(m.roadLeft, finishScreenY, m.roadRight, finishScreenY + 6f, paint)
            paint.color = Color.rgb(200, 160, 0)
            canvas.drawRect(m.roadLeft, finishScreenY + 6f, m.roadRight, finishScreenY + 12f, paint)
        }
    }

    private fun drawPlayer(canvas: Canvas, m: RoadMetrics) {
        val px = m.roadLeft + m.laneWidth * (laneRenderIndex + 0.5f)
        // Glow
        paint.color = Color.argb(55, 70, 190, 255)
        canvas.drawCircle(px, m.playerY, 46f, paint)
        // Body
        paint.color = Color.rgb(70, 190, 255)
        canvas.drawCircle(px, m.playerY, 34f, paint)
        // Unit count inside
        paint.color = Color.WHITE
        paint.textSize = 28f
        paint.isFakeBoldText = true
        val label = "${state.player.units}"
        canvas.drawText(label, px - paint.measureText(label) / 2f, m.playerY + 10f, paint)
        paint.isFakeBoldText = false
    }

    private fun drawFloatingTexts(canvas: Canvas) {
        paint.textSize = 38f
        paint.isFakeBoldText = true
        floatingTexts.forEach { ft ->
            paint.color = Color.argb(ft.alpha,
                Color.red(ft.color), Color.green(ft.color), Color.blue(ft.color))
            canvas.drawText(ft.text, ft.x - paint.measureText(ft.text) / 2f, ft.y, paint)
        }
        paint.isFakeBoldText = false
    }

    private fun drawGate(canvas: Canvas, gate: GateState, m: RoadMetrics) {
        val cx   = m.roadLeft + m.laneWidth * (gate.laneIndex + 0.5f)
        val gw   = m.laneWidth * GameConfig.gateWidthRatio
        val l = cx - gw / 2f; val t = gate.y
        val r = cx + gw / 2f; val b = gate.y + GameConfig.gateHeight

        // Fill
        paint.color = when (gate.operator) {
            GateState.Operator.ADD      -> Color.rgb(55, 160, 80)
            GateState.Operator.SUBTRACT -> Color.rgb(190, 65, 65)
            GateState.Operator.MULTIPLY -> Color.rgb(205, 160, 40)
        }
        canvas.drawRoundRect(l, t, r, b, 16f, 16f, paint)

        // Border
        paint.color = Color.argb(100, 255, 255, 255)
        paint.style = Paint.Style.STROKE; paint.strokeWidth = 3f
        canvas.drawRoundRect(l, t, r, b, 16f, 16f, paint)
        paint.style = Paint.Style.FILL

        // Label
        paint.color = Color.WHITE
        paint.textSize = 36f
        paint.isFakeBoldText = true
        canvas.drawText(gate.label, l + 14f, t + 58f, paint)
        paint.isFakeBoldText = false
    }

    private fun drawEnemyEncounter(canvas: Canvas, m: RoadMetrics) {
        val ex = m.roadLeft + m.laneWidth * 1.5f
        val ey = height * 0.22f
        val barW = m.laneWidth * 1.8f; val bx = ex - barW / 2f
        val ratio = state.enemy.health.toFloat() / levelConfig.enemyStrength.toFloat()

        // Health bar bg
        paint.color = Color.rgb(70, 70, 70)
        canvas.drawRoundRect(bx, ey - 74f, bx + barW, ey - 54f, 6f, 6f, paint)
        // Health bar fill
        paint.color = Color.rgb(210, 55, 55)
        canvas.drawRoundRect(bx, ey - 74f, bx + barW * ratio, ey - 54f, 6f, 6f, paint)

        // Enemy icon
        paint.color = Color.rgb(220, 75, 95)
        canvas.drawCircle(ex, ey, 44f, paint)
        paint.color = Color.WHITE
        paint.textSize = 28f
        paint.isFakeBoldText = true
        val hLabel = "${state.enemy.health}"
        canvas.drawText(hLabel, ex - paint.measureText(hLabel) / 2f, ey + 10f, paint)
        paint.isFakeBoldText = false
        paint.textSize = 24f
        canvas.drawText("BATTLE!", ex - 36f, ey + 82f, paint)
    }

    private fun drawHud(canvas: Canvas, m: RoadMetrics) {
        // Progress bar at very top of screen
        val barH = 16f
        paint.color = Color.rgb(40, 40, 50)
        canvas.drawRect(m.roadLeft, 0f, m.roadRight, barH, paint)
        val prog = (state.progress / levelConfig.finishProgress).coerceIn(0f, 1f)
        paint.color = Color.rgb(70, 190, 255)
        canvas.drawRect(m.roadLeft, 0f, m.roadLeft + (m.roadRight - m.roadLeft) * prog, barH, paint)

        // Left strip: level + score
        paint.color = Color.argb(160, 0, 0, 0)
        canvas.drawRect(0f, barH, m.roadLeft, 130f, paint)
        paint.color = Color.rgb(255, 215, 0)
        paint.textSize = 22f
        canvas.drawText("LVL ${levelConfig.levelIndex}", 8f, barH + 26f, paint)
        paint.color = Color.WHITE
        paint.textSize = 20f
        canvas.drawText("Score", 8f, barH + 52f, paint)
        paint.color = Color.rgb(70, 220, 130)
        paint.textSize = 22f
        canvas.drawText("${state.score}", 8f, barH + 78f, paint)
        paint.color = Color.rgb(180, 180, 180)
        paint.textSize = 18f
        canvas.drawText("${state.progress.toInt()}/${levelConfig.finishProgress.toInt()}", 8f, barH + 104f, paint)

        // Victory / Defeat banner
        if (state.gameOver) {
            paint.color = Color.argb(140, 0, 0, 0)
            canvas.drawRect(0f, height * 0.38f, width.toFloat(), height * 0.62f, paint)
            val txt = if (state.result?.victory == true) "VICTORY!" else "DEFEAT"
            paint.textSize = 72f
            paint.isFakeBoldText = true
            paint.color = if (state.result?.victory == true) Color.rgb(255, 215, 0) else Color.rgb(220, 60, 60)
            canvas.drawText(txt, (width - paint.measureText(txt)) / 2f, height * 0.55f, paint)
            paint.isFakeBoldText = false
        }
    }

    // ── Input ─────────────────────────────────────────────────────────────────
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN && !state.gameOver && state.phase == GamePhase.RUNNING) {
            val m = getRoadMetrics() ?: return true
            val norm = ((event.x - m.roadLeft) / (m.roadRight - m.roadLeft)).coerceIn(0f, 0.999f)
            state.laneIndex = (norm * GameConfig.laneCount).toInt()
        }
        return true
    }
}
