package com.lyam.jeux.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Touchable
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Align

/** Petite boîte à outils pour dessiner les panneaux d'énigmes (rectangles et textes). */
class PanelKit {
    private val font = BitmapFont().also { it.data.setScale(1.2f) }
    private val whiteTexture = createWhite()
    private val drawable = TextureRegionDrawable(TextureRegion(whiteTexture))

    private fun createWhite(): Texture {
        val pixmap = Pixmap(2, 2, Pixmap.Format.RGBA8888)
        pixmap.setColor(Color.WHITE)
        pixmap.fill()
        val texture = Texture(pixmap)
        pixmap.dispose()
        return texture
    }

    /** Rectangle plein de la couleur donnée. */
    fun box(color: Color, x: Float, y: Float, w: Float, h: Float): Image {
        val image = Image(drawable)
        image.color = color
        image.setBounds(x, y, w, h)
        return image
    }

    /** Texte centré, qui ne bloque pas les touches. */
    fun label(text: String, color: Color, x: Float, y: Float, w: Float): Label {
        val label = Label(text, Label.LabelStyle(font, color))
        label.setAlignment(Align.center)
        label.setBounds(x, y, w, 20f)
        label.touchable = Touchable.disabled
        return label
    }

    /** Exécute l'action quand on touche l'acteur. */
    fun click(actor: Actor, action: () -> Unit) {
        actor.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                action()
            }
        })
    }

    fun dispose() {
        font.dispose()
        whiteTexture.dispose()
    }
}
