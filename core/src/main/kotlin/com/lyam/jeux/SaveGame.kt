package com.lyam.jeux

import com.badlogic.gdx.Gdx

/** Sauvegarde l'avancement (nombre d'énigmes résolues) avec les Preferences de libGDX. */
class SaveGame {
    private val prefs = Gdx.app.getPreferences("mission_astrale")

    fun load(): Int = prefs.getInteger("progress", 0)

    fun store(progress: Int) {
        prefs.putInteger("progress", progress)
        prefs.flush()
    }
}
