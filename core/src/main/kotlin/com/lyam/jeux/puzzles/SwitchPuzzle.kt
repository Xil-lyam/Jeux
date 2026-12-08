package com.lyam.jeux.puzzles

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.lyam.jeux.ui.PanelKit

/** Énigme 5 (première partie) : actionner les quatre interrupteurs de décollage dans le bon ordre. */
class SwitchPuzzle(
    private val stage: Stage,
    private val kit: PanelKit,
    private val onSolved: () -> Unit
) : Puzzle {
    private var done = false
    private var root: Group? = null
    private var status: Label? = null
    private val buttons = ArrayList<Image>()
    private val states = ArrayList<Label>()
    private val on = BooleanArray(COUNT)
    private var step = 0

    override val solved: Boolean get() = done
    override val isOpen: Boolean get() = root != null

    override fun open() {
        if (done || root != null) return
        on.fill(false)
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
        group.addActor(kit.label("PUPITRE DE LANCEMENT", Color.CYAN, px, py + PANEL_H - 34f, PANEL_W))
        for (i in 0 until COUNT) {
            val x = px + 20f + i * 124f
            val button = kit.box(OFF, x, py + 100f, 112f, 80f)
            kit.click(button) { onSwitch(i) }
            group.addActor(button)
            buttons.add(button)
            group.addActor(kit.label(LaunchCode.names[i], Color.WHITE, x, py + 188f, 112f))
            val state = kit.label("ARRET", Color.WHITE, x, py + 74f, 112f)
            group.addActor(state)
            states.add(state)
        }
        val closeBtn = kit.box(Color(0.35f, 0.15f, 0.15f, 1f), px + 190f, py + 28f, 140f, 34f)
        kit.click(closeBtn) { close() }
        group.addActor(closeBtn)
        group.addActor(kit.label("FERMER", Color.WHITE, px + 190f, py + 35f, 140f))
        val info = kit.label("Actionne les interrupteurs dans le bon ordre.", Color.WHITE, px, py + 2f, PANEL_W)
        group.addActor(info)
        status = info
        root = group
        stage.addActor(group)
    }

    override fun close() {
        root?.remove()
        root = null
    }

    private fun onSwitch(index: Int) {
        if (on[index]) return
        if (index == LaunchCode.order[step]) {
            on[index] = true
            step++
            if (step == COUNT) {
                done = true
                close()
                onSolved()
                return
            }
            status?.setText("Sequence en cours...")
        } else {
            on.fill(false)
            step = 0
            status?.setText("Sequence incorrecte ! Tout s'eteint.")
        }
        refresh()
    }

    private fun refresh() {
        for (i in 0 until COUNT) {
            buttons[i].color = if (on[i]) ON else OFF
            states[i].setText(if (on[i]) "ACTIF" else "ARRET")
        }
    }

    private companion object {
        const val COUNT = 4
        const val PANEL_W = 520f
        const val PANEL_H = 250f
        val OFF = Color(0.30f, 0.12f, 0.12f, 1f)
        val ON = Color(0.15f, 0.75f, 0.30f, 1f)
    }
}
