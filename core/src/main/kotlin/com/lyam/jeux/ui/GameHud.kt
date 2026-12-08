package com.lyam.jeux.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Touchpad
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.viewport.ScreenViewport

class GameHud {
    val stage = Stage(ScreenViewport())
    private val backgroundTexture = createCircle(Color(0.12f, 0.20f, 0.28f, 0.65f))
    private val knobTexture = createCircle(Color(0.15f, 0.75f, 0.95f, 0.95f))
    private val font = BitmapFont()
    private val touchpad: Touchpad

    val moveX: Float get() = touchpad.knobPercentX
    val moveY: Float get() = touchpad.knobPercentY

    init {
        val style = Touchpad.TouchpadStyle()
        style.background = TextureRegionDrawable(backgroundTexture)
        style.knob = TextureRegionDrawable(knobTexture)
        touchpad = Touchpad(10f, style)
        touchpad.setBounds(25f, 25f, 145f, 145f)
        stage.addActor(touchpad)
        val label = Label("MISSION : REPARER LA BASE",
            Label.LabelStyle(font, Color.CYAN))
        label.setPosition(24f, Gdx.graphics.height - 45f)
        stage.addActor(label)
    }

    private fun createCircle(color: Color): Texture {
        val pixmap = Pixmap(128, 128, Pixmap.Format.RGBA8888)
        pixmap.setColor(color)
        pixmap.fillCircle(64, 64, 62)
        val texture = Texture(pixmap)
        pixmap.dispose()
        return texture
    }

    fun render(delta: Float) { stage.act(delta); stage.draw() }
    fun resize(width: Int, height: Int) { stage.viewport.update(width, height, true) }
    fun dispose() {
        stage.dispose()
        font.dispose()
        backgroundTexture.dispose()
        knobTexture.dispose()
    }
}
