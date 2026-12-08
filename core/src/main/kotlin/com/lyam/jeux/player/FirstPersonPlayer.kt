package com.lyam.jeux.player

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.graphics.PerspectiveCamera
import com.badlogic.gdx.math.Vector3
import kotlin.math.*

class FirstPersonPlayer(private val obstacles: List<RectObstacle>) {
    val camera = PerspectiveCamera(70f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
    var yaw = -90f
        private set
    private var pitch = 0f
    private var x = 0f
    private var z = 5f
    var walkPhase = 0f
        private set
    private val radius = 0.35f
    private var looking = false
    private var lastX = 0
    private var lastY = 0

    val lookInput = object : InputAdapter() {
        override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
            if (screenX < Gdx.graphics.width * 0.42f) return false
            looking = true
            lastX = screenX
            lastY = screenY
            return true
        }
        override fun touchDragged(screenX: Int, screenY: Int, pointer: Int): Boolean {
            if (!looking) return false
            yaw += (screenX - lastX) * 0.18f
            pitch = (pitch - (screenY - lastY) * 0.18f).coerceIn(-80f, 80f)
            lastX = screenX
            lastY = screenY
            return true
        }
        override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
            looking = false
            return true
        }
    }

    init {
        camera.near = 0.1f
        camera.far = 100f
        updateCamera()
    }

    fun update(delta: Float, touchX: Float, touchY: Float) {
        var mx = touchX
        var my = touchY
        if (Gdx.input.isKeyPressed(Input.Keys.A)) mx -= 1f
        if (Gdx.input.isKeyPressed(Input.Keys.D)) mx += 1f
        if (Gdx.input.isKeyPressed(Input.Keys.W)) my += 1f
        if (Gdx.input.isKeyPressed(Input.Keys.S)) my -= 1f
        val length = sqrt(mx * mx + my * my)
        if (length > 1f) { mx /= length; my /= length }
        val angle = Math.toRadians(yaw.toDouble())
        val fx = cos(angle).toFloat()
        val fz = sin(angle).toFloat()
        val speed = 3f * delta
        val dx = (fx * my - fz * mx) * speed
        val dz = (fz * my + fx * mx) * speed
        if (length > 0.1f) walkPhase += delta * 9f
        x += dx
        resolveCollisions()
        z += dz
        resolveCollisions()
        updateCamera()
    }

    private fun resolveCollisions() {
        for (wall in obstacles) {
            val cx = x.coerceIn(wall.x - wall.halfX, wall.x + wall.halfX)
            val cz = z.coerceIn(wall.z - wall.halfZ, wall.z + wall.halfZ)
            var dx = x - cx
            var dz = z - cz
            var distance = sqrt(dx * dx + dz * dz)
            if (distance < radius) {
                if (distance < 0.001f) { dx = 1f; dz = 0f; distance = 1f }
                val push = radius - distance
                x += dx / distance * push
                z += dz / distance * push
            }
        }
    }

    private fun updateCamera() {
        val yr = Math.toRadians(yaw.toDouble())
        val pr = Math.toRadians(pitch.toDouble())
        camera.position.set(x, 1.65f, z)
        camera.direction.set(
            (cos(yr) * cos(pr)).toFloat(),
            sin(pr).toFloat(),
            (sin(yr) * cos(pr)).toFloat()
        ).nor()
        camera.up.set(Vector3.Y)
        camera.update()
    }

    fun resize(width: Int, height: Int) {
        if (width <= 0 || height <= 0) return
        camera.viewportWidth = width.toFloat()
        camera.viewportHeight = height.toFloat()
        camera.update()
    }
}
