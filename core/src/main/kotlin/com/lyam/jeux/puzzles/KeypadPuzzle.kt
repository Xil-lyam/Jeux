package com.lyam.jeux.puzzles

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.lyam.jeux.ui.PanelKit

/** Énigme 2 : taper le code à 4 chiffres du sas, retrouvé grâce aux écrans et aux affiches. */
class KeypadPuzzle(
    private val stage: Stage,
    private val kit: PanelKit,
    private val code: IntArray,
    private val onSolved: () -> Unit
) : Puzzle {
    private var done = false
    private var root: Group? = null
    private var status: Label? = null
    private var display: Label? = null
    private val entered = ArrayList<Int>()

    override val solved: Boolean get() = done
    override val isOpen: Boolean get() = root != null

    override fun open() {
        if (done || root != null) return
        entered.clear()
        val w = stage.viewport.worldWidth
        val h = stage.viewport.worldHeight
        val px = (w - PANEL_W) / 2f
        val py = (h - PANEL_H) / 2f
        val group = Group()
        group.addActor(kit.box(Color(0f, 0f, 0f, 0.65f), 0f, 0f, w, h))
        group.addActor(kit.box(Color(0.10f, 0.14f, 0.20f, 0.97f), px, py, PANEL_W, PANEL_H))
        group.addActor(kit.label("DIGICODE DU SAS", Color.CYAN, px, py + PANEL_H - 34f, PANEL_W))
        group.addActor(kit.box(Color(0.02f, 0.04f, 0.06f, 1f), px + 120f, py + 206f, 280f, 44f))
        val shown = kit.label("", Color.GREEN, px + 120f, py + 218f, 280f)
        group.addActor(shown)
        display = shown
        for (n in 0 until 10) {
            val digit = (n + 1) % 10
            val x = px + 61f + (n % 5) * 82f
            val y = py + 144f - (n / 5) * 56f
            val key = kit.box(KEY, x, y, 70f, 46f)
            kit.click(key) { onDigit(digit) }
            group.addActor(key)
            group.addActor(kit.label(digit.toString(), Color.WHITE, x, y + 13f, 70f))
        }
        val clearBtn = kit.box(KEY, px + 100f, py + 30f, 140f, 38f)
        kit.click(clearBtn) { entered.clear(); refresh(); say("Code efface.") }
        group.addActor(clearBtn)
        group.addActor(kit.label("EFFACER", Color.WHITE, px + 100f, py + 39f, 140f))
        val closeBtn = kit.box(Color(0.35f, 0.15f, 0.15f, 1f), px + 280f, py + 30f, 140f, 38f)
        kit.click(closeBtn) { close() }
        group.addActor(closeBtn)
        group.addActor(kit.label("FERMER", Color.WHITE, px + 280f, py + 39f, 140f))
        val info = kit.label("Entre le code a 4 chiffres.", Color.WHITE, px, py + 6f, PANEL_W)
        group.addActor(info)
        status = info
        root = group
        stage.addActor(group)
        refresh()
    }

    override fun close() {
        root?.remove()
        root = null
    }

    private fun onDigit(digit: Int) {
        if (entered.size >= code.size) return
        entered.add(digit)
        refresh()
        if (entered.size == code.size) check()
    }

    private fun check() {
        if (entered.indices.all { entered[it] == code[it] }) {
            done = true
            close()
            onSolved()
        } else {
            entered.clear()
            refresh()
            say("Code refuse.")
        }
    }

    private fun refresh() {
        val parts = ArrayList<String>()
        for (i in 0 until code.size) {
            parts.add(if (i < entered.size) entered[i].toString() else "_")
        }
        display?.setText(parts.joinToString(" "))
    }

    private fun say(text: String) {
        status?.setText(text)
    }

    private companion object {
        const val PANEL_W = 520f
        const val PANEL_H = 300f
        val KEY = Color(0.22f, 0.30f, 0.42f, 1f)
    }
}
