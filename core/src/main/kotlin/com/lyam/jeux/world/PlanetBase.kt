package com.lyam.jeux.world

import com.badlogic.gdx.graphics.Camera
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g3d.Environment
import com.badlogic.gdx.graphics.g3d.Material
import com.badlogic.gdx.graphics.g3d.Model
import com.badlogic.gdx.graphics.g3d.ModelBatch
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.graphics.g3d.attributes.BlendingAttribute
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.math.Vector3
import com.lyam.jeux.player.RectObstacle
import kotlin.math.sin

/** Décor de la base : salle, console, meubles, sas et mur d'indices. */
class PlanetBase {
    private val builder = WorldBuilder()
    private val skins = Skins()
    val obstacles = builder.obstacles
    val interactives = builder.interactives
    val airlock: Airlock
    val tank: TankRoom
    val nav: NavRoom
    val launch: LaunchRoom
    val console: InteractiveObject
    val cabinet: InteractiveObject
    private val clues: ClueWall
    private val screenMaterial: Material
    private val ceilingMaterial: Material
    private val ceilingGlow: TextureAttribute
    private val extraModels = mutableListOf<Model>()
    private val tableParts = mutableListOf<ModelInstance>()
    private lateinit var holoSphere: ModelInstance
    private lateinit var holoRing: ModelInstance
    private var clock = 0f

    var powered = false
        private set

    init {
        val white = Color.WHITE
        val metal = Color(0.9f, 0.95f, 1f, 1f)
        builder.addBox(0f, -0.2f, 0f, 16f, 0.4f, 16f, white, false, skins.floor)
        val ceiling = builder.addBox(0f, 4.1f, 0f, 16f, 0.2f, 16f, white, false, skins.ceiling)
        ceilingMaterial = ceiling.materials.get(0)
        ceilingGlow = ceilingMaterial.get(TextureAttribute.Emissive) as TextureAttribute
        builder.addBox(0f, 2f, -8f, 16f, 4f, 0.4f, white, true, skins.wall)
        builder.addBox(0f, 2f, 8f, 16f, 4f, 0.4f, white, true, skins.wall)
        builder.addBox(-8f, 2f, 0f, 0.4f, 4f, 16f, white, true, skins.wall)
        airlock = Airlock(builder, skins)
        tank = TankRoom(builder, skins)
        nav = NavRoom(builder, skins)
        launch = LaunchRoom(builder, skins)
        console = builder.addObject(0f, 0.65f, -3f, 2.4f, 1.3f, 0.8f,
            Color(0.8f, 0.95f, 1f, 1f),
            "Console", "L'ecran est noir : la base n'a plus de courant.", true, skins.tech)
        builder.addObject(-4f, 0.65f, -1f, 1.4f, 1.3f, 1.2f, metal,
            "Casier", "Le casier est verrouille.", true, skins.tech)
        cabinet = builder.addObject(4f, 0.65f, -1f, 1.4f, 1.3f, 1.2f, metal,
            "Armoire technique", "Des cables arraches pendent a l'interieur.", true, skins.tech)
        builder.addObject(-3f, 0.5f, 3f, 1f, 1f, 1f, white,
            "Caisse", "Une caisse de materiel. Rien d'utile pour l'instant.", true, skins.crate)
        builder.addObject(3f, 0.5f, 3f, 1f, 1f, 1f, white,
            "Caisse", "Une caisse de materiel. Rien d'utile pour l'instant.", true, skins.crate)
        val screen = builder.addBox(0f, 0.95f, -2.57f, 1.6f, 0.5f, 0.04f, SCREEN_OFF, false)
        screenMaterial = screen.materials.get(0)
        clues = ClueWall(builder)
        addWindow(-5.2f, 7.74f, false)
        addWindow(5.2f, 7.74f, false)
        addWindow(-5f, 7.74f, true)
        addHologramTable()
        setCeilingLit(false)
    }

    /** Hublot sur l'espace. Sur le mur sud (z fixe) ou sur le mur est (x fixe, côté sas). */
    private fun addWindow(pos: Float, wallPos: Float, east: Boolean) {
        val frameTint = Color(0.65f, 0.72f, 0.85f, 1f)
        if (!east) {
            builder.addBox(pos, 2.3f, wallPos, 3.3f, 2.1f, 0.1f, frameTint, false, skins.tech)
            builder.addBox(pos, 2.3f, wallPos - 0.065f, 3f, 1.8f, 0.04f, Color.WHITE, false, skins.window.sized(3f, 1.8f))
        } else {
            builder.addBox(wallPos, 2.3f, pos, 0.1f, 2.1f, 3.3f, frameTint, false, skins.tech)
            builder.addBox(wallPos - 0.065f, 2.3f, pos, 0.04f, 1.8f, 3f, Color.WHITE, false, skins.window.sized(3f, 1.8f))
        }
    }

    /** Table holographique : socle sombre, plateau octogonal lumineux, globe translucide. */
    private fun addHologramTable() {
        val attrs = builder.attributes
        val mb = ModelBuilder()
        val dark = Material(ColorAttribute.createDiffuse(0.10f, 0.11f, 0.14f, 1f))
        val whiteMat = Material(ColorAttribute.createDiffuse(0.88f, 0.90f, 0.94f, 1f))
        val glow = Material(
            ColorAttribute.createDiffuse(0.4f, 0.9f, 1f, 1f),
            ColorAttribute.createEmissive(0.3f, 0.85f, 1f, 1f)
        )
        val globeMat = Material(
            ColorAttribute.createDiffuse(0.4f, 0.85f, 1f, 1f),
            ColorAttribute.createEmissive(0.2f, 0.6f, 0.8f, 1f),
            BlendingAttribute(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, 0.35f)
        )
        val ringMat = Material(
            ColorAttribute.createDiffuse(0.4f, 0.85f, 1f, 1f),
            ColorAttribute.createEmissive(0.2f, 0.6f, 0.8f, 1f),
            BlendingAttribute(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, 0.2f)
        )
        val base = mb.createCylinder(1.0f, 0.9f, 1.0f, 24, dark, attrs)
        val collar = mb.createCylinder(1.5f, 0.14f, 1.5f, 24, whiteMat, attrs)
        val top = mb.createCylinder(1.3f, 0.04f, 1.3f, 8, glow, attrs)
        val globe = mb.createSphere(0.7f, 0.7f, 0.7f, 20, 14, globeMat, attrs)
        val ring = mb.createCylinder(1.0f, 0.01f, 1.0f, 32, ringMat, attrs)
        extraModels.add(base)
        extraModels.add(collar)
        extraModels.add(top)
        extraModels.add(globe)
        extraModels.add(ring)
        tableParts.add(placed(base, 0.45f))
        tableParts.add(placed(collar, 0.97f))
        tableParts.add(placed(top, 1.02f))
        holoSphere = placed(globe, 1.6f)
        holoRing = placed(ring, 1.6f)
        builder.obstacles.add(RectObstacle(HOLO_X, HOLO_Z, 0.62f, 0.62f))
    }

    private fun placed(model: Model, y: Float): ModelInstance {
        val instance = ModelInstance(model)
        instance.transform.setToTranslation(HOLO_X, y, HOLO_Z)
        return instance
    }

    private fun setCeilingLit(on: Boolean) {
        if (on) ceilingMaterial.set(ceilingGlow) else ceilingMaterial.remove(TextureAttribute.Emissive)
    }

    /** Allume ou éteint l'écran de la console, les écrans à chiffres et les lumières du plafond. */
    fun setPower(on: Boolean) {
        powered = on
        setCeilingLit(on)
        screenMaterial.set(ColorAttribute.createDiffuse(if (on) SCREEN_ON else SCREEN_OFF))
        if (on) {
            screenMaterial.set(ColorAttribute.createEmissive(0.1f, 0.8f, 0.6f, 1f))
        } else {
            screenMaterial.remove(ColorAttribute.Emissive)
        }
    }

    fun update(delta: Float) {
        airlock.update(delta)
        clock += delta
        if (powered) {
            val y = 1.6f + 0.04f * sin(clock * 2f)
            holoSphere.transform.setToTranslation(HOLO_X, y, HOLO_Z).rotate(Vector3.Y, clock * 40f)
            holoRing.transform.setToTranslation(HOLO_X, y, HOLO_Z)
                .rotate(Vector3.Y, clock * 60f).rotate(Vector3.X, 70f)
        }
    }

    fun render(batch: ModelBatch, environment: Environment, camera: Camera) {
        batch.begin(camera)
        for (instance in builder.instances) batch.render(instance, environment)
        for (instance in tableParts) batch.render(instance, environment)
        for (instance in tank.digitInstances) batch.render(instance, environment)
        if (powered) {
            for (instance in clues.digitInstances) batch.render(instance, environment)
            batch.render(holoSphere, environment)
            batch.render(holoRing, environment)
        }
        batch.end()
    }

    fun dispose() {
        builder.dispose()
        clues.dispose()
        tank.dispose()
        for (model in extraModels) model.dispose()
        skins.dispose()
    }

    private companion object {
        val SCREEN_OFF = Color(0.02f, 0.03f, 0.05f, 1f)
        val SCREEN_ON = Color(0.10f, 0.85f, 0.65f, 1f)
        const val HOLO_X = -2f
        const val HOLO_Z = 1f
    }
}
