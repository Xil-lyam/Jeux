package com.lyam.jeux.puzzles

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.lyam.jeux.ui.PanelKit

/** Énigme 3 : ouvrir les trois vannes du réservoir dans le bon ordre, grâce aux cadrans du sas. */
class TankPuzzle(
    private val stage: Stage,
    private val kit: PanelKit,
    private val onSolved: () -> Unit
) : Puzzle {
    private var done = false
    private var root: Group? = null
    private var status: Label? = null
    private val buttons = ArrayList<Image>()
    private val states = ArrayList<Label>()
    private val opened = BooleanArray(COUNT)
    private var step = 0

    override val solved: Boolean get() = done
    override val isOpen: Boolean get() = root != null

    override fun open() {
        if (done || root != null) return
        opened.fill(false)
        step = 0
        buttons.clear()
        states.clear()
        val w = stage.viewport.worldWidth
        val h = stage.viewport.worldHeight
        val px = (w - PANEL_W) / 2f
        val py = (h - PANEL_H) / 2f
        val group = Group()
        group.addActor(kit.box(Color(0f, 0f, 0f, 0.65f), 0f, 0f, w, h))
        group.addActor(kit.box(Color(0.10f, 0.14f, 0.20f, 0.97f), px, py, PANEL_W, PANEL_H))
        group.addActor(kit.label("VANNES DU RESERVOIR", Color.CYAN, px, py + PANEL_H - 34f, PANEL_W))
        for (i in 0 until COUNT) {
            val x = px + 25f + i * 165f
            val button = kit.box(dim(TankCode.colors[i]), x, py + 120f, 150f, 90f)
            kit.click(button) { onValve(i) }
            group.addActor(button)
            buttons.add(button)
            group.addActor(kit.label("VANNE " + TankCode.names[i], Color.WHITE, x, py + 216f, 150f))
            val state = kit.label("FERMEE", Color.WHITE, x, py + 94f, 150f)
            group.addActor(state)
            states.add(state)
        }
        val closeBtn = kit.box(Color(0.35f, 0.15f, 0.15f, 1f), px + 190f, py + 30f, 140f, 38f)
        kit.click(closeBtn) { close() }
        group.addActor(closeBtn)
        group.addActor(kit.label("FERMER", Color.WHITE, px + 190f, py + 39f, 140f))
        val info = kit.label("Ouvre les vannes dans le bon ordre.", Color.WHITE, px, py + 6f, PANEL_W)
        group.addActor(info)
        status = info
        root = group
        stage.addActor(group)
    }

    override fun close() {
        root?.remove()
        root = null
    }

    private fun onValve(index: Int) {
        if (opened[index]) return
        if (index == TankCode.order[step]) {
            opened[index] = true
            step++
            if (step == COUNT) {
                done = true
                close()
                onSolved()
                return
            }
            status?.setText("La pression monte. Continue.")
        } else {
            opened.fill(false)
            step = 0
            status?.setText("Pression instable ! Les vannes se referment.")
        }
        refresh()
    }

    private fun refresh() {
        for (i in 0 until COUNT) {
            buttons[i].color = if (opened[i]) TankCode.colors[i] else dim(TankCode.colors[i])
            states[i].setText(if (opened[i]) "OUVERTE" else "FERMEE")
        }
    }

    private fun dim(c: Color): Color = Color(c.r * 0.35f, c.g * 0.35f, c.b * 0.35f, 1f)

    private companion object {
        const val COUNT = 3
        const val PANEL_W = 520f
        const val PANEL_H = 280f
    }
}
