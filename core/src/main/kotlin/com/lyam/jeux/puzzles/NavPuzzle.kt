package com.lyam.jeux.puzzles

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.lyam.jeux.ui.PanelKit
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Énigme 4 : tourner trois anneaux d'étoiles pour retrouver la constellation de la carte du ciel. */
class NavPuzzle(
    private val stage: Stage,
    private val kit: PanelKit,
    private val onSolved: () -> Unit
) : Puzzle {
    private var done = false
    private var root: Group? = null
    private var status: Label? = null
    private val stars = ArrayList<Array<Image>>()
    private val turn = StarCode.start.copyOf()
    private var cx = 0f
    private var cy = 0f

    override val solved: Boolean get() = done
    override val isOpen: Boolean get() = root != null

    override fun open() {
        if (done || root != null) return
        StarCode.start.copyInto(turn)
        stars.clear()
        val w = stage.viewport.worldWidth
        val h = stage.viewport.worldHeight
        val px = (w - PANEL_W) / 2f
        val py = (h - PANEL_H) / 2f
        cx = px + 150f
        cy = py + 165f
        val group = Group()
        group.addActor(kit.box(Color(0f, 0f, 0f, 0.65f), 0f, 0f, w, h))
        group.addActor(kit.box(Color(0.06f, 0.08f, 0.16f, 0.97f), px, py, PANEL_W, PANEL_H))
        group.addActor(kit.label("NAVIGATION STELLAIRE", Color.CYAN, px, py + PANEL_H - 34f, PANEL_W))
        for (ring in 0 until RINGS) {
            for (slot in 0 until StarCode.SLOTS) {
                val p = point(ring, slot)
                group.addActor(kit.box(GUIDE, p.first - 3f, p.second - 3f, 6f, 6f))
            }
        }
        for (ring in 0 until RINGS) {
            val list = Array(3) { kit.box(StarCode.colors[ring], 0f, 0f, 14f, 14f) }
            for (star in list) group.addActor(star)
            stars.add(list)
        }
        for (ring in 0 until RINGS) addControls(group, px, py + 215f - ring * 65f, ring)
        val closeBtn = kit.box(Color(0.35f, 0.15f, 0.15f, 1f), px + 330f, py + 28f, 140f, 34f)
        kit.click(closeBtn) { close() }
        group.addActor(closeBtn)
        group.addActor(kit.label("FERMER", Color.WHITE, px + 330f, py + 35f, 140f))
        val info = kit.label("Tourne les anneaux.", Color.WHITE, px, py + 2f, PANEL_W)
        group.addActor(info)
        status = info
        root = group
        stage.addActor(group)
        refresh()
    }

    private fun addControls(group: Group, px: Float, y: Float, ring: Int) {
        group.addActor(kit.label("ANNEAU " + (ring + 1), StarCode.colors[ring], px + 300f, y + 44f, 200f))
        val left = kit.box(KEY, px + 300f, y, 90f, 38f)
        kit.click(left) { rotate(ring, -1) }
        group.addActor(left)
        group.addActor(kit.label("<", Color.WHITE, px + 300f, y + 9f, 90f))
        val right = kit.box(KEY, px + 410f, y, 90f, 38f)
        kit.click(right) { rotate(ring, 1) }
        group.addActor(right)
        group.addActor(kit.label(">", Color.WHITE, px + 410f, y + 9f, 90f))
    }

    override fun close() {
        root?.remove()
        root = null
    }

    private fun point(ring: Int, slot: Int): Pair<Float, Float> {
        val angle = slot * (PI / 4).toFloat()
        val radius = StarCode.radii[ring] * 110f
        return Pair(cx + radius * cos(angle), cy + radius * sin(angle))
    }

    private fun rotate(ring: Int, step: Int) {
        turn[ring] = (turn[ring] + step + StarCode.SLOTS) % StarCode.SLOTS
        refresh()
        if ((0 until RINGS).all { turn[it] == StarCode.target[it] }) {
            done = true
            close()
            onSolved()
        }
    }

    private fun refresh() {
        for (ring in 0 until RINGS) {
            for (j in 0 until 3) {
                val slot = (StarCode.stars[ring][j] + turn[ring]) % StarCode.SLOTS
                val p = point(ring, slot)
                stars[ring][j].setPosition(p.first - 7f, p.second - 7f)
            }
        }
    }

    private companion object {
        const val RINGS = 3
        const val PANEL_W = 520f
        const val PANEL_H = 320f
        val KEY = Color(0.22f, 0.30f, 0.42f, 1f)
        val GUIDE = Color(0.35f, 0.40f, 0.50f, 1f)
    }
}
