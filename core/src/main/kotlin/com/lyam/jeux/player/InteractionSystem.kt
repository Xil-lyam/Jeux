package com.lyam.jeux.player

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Camera
import com.badlogic.gdx.math.Intersector
import com.badlogic.gdx.math.Vector3
import com.lyam.jeux.world.InteractiveObject

/** Lance un rayon depuis le réticule (centre de l'écran) et trouve l'objet visé. */
class InteractionSystem(private val objects: List<InteractiveObject>) {
    var target: InteractiveObject? = null
        private set
    val hitPoint = Vector3()
    private val tmp = Vector3()

    fun update(camera: Camera) {
        val ray = camera.getPickRay(Gdx.graphics.width / 2f, Gdx.graphics.height / 2f)
        var best: InteractiveObject? = null
        var bestDistance = MAX_DISTANCE
        for (obj in objects) {
            if (Intersector.intersectRayBounds(ray, obj.bounds, tmp)) {
                val distance = ray.origin.dst(tmp)
                if (distance < bestDistance) {
                    bestDistance = distance
                    best = obj
                    hitPoint.set(tmp)
                }
            }
        }
        if (best !== target) {
            target?.setHighlighted(false)
            best?.setHighlighted(true)
            target = best
        }
    }

    private companion object {
        const val MAX_DISTANCE = 2.6f
    }
}
