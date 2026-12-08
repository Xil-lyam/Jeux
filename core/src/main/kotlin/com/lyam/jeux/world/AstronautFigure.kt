package com.lyam.jeux.world

import com.badlogic.gdx.graphics.Camera
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.VertexAttributes.Usage
import com.badlogic.gdx.graphics.g3d.Environment
import com.badlogic.gdx.graphics.g3d.Material
import com.badlogic.gdx.graphics.g3d.Model
import com.badlogic.gdx.graphics.g3d.ModelBatch
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.attributes.FloatAttribute
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.math.Matrix4
import com.badlogic.gdx.math.Vector3
import kotlin.math.PI
import kotlin.math.sin

/**
 * Astronaute construit par le code (aucun fichier .glb, donc pas de souci Draco).
 * Les bras et les jambes sont des noeuds séparés : ils bougent quand il marche.
 * Taille : environ 1,8 m, les pieds sont à y = 0.
 */
class AstronautFigure(x: Float = 0f, z: Float = 0f, yawDegrees: Float = 0f) {
    private val model: Model
    val instance: ModelInstance

    private val armL: com.badlogic.gdx.graphics.g3d.model.Node
    private val armR: com.badlogic.gdx.graphics.g3d.model.Node
    private val legL: com.badlogic.gdx.graphics.g3d.model.Node
    private val legR: com.badlogic.gdx.graphics.g3d.model.Node
    private val head: com.badlogic.gdx.graphics.g3d.model.Node

    var x = x
    var z = z
    var yaw = yawDegrees
    private var phase = 0f
    private var idleTime = 0f

    private val attrs = (Usage.Position or Usage.Normal).toLong()

    private fun mat(r: Float, g: Float, b: Float, shiny: Float = 0f): Material {
        val m = Material(ColorAttribute.createDiffuse(r, g, b, 1f))
        if (shiny > 0f) {
            m.set(ColorAttribute.createSpecular(1f, 1f, 1f, 1f), FloatAttribute.createShininess(shiny))
        }
        return m
    }

    init {
        val mb = ModelBuilder()
        mb.begin()
        val white = mat(0.92f, 0.93f, 0.95f)
        val grey = mat(0.55f, 0.58f, 0.62f)
        val dark = mat(0.18f, 0.2f, 0.24f)
        val orange = mat(0.95f, 0.45f, 0.1f)
        val visorMat = mat(0.08f, 0.12f, 0.2f, 60f)
        val glow = Material(ColorAttribute.createDiffuse(0.1f, 0.9f, 1f, 1f),
            ColorAttribute.createEmissive(0.1f, 0.9f, 1f, 1f))
        val t = Matrix4()

        fun node(id: String, px: Float, py: Float, pz: Float) {
            val n = mb.node()
            n.id = id
            n.translation.set(px, py, pz)
        }

        // Tronc
        node("torso", 0f, 0f, 0f)
        mb.part("torso", GL20.GL_TRIANGLES, attrs, white).apply {
            setVertexTransform(t.setToTranslation(0f, 1.15f, 0f)); box(0.52f, 0.62f, 0.3f)
        }
        mb.part("belt", GL20.GL_TRIANGLES, attrs, grey).apply {
            setVertexTransform(t.setToTranslation(0f, 0.86f, 0f)); box(0.54f, 0.08f, 0.32f)
        }
        mb.part("chest", GL20.GL_TRIANGLES, attrs, dark).apply {
            setVertexTransform(t.setToTranslation(0f, 1.25f, 0.155f)); box(0.26f, 0.2f, 0.02f)
        }
        mb.part("light", GL20.GL_TRIANGLES, attrs, glow).apply {
            setVertexTransform(t.setToTranslation(-0.06f, 1.27f, 0.17f)); box(0.06f, 0.04f, 0.01f)
        }
        mb.part("light2", GL20.GL_TRIANGLES, attrs, orange).apply {
            setVertexTransform(t.setToTranslation(0.06f, 1.22f, 0.17f)); box(0.06f, 0.04f, 0.01f)
        }
        // Sac à dos
        mb.part("pack", GL20.GL_TRIANGLES, attrs, grey).apply {
            setVertexTransform(t.setToTranslation(0f, 1.2f, -0.26f)); box(0.42f, 0.55f, 0.22f)
        }
        mb.part("tank", GL20.GL_TRIANGLES, attrs, orange).apply {
            setVertexTransform(t.setToTranslation(0f, 1.22f, -0.39f)); box(0.3f, 0.3f, 0.05f)
        }

        // Tête : casque blanc + visière
        node("head", 0f, 1.5f, 0f)
        mb.part("helmet", GL20.GL_TRIANGLES, attrs, white).apply {
            setVertexTransform(t.setToTranslation(0f, 0.17f, 0f)); sphere(0.4f, 0.4f, 0.4f, 20, 14)
        }
        mb.part("visor", GL20.GL_TRIANGLES, attrs, visorMat).apply {
            setVertexTransform(t.setToTranslation(0f, 0.17f, 0.07f)); sphere(0.33f, 0.26f, 0.3f, 20, 14)
        }

        // Bras (pivot à l'épaule)
        for (side in listOf(-1f, 1f)) {
            val id = if (side < 0) "armL" else "armR"
            node(id, side * 0.36f, 1.4f, 0f)
            mb.part(id, GL20.GL_TRIANGLES, attrs, white).apply {
                setVertexTransform(t.setToTranslation(0f, -0.26f, 0f)); cylinder(0.15f, 0.55f, 0.15f, 12)
            }
            mb.part(id + "g", GL20.GL_TRIANGLES, attrs, grey).apply {
                setVertexTransform(t.setToTranslation(0f, -0.58f, 0f)); sphere(0.17f, 0.17f, 0.17f, 10, 8)
            }
        }

        // Jambes (pivot à la hanche)
        for (side in listOf(-1f, 1f)) {
            val id = if (side < 0) "legL" else "legR"
            node(id, side * 0.14f, 0.84f, 0f)
            mb.part(id, GL20.GL_TRIANGLES, attrs, white).apply {
                setVertexTransform(t.setToTranslation(0f, -0.35f, 0f)); cylinder(0.19f, 0.7f, 0.19f, 12)
            }
            mb.part(id + "b", GL20.GL_TRIANGLES, attrs, grey).apply {
                setVertexTransform(t.setToTranslation(0f, -0.78f, 0.03f)); box(0.2f, 0.12f, 0.3f)
            }
        }

        model = mb.end()
        instance = ModelInstance(model)
        armL = instance.getNode("armL")
        armR = instance.getNode("armR")
        legL = instance.getNode("legL")
        legR = instance.getNode("legR")
        head = instance.getNode("head")
        pose(0f, 0f)
    }

    private fun swing(node: com.badlogic.gdx.graphics.g3d.model.Node, degrees: Float) {
        node.rotation.setFromAxis(Vector3.X, degrees)
    }

    private fun pose(walk: Float, idle: Float) {
        swing(legL, walk * 35f)
        swing(legR, -walk * 35f)
        swing(armL, -walk * 30f + idle * 2f)
        swing(armR, walk * 30f - idle * 2f)
        head.rotation.setFromAxis(Vector3.Y, idle * 8f)
        instance.transform.setToTranslation(x, 0f, z).rotate(Vector3.Y, yaw)
        instance.calculateTransforms()
    }

    /** À appeler à chaque image. walking = true fait marcher l'astronaute sur place. */
    fun update(delta: Float, walking: Boolean = false) {
        idleTime += delta
        val idle = sin(idleTime * 1.2f)
        if (walking) phase += delta * 6f
        val walk = if (walking) sin(phase) else 0f
        pose(walk, idle)
    }

    fun render(batch: ModelBatch, environment: Environment) {
        batch.render(instance, environment)
    }

    /** Fait tourner l'astronaute pour regarder la caméra. */
    fun faceCamera(camera: Camera) {
        val dx = camera.position.x - x
        val dz = camera.position.z - z
        yaw = (Math.atan2(dx.toDouble(), dz.toDouble()) * 180.0 / PI).toFloat()
    }

    fun dispose() = model.dispose()
}
