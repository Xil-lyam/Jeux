package com.lyam.jeux.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.Stage

/** Bouton INDICE : il apparaît quand le joueur n'a pas progressé depuis 60 secondes. */
class HintButton(
    private val stage: Stage,
    kit: PanelKit,
    private val onPress: () -> Unit
) {
    private val group = Group()
    private var idle = 0f

    init {
        val background = kit.box(Color(0.15f, 0.30f, 0.45f, 0.9f), 0f, 0f, 90f, 34f)
        kit.click(background) { press() }
        group.addActor(background)
        group.addActor(kit.label("INDICE", Color.WHITE, 0f, 7f, 90f))
        group.isVisible = false
        stage.addActor(group)
        layout()
    }

    /** Replace le bouton à droite de l'écran (à rappeler après un redimensionnement). */
    fun layout() {
        group.setPosition(stage.viewport.worldWidth - 100f, stage.viewport.worldHeight - 90f)
    }

    /** Relance le compte à rebours de 60 secondes et cache le bouton. */
    fun reset() {
        idle = 0f
        group.isVisible = false
    }

    fun update(delta: Float, blocked: Boolean) {
        idle += delta
        group.isVisible = idle >= DELAY && !blocked
    }

    private fun press() {
        reset()
        onPress()
    }

    private companion object {
        const val DELAY = 60f
    }
}
