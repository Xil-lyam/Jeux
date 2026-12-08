package com.lyam.jeux

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.InputMultiplexer
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g3d.Environment
import com.badlogic.gdx.graphics.g3d.ModelBatch
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight
import com.badlogic.gdx.math.Vector3
import com.lyam.jeux.audio.SoundBank
import com.lyam.jeux.player.AstronautHands
import com.lyam.jeux.player.FirstPersonPlayer
import com.lyam.jeux.player.InteractionSystem
import com.lyam.jeux.ui.EndScreen
import com.lyam.jeux.ui.GameHud
import com.lyam.jeux.ui.HintButton
import com.lyam.jeux.ui.PanelKit
import com.lyam.jeux.world.LaunchScene
import com.lyam.jeux.world.PlanetBase
import com.lyam.jeux.world.AstronautFigure

class SpaceGame : ApplicationAdapter() {
    private lateinit var batch: ModelBatch
    private lateinit var environment: Environment
    private lateinit var base: PlanetBase
    private lateinit var player: FirstPersonPlayer
    private lateinit var hands: AstronautHands
    private lateinit var hud: GameHud
    private lateinit var interaction: InteractionSystem
    private lateinit var kit: PanelKit
    private lateinit var flow: GameFlow
    private lateinit var ending: EndScreen
    private lateinit var sounds: SoundBank
    private lateinit var hintButton: HintButton
    private val astros = mutableListOf<AstronautFigure>()
    private var lastProgress = 0
    private var launch: LaunchScene? = null
    private var ended = false

    override fun create() {
        batch = ModelBatch()
        environment = Environment()
        setAmbient(0.34f)
        environment.set(ColorAttribute.createFog(0.02f, 0.04f, 0.07f, 1f))
        environment.add(DirectionalLight().set(
            Color(0.85f, 0.92f, 1f, 1f), Vector3(-1f, -0.8f, -0.5f)
        ))
        environment.add(DirectionalLight().set(
            Color(0.30f, 0.42f, 0.52f, 1f), Vector3(1f, -0.3f, 0.6f)
        ))
        base = PlanetBase()
        player = FirstPersonPlayer(base.obstacles)
        hands = AstronautHands()
        hud = GameHud()
        interaction = InteractionSystem(base.interactives)
        kit = PanelKit()
        ending = EndScreen(kit)
        sounds = SoundBank()
        flow = GameFlow(base, hud, kit, sounds, SaveGame(), { level -> setAmbient(level) }, { startLaunch() })
        flow.restore()
        lastProgress = flow.progress
        hintButton = HintButton(hud.stage, kit) { hud.showMessage(flow.hint) }
        Gdx.input.inputProcessor = InputMultiplexer(hud.stage, player.lookInput)
        Gdx.graphics.setForegroundFPS(60)
        astros.add(AstronautFigure(2f, 0f)); astros.add(AstronautFigure(10.2f, 3f)); astros.add(AstronautFigure(-4.5f, -5.5f))
    }

    private fun setAmbient(level: Float) {
        environment.set(ColorAttribute.createAmbientLight(level, level, level * 1.15f, 1f))
    }

    /** Le levier est tiré : on quitte la base et on passe à la scène du décollage. */
    private fun startLaunch() {
        launch = LaunchScene()
        sounds.play(SoundBank.Fx.LAUNCH, 0.8f)
        Gdx.input.inputProcessor = null
    }

    override fun render() {
        val delta = Gdx.graphics.deltaTime.coerceAtMost(0.05f)
        val scene = launch
        if (scene != null) {
            renderLaunch(scene, delta)
            return
        }
        val busy = flow.busy
        if (flow.progress != lastProgress) {
            lastProgress = flow.progress
            hintButton.reset()
        }
        hintButton.update(delta, busy)
        val moveX = if (busy) 0f else hud.moveX
        val moveY = if (busy) 0f else hud.moveY
        player.update(delta, moveX, moveY)
        base.update(delta)
        interaction.update(player.camera)

        val target = if (busy) null else interaction.target
        hud.setAiming(target != null)
        hud.setPrompt(if (target != null) "Agir : " + target.label else "")
        val act = hud.consumeAct()
        if (act && target != null) {
            sounds.play(SoundBank.Fx.CLICK, 0.4f)
            hands.reach(interaction.hitPoint)
            val use = target.onUse
            if (use != null) use() else hud.showMessage(target.message)
        } else if (act && !busy) {
            hands.reach(null)
        }

        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST)
        Gdx.gl.glClearColor(0.015f, 0.025f, 0.055f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)
        base.render(batch, environment, player.camera)
        for (a in astros) { a.faceCamera(player.camera); a.update(delta); a.render(batch, environment) }
        val moving = moveX * moveX + moveY * moveY > 0.01f
        hands.render(batch, player.camera, environment, player.walkPhase, moving, delta)
        hud.render(delta)
    }

    private fun renderLaunch(scene: LaunchScene, delta: Float) {
        if (ended) {
            ending.render(delta)
            return
        }
        scene.update(delta)
        scene.render(batch)
        if (scene.finished) {
            ended = true
            ending.show()
        }
    }

    override fun resize(width: Int, height: Int) {
        player.resize(width, height)
        hud.resize(width, height)
        hintButton.layout()
        ending.resize(width, height)
        launch?.resize(width, height)
    }

    override fun dispose() {
        batch.dispose()
        base.dispose()
        for (a in astros) a.dispose()
        hands.dispose()
        hud.dispose()
        launch?.dispose()
        ending.dispose()
        sounds.dispose()
        kit.dispose()
    }
}
