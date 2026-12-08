package com.lyam.jeux.player

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.VertexAttributes
import com.badlogic.gdx.graphics.g3d.*
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.math.Vector3
import kotlin.math.sin

class AstronautHands {
    private val attributes = VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal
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

    fun render(batch: ModelBatch, camera: com.badlogic.gdx.graphics.Camera,
               environment: Environment, phase: Float, moving: Boolean) {
        val bob = if (moving) sin(phase) * 0.025f else 0f
        val direction = camera.direction.cpy().nor()
        val right = direction.cpy().crs(camera.up).nor()
        val up = right.cpy().crs(direction).nor()
        fun position(side: Float, forward: Float, down: Float): Vector3 =
            camera.position.cpy().mulAdd(direction, forward)
                .mulAdd(right, side).mulAdd(up, down + bob)

        leftArm.transform.setToTranslation(position(-0.29f, 0.68f, -0.38f))
        rightArm.transform.setToTranslation(position(0.29f, 0.68f, -0.38f))
        leftGlove.transform.setToTranslation(position(-0.29f, 1.02f, -0.30f))
        rightGlove.transform.setToTranslation(position(0.29f, 1.02f, -0.30f))

        Gdx.gl.glClear(GL20.GL_DEPTH_BUFFER_BIT)
        batch.begin(camera)
        batch.render(leftArm, environment)
        batch.render(rightArm, environment)
        batch.render(leftGlove, environment)
        batch.render(rightGlove, environment)
        batch.end()
    }

    fun dispose() {
        armModel.dispose()
        gloveModel.dispose()
    }
}
