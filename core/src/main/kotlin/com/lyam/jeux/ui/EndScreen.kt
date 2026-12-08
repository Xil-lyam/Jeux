package com.lyam.jeux.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.utils.viewport.ScreenViewport

/** Écran de fin : fond noir, message de victoire et bouton pour quitter. */
class EndScreen(private val kit: PanelKit) {
    private val stage = Stage(ScreenViewport().also { it.unitsPerPixel = 1f / Gdx.graphics.density })

    fun show() {
        stage.viewport.update(Gdx.graphics.width, Gdx.graphics.height, true)
        val w = stage.viewport.worldWidth
        val h = stage.viewport.worldHeight
        stage.addActor(kit.box(Color.BLACK, 0f, 0f, w, h))
        stage.addActor(kit.label("MISSION ACCOMPLIE", Color.CYAN, 0f, h / 2f + 60f, w))
        stage.addActor(kit.label("La fusee a decolle. L'astronaute rentre chez lui.", Color.WHITE, 0f, h / 2f + 20f, w))
        stage.addActor(kit.label("Merci d'avoir joue !", Color.WHITE, 0f, h / 2f - 10f, w))
        val quit = kit.box(Color(0.35f, 0.15f, 0.15f, 1f), w / 2f - 70f, h / 2f - 80f, 140f, 38f)
        kit.click(quit) { Gdx.app.exit() }
        stage.addActor(quit)
        stage.addActor(kit.label("QUITTER", Color.WHITE, w / 2f - 70f, h / 2f - 71f, 140f))
        Gdx.input.inputProcessor = stage
    }

    fun render(delta: Float) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        stage.act(delta)
        stage.draw()
    }

    fun resize(width: Int, height: Int) {
        stage.viewport.update(width, height, true)
    }

    fun dispose() {
        stage.dispose()
    }
}
