package com.lyam.jeux.world

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.PerspectiveCamera
import com.badlogic.gdx.graphics.VertexAttributes
import com.badlogic.gdx.graphics.g3d.Environment
import com.badlogic.gdx.graphics.g3d.Material
import com.badlogic.gdx.graphics.g3d.Model
import com.badlogic.gdx.graphics.g3d.ModelBatch
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.math.Vector3
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/** Scène du décollage vue de l'extérieur : flammes, tremblement, fusée qui monte vers les étoiles. */
class LaunchScene {
    private class Part(val instance: ModelInstance, val x: Float, val y: Float, val z: Float)

    private val models = ArrayList<Model>()
    private val rocket = ArrayList<Part>()
    private val scenery = ArrayList<ModelInstance>()
    private val flames = ArrayList<ModelInstance>()
    private val attributes = (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong()
    private val environment = Environment()
    private val camera = PerspectiveCamera(60f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
    private var time = 0f
    private var rise = 0f

    /** Vrai quand l'animation est terminée : on peut afficher l'écran de fin. */
    val finished: Boolean get() = time > END_TIME

    init {
        camera.near = 0.3f
        camera.far = 400f
        environment.set(ColorAttribute.createAmbientLight(0.45f, 0.45f, 0.55f, 1f))
        environment.add(DirectionalLight().set(Color(0.9f, 0.9f, 1f, 1f), Vector3(-0.5f, -1f, -0.6f)))
        val white = Color(0.9f, 0.92f, 0.96f, 1f)
        val red = Color(0.8f, 0.15f, 0.12f, 1f)
        part(track(ModelBuilder().createCylinder(2.4f, 6f, 2.4f, 20, mat(white, false), attributes)), 0f, 3.5f, 0f)
        part(track(ModelBuilder().createCone(2.4f, 2.2f, 2.4f, 20, mat(red, false), attributes)), 0f, 7.6f, 0f)
        part(track(ModelBuilder().createCylinder(2.5f, 0.5f, 2.5f, 20, mat(red, false), attributes)), 0f, 5.9f, 0f)
        part(track(ModelBuilder().createBox(0.7f, 0.7f, 0.15f, mat(Color(0.3f, 0.7f, 1f, 1f), true), attributes)), 0f, 4.6f, 1.2f)
        for (fin in FINS) {
            part(track(ModelBuilder().createBox(fin[2], 1.8f, fin[3], mat(red, false), attributes)), fin[0], 1.4f, fin[1])
        }
        scenic(track(ModelBuilder().createBox(120f, 0.4f, 120f, mat(Color(0.35f, 0.25f, 0.2f, 1f), false), attributes)), 0f, -0.2f, 0f)
        scenic(track(ModelBuilder().createBox(7f, 0.3f, 7f, mat(Color(0.4f, 0.42f, 0.46f, 1f), false), attributes)), 0f, 0.15f, 0f)
        val starModel = track(ModelBuilder().createBox(0.3f, 0.3f, 0.3f, mat(white, true), attributes))
        val random = Random(7)
        for (i in 0 until 70) {
            scenic(starModel, random.nextFloat() * 140f - 70f, 12f + random.nextFloat() * 90f, -30f - random.nextFloat() * 40f)
        }
        val outer = Color(1f, 0.45f, 0.05f, 1f)
        val inner = Color(1f, 0.95f, 0.4f, 1f)
        flames.add(ModelInstance(track(ModelBuilder().createCone(1.8f, HEIGHTS[0], 1.8f, 16, mat(outer, true), attributes))))
        flames.add(ModelInstance(track(ModelBuilder().createCone(1f, HEIGHTS[1], 1f, 16, mat(inner, true), attributes))))
    }

    private fun track(model: Model): Model {
        models.add(model)
        return model
    }

    private fun mat(color: Color, glow: Boolean): Material {
        val material = Material(ColorAttribute.createDiffuse(color))
        if (glow) material.set(ColorAttribute.createEmissive(color))
        return material
    }

    private fun part(model: Model, x: Float, y: Float, z: Float) {
        rocket.add(Part(ModelInstance(model), x, y, z))
    }

    private fun scenic(model: Model, x: Float, y: Float, z: Float) {
        val instance = ModelInstance(model)
        instance.transform.setToTranslation(x, y, z)
        scenery.add(instance)
    }

    fun update(delta: Float) {
        time += delta
        rise = if (time > LIFT_OFF) 0.9f * (time - LIFT_OFF) * (time - LIFT_OFF) else 0f
        for (p in rocket) p.instance.transform.setToTranslation(p.x, p.y + rise, p.z)
        val grow = min(1f, time / 2f)
        for (i in flames.indices) {
            val s = max(0.05f, grow * (1f + 0.2f * sin(time * 45f + i * 2f)))
            flames[i].transform.setToTranslation(0f, 0.5f + rise - HEIGHTS[i] * s / 2f, 0f)
                .rotate(Vector3.X, 180f).scale(1f, s, 1f)
        }
        val amp = if (time < LIFT_OFF) 0.015f + 0.06f * time / LIFT_OFF else max(0.02f, 0.075f - 0.006f * (time - LIFT_OFF))
        camera.position.set(sin(time * 53f) * amp, 3f + sin(time * 67f + 1f) * amp, 22f)
        camera.up.set(0f, 1f, 0f)
        camera.lookAt(0f, min(45f, 6f + rise * 0.55f), 0f)
        camera.update()
    }

    fun render(batch: ModelBatch) {
        val night = 1f - min(1f, rise / 60f)
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST)
        Gdx.gl.glClearColor(0.02f * night, 0.04f * night, 0.10f * night + 0.01f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)
        batch.begin(camera)
        for (instance in scenery) batch.render(instance, environment)
        for (p in rocket) batch.render(p.instance, environment)
        if (time > 0.3f) for (flame in flames) batch.render(flame, environment)
        batch.end()
    }

    fun resize(width: Int, height: Int) {
        camera.viewportWidth = width.toFloat()
        camera.viewportHeight = height.toFloat()
    }

    fun dispose() {
        for (model in models) model.dispose()
    }

    private companion object {
        const val LIFT_OFF = 3f
        const val END_TIME = 12f
        val HEIGHTS = floatArrayOf(3f, 2.2f)
        val FINS = arrayOf(
            floatArrayOf(1.45f, 0f, 0.3f, 1.2f), floatArrayOf(-1.45f, 0f, 0.3f, 1.2f),
            floatArrayOf(0f, 1.45f, 1.2f, 0.3f), floatArrayOf(0f, -1.45f, 1.2f, 0.3f)
        )
    }
}
