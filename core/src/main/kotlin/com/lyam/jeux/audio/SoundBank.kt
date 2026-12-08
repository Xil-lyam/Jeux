package com.lyam.jeux.audio

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.audio.Sound

/** Les bruitages du jeu, fabriqués en code puis écrits en WAV dans le stockage privé de l'appli. */
class SoundBank {
    enum class Fx { CLICK, OK, DOOR, LAUNCH }

    private val sounds = HashMap<Fx, Sound>()

    init {
        add(Fx.CLICK, ToneMaker.sweep(900f, 900f, 0.05f))
        add(Fx.OK, ToneMaker.sweep(520f, 780f, 0.4f))
        add(Fx.DOOR, ToneMaker.rumble(1.2f, 0.7f))
        add(Fx.LAUNCH, ToneMaker.rumble(10f, 1f))
    }

    /** Si le son ne peut pas être créé, le jeu continue simplement sans lui. */
    private fun add(fx: Fx, samples: ShortArray) {
        try {
            val file = Gdx.files.local("sfx_" + fx.name.lowercase() + ".wav")
            file.writeBytes(ToneMaker.wav(samples), false)
            sounds[fx] = Gdx.audio.newSound(file)
        } catch (e: Exception) {
            Gdx.app.log("SoundBank", "son ignore : " + fx.name)
        }
    }

    fun play(fx: Fx, volume: Float = 0.6f) {
        sounds[fx]?.play(volume)
    }

    fun dispose() {
        for (sound in sounds.values) sound.dispose()
    }
}
