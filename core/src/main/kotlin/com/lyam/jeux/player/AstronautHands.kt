package com.lyam.jeux.player

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Camera
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.VertexAttributes
import com.badlogic.gdx.graphics.g3d.Environment
import com.badlogic.gdx.graphics.g3d.Material
import com.badlogic.gdx.graphics.g3d.ModelBatch
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.math.Vector3
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin

/** Deux mains gantées dessinées après un vidage du depth buffer. */
class AstronautHands {
    private val attributes = (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong()
    private val armModel = ModelBuilder().createBox(
        0.19f, 0.19f, 0.55f,
        Material(ColorAttribute.createDiffuse(Color(0.16f, 0.22f, 0.34f, 1f))),
        attributes
    )
    private val gloveModel = ModelBuilder().createBox(
        0.23f, 0.19f, 0.25f,
        Material(ColorAttribute.createDiffuse(Color(0.88f, 0.92f, 0.96f, 1f))),
        attributes
    )
    private val leftArm = ModelInstance(armModel)
    private val rightArm = ModelInstance(armModel)
    private val leftGlove = ModelInstance(gloveModel)
    private val rightGlove = ModelInstance(gloveModel)

    private val reachPoint = Vector3()
    private var hasPoint = false
    private var timer = 0f
    private val right = Vector3()
    private val up = Vector3()
    private val armPos = Vector3()
    private val glovePos = Vector3()
    private val move = Vector3()

    /** Lance l'animation de tendre les mains vers un point (ou vers l'avant si null). */
    fun reach(point: Vector3?) {
        timer = DURATION
        hasPoint = point != null
        if (point != null) reachPoint.set(point)
    }

    fun render(
        batch: ModelBatch, camera: Camera, environment: Environment,
        phase: Float, moving: Boolean, delta: Float
    ) {
        timer = max(0f, timer - delta)
        val amount = if (timer > 0f) sin((1f - timer / DURATION) * PI.toFloat()) else 0f
        val bob = if (moving) sin(phase) * 0.025f else 0f
        right.set(camera.direction).crs(camera.up).nor()
        up.set(right).crs(camera.direction).nor()
        place(camera, leftArm, leftGlove, -1f, bob, amount)
        place(camera, rightArm, rightGlove, 1f, bob, amount)

        Gdx.gl.glClear(GL20.GL_DEPTH_BUFFER_BIT)
        batch.begin(camera)
        batch.render(leftArm, environment)
        batch.render(rightArm, environment)
        batch.render(leftGlove, environment)
        batch.render(rightGlove, environment)
        batch.end()
    }

    private fun place(
        camera: Camera, arm: ModelInstance, glove: ModelInstance,
        side: Float, bob: Float, amount: Float
    ) {
        val dir = camera.direction
        armPos.set(camera.position).mulAdd(dir, 0.68f)
            .mulAdd(right, side * 0.29f).mulAdd(up, -0.38f + bob)
        glovePos.set(camera.position).mulAdd(dir, 1.02f)
            .mulAdd(right, side * 0.29f).mulAdd(up, -0.30f + bob)
        if (amount > 0f) {
            if (hasPoint) {
                move.set(reachPoint).mulAdd(right, side * 0.15f)
                    .mulAdd(dir, -0.12f).sub(glovePos)
                if (move.len() > 0.9f) move.setLength(0.9f)
            } else {
                move.set(dir).scl(0.3f)
            }
            move.scl(amount)
            glovePos.add(move)
            armPos.mulAdd(move, 0.5f)
        }
        glove.transform.setToWorld(glovePos, dir, camera.up)
        arm.transform.setToWorld(armPos, dir, camera.up)
    }

    fun dispose() {
        armModel.dispose()
        gloveModel.dispose()
    }

    private companion object {
        const val DURATION = 0.45f
    }
}
