package com.lyam.jeux.puzzles

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.lyam.jeux.ui.PanelKit

/** Énigme 1 : brancher les quatre câbles sur les bonnes prises pour rétablir le courant. */
class PowerPuzzle(
    private val stage: Stage,
    private val kit: PanelKit,
    private val onSolved: () -> Unit
) : Puzzle {
    private var done = false
    private var root: Group? = null
    private var status: Label? = null
    private val slotImages = ArrayList<Image>()
    private val cableImages = ArrayList<Image>()
    private val slots = IntArray(COUNT) { -1 }
    private val placed = BooleanArray(COUNT)
    private var selected = -1

    override val solved: Boolean get() = done
    override val isOpen: Boolean get() = root != null

    override fun open() {
        if (done || root != null) return
        val w = stage.viewport.worldWidth
        val h = stage.viewport.worldHeight
        val px = (w - PANEL_W) / 2f
        val py = (h - PANEL_H) / 2f
        val group = Group()
        group.addActor(kit.box(Color(0f, 0f, 0f, 0.65f), 0f, 0f, w, h))
        group.addActor(kit.box(Color(0.10f, 0.14f, 0.20f, 0.97f), px, py, PANEL_W, PANEL_H))
        group.addActor(kit.label("COFFRET ELECTRIQUE", Color.CYAN, px, py + PANEL_H - 34f, PANEL_W))
        slotImages.clear()
        cableImages.clear()
        val startX = px + (PANEL_W - (COUNT * 80f + (COUNT - 1) * 30f)) / 2f
        for (i in 0 until COUNT) {
            val x = startX + i * 110f
            val slot = kit.box(EMPTY, x, py + 150f, 80f, 80f)
            onClick(slot) { onSlot(i) }
            group.addActor(slot)
            group.addActor(kit.label("PRISE " + (i + 1), Color.LIGHT_GRAY, x - 10f, py + 126f, 100f))
            slotImages.add(slot)
            val cable = kit.box(CableColors.colors[i], x, py + 70f, 80f, 40f)
            onClick(cable) { onCable(i) }
            group.addActor(cable)
            group.addActor(kit.label(CableColors.names[i], Color.BLACK, x, py + 80f, 80f))
            cableImages.add(cable)
        }
        val closeBtn = kit.box(Color(0.35f, 0.15f, 0.15f, 1f),
            px + PANEL_W - 100f, py + PANEL_H - 44f, 90f, 34f)
        onClick(closeBtn) { close() }
        group.addActor(closeBtn)
        group.addActor(kit.label("FERMER", Color.WHITE, px + PANEL_W - 100f, py + PANEL_H - 36f, 90f))
        val info = kit.label("Choisis un cable, puis une prise.", Color.WHITE, px, py + 24f, PANEL_W)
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

    private fun onClick(actor: Actor, action: () -> Unit) {
        actor.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                action()
            }
        })
    }

    private fun onCable(index: Int) {
        if (placed[index]) return
        selected = index
        say("Cable " + CableColors.names[index] + " en main. Choisis une prise.")
        refresh()
    }

    private fun onSlot(index: Int) {
        if (slots[index] >= 0) {
            placed[slots[index]] = false
            slots[index] = -1
            say("Cable debranche.")
            refresh()
            return
        }
        if (selected < 0) {
            say("Prends d'abord un cable.")
            return
        }
        slots[index] = selected
        placed[selected] = true
        selected = -1
        say("Cable branche.")
        refresh()
        if (slots.all { it >= 0 }) check()
    }

    private fun check() {
        if (slots.contentEquals(CableColors.solution)) {
            done = true
            close()
            onSolved()
        } else {
            slots.fill(-1)
            placed.fill(false)
            selected = -1
            refresh()
            say("Etincelles ! Mauvais ordre. Les cables se debranchent.")
        }
    }

    private fun say(text: String) {
        status?.setText(text)
    }

    private fun refresh() {
        for (i in 0 until COUNT) {
            slotImages[i].color = if (slots[i] >= 0) CableColors.colors[slots[i]] else EMPTY
            val c = CableColors.colors[i]
            val alpha = if (placed[i]) 0.2f else if (i == selected) 1f else 0.7f
            cableImages[i].color = Color(c.r, c.g, c.b, alpha)
        }
    }

    private companion object {
        const val COUNT = 4
        const val PANEL_W = 520f
        const val PANEL_H = 280f
        val EMPTY = Color(0.25f, 0.28f, 0.33f, 1f)
    }
}
