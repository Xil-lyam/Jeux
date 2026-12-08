package com.lyam.jeux.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Touchpad
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.ScreenViewport

/** Interface : joystick, réticule, bouton Agir, textes. Unités = dp. */
class GameHud {
    private val ui = Gdx.graphics.density.coerceIn(1f, 4f)
    val stage = Stage(ScreenViewport().also { it.unitsPerPixel = 1f / ui })
    private val padTexture = createCircle(Color(0.12f, 0.20f, 0.28f, 0.65f))
    private val knobTexture = createCircle(Color(0.15f, 0.75f, 0.95f, 0.95f))
    private val buttonTexture = createCircle(Color(0.95f, 0.55f, 0.10f, 0.80f))
    private val reticleTexture = createReticle()
    private val font = BitmapFont().also { it.data.setScale(1.2f) }
    private val touchpad: Touchpad
    private val reticle = Image(TextureRegion(reticleTexture))
    private val actButton = Image(TextureRegionDrawable(TextureRegion(buttonTexture)))
    private val mission = makeLabel("MISSION : REPARER LA BASE", Color.CYAN)
    private val prompt = makeLabel("", Color.WHITE)
    private val message = makeLabel("", Color.YELLOW)
    private val actLabel = makeLabel("AGIR", Color.WHITE)
    private var actPressed = false
    private var messageTimer = 0f
    val moveX: Float get() = touchpad.knobPercentX
    val moveY: Float get() = touchpad.knobPercentY

    init {
        val style = Touchpad.TouchpadStyle()
        style.background = TextureRegionDrawable(TextureRegion(padTexture))
        style.knob = TextureRegionDrawable(TextureRegion(knobTexture)).also { it.minWidth = 56f; it.minHeight = 56f }
        touchpad = Touchpad(10f, style)
        reticle.touchable = Touchable.disabled
        prompt.setAlignment(Align.center)
        message.setAlignment(Align.center)
        actLabel.setAlignment(Align.center)
        actButton.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                actPressed = true
            }
        })
        stage.addActor(touchpad)
        stage.addActor(mission)
        stage.addActor(reticle)
        stage.addActor(prompt)
        stage.addActor(message)
        stage.addActor(actButton)
        stage.addActor(actLabel)
        stage.viewport.update(Gdx.graphics.width, Gdx.graphics.height, true)
        layout()
    }

    private fun makeLabel(text: String, color: Color): Label {
        val label = Label(text, Label.LabelStyle(font, color))
        label.touchable = Touchable.disabled
        return label
    }

    private fun layout() {
        val w = stage.viewport.worldWidth
        val h = stage.viewport.worldHeight
        touchpad.setBounds(20f, 20f, 130f, 130f)
        mission.setPosition(16f, h - 30f)
        reticle.setPosition(w / 2f - reticle.width / 2f, h / 2f - reticle.height / 2f)
        prompt.setBounds(w / 2f - 150f, h / 2f - 60f, 300f, 24f)
        message.setBounds(w / 2f - 250f, 24f, 500f, 24f)
        actButton.setBounds(w - 130f, 30f, 100f, 100f)
        actLabel.setBounds(w - 130f, 70f, 100f, 20f)
    }

    private fun createCircle(color: Color): Texture {
        val pixmap = Pixmap(128, 128, Pixmap.Format.RGBA8888)
        pixmap.setColor(color)
        pixmap.fillCircle(64, 64, 62)
        return toTexture(pixmap)
    }

    private fun createReticle(): Texture {
        val pixmap = Pixmap(32, 32, Pixmap.Format.RGBA8888)
        pixmap.setColor(1f, 1f, 1f, 1f)
        pixmap.drawCircle(16, 16, 7)
        pixmap.fillCircle(16, 16, 2)
        return toTexture(pixmap)
    }

    private fun toTexture(pixmap: Pixmap): Texture {
        val texture = Texture(pixmap)
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        pixmap.dispose()
        return texture
    }

    /** Vrai une seule fois après un appui sur Agir. */
    fun consumeAct(): Boolean {
        val pressed = actPressed
        actPressed = false
        return pressed
    }

    fun showMessage(text: String) {
        message.setText(text)
        messageTimer = 3.5f
    }

    fun setPrompt(text: String) {
        if (prompt.text.toString() != text) prompt.setText(text)
    }

    fun setAiming(on: Boolean) {
        reticle.color = if (on) Color.CYAN else Color.WHITE
    }

    fun render(delta: Float) {
        if (messageTimer > 0f) {
            messageTimer -= delta
            if (messageTimer <= 0f) message.setText("")
        }
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST)
        stage.act(delta)
        stage.draw()
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST)
    }

    fun resize(width: Int, height: Int) {
        stage.viewport.update(width, height, true)
        layout()
    }

    fun dispose() {
        stage.dispose()
        font.dispose()
        padTexture.dispose()
        knobTexture.dispose()
        buttonTexture.dispose()
        reticleTexture.dispose()
    }
}
