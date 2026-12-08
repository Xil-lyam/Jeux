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
import com.lyam.jeux.player.AstronautHands
import com.lyam.jeux.player.FirstPersonPlayer
import com.lyam.jeux.player.InteractionSystem
import com.lyam.jeux.ui.GameHud
import com.lyam.jeux.world.PlanetBase

class SpaceGame : ApplicationAdapter() {
    private lateinit var batch: ModelBatch
    private lateinit var environment: Environment
    private lateinit var base: PlanetBase
    private lateinit var player: FirstPersonPlayer
    private lateinit var hands: AstronautHands
    private lateinit var hud: GameHud
    private lateinit var interaction: InteractionSystem

    override fun create() {
        batch = ModelBatch()
        environment = Environment()
        environment.set(ColorAttribute.createAmbientLight(0.48f, 0.48f, 0.55f, 1f))
        environment.add(DirectionalLight().set(
            Color(0.75f, 0.85f, 1f, 1f), Vector3(-1f, -0.8f, -0.5f)
        ))
        base = PlanetBase()
        player = FirstPersonPlayer(base.obstacles)
        hands = AstronautHands()
        hud = GameHud()
        interaction = InteractionSystem(base.interactives)
        Gdx.input.inputProcessor = InputMultiplexer(hud.stage, player.lookInput)
        Gdx.graphics.setForegroundFPS(60)
    }

    override fun render() {
        val delta = Gdx.graphics.deltaTime.coerceAtMost(0.05f)
        player.update(delta, hud.moveX, hud.moveY)
        interaction.update(player.camera)

        val target = interaction.target
        hud.setAiming(target != null)
        hud.setPrompt(if (target != null) "Agir : " + target.label else "")
        if (hud.consumeAct()) {
            hands.reach(if (target != null) interaction.hitPoint else null)
            if (target != null) hud.showMessage(target.message)
        }

        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST)
        Gdx.gl.glClearColor(0.015f, 0.025f, 0.055f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)
        base.render(batch, environment, player.camera)
        val moving = hud.moveX * hud.moveX + hud.moveY * hud.moveY > 0.01f
        hands.render(batch, player.camera, environment, player.walkPhase, moving, delta)
        hud.render(delta)
    }

    override fun resize(width: Int, height: Int) {
        player.resize(width, height)
        hud.resize(width, height)
    }

    override fun dispose() {
        batch.dispose()
        base.dispose()
        hands.dispose()
        hud.dispose()
    }
}
