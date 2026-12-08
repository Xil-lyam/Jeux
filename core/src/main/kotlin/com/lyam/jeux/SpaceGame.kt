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
import com.lyam.jeux.puzzles.AirlockCode
import com.lyam.jeux.puzzles.KeypadPuzzle
import com.lyam.jeux.puzzles.NavPuzzle
import com.lyam.jeux.puzzles.PowerPuzzle
import com.lyam.jeux.puzzles.TankPuzzle
import com.lyam.jeux.ui.GameHud
import com.lyam.jeux.ui.PanelKit
import com.lyam.jeux.world.PlanetBase

class SpaceGame : ApplicationAdapter() {
    private lateinit var batch: ModelBatch
    private lateinit var environment: Environment
    private lateinit var base: PlanetBase
    private lateinit var player: FirstPersonPlayer
    private lateinit var hands: AstronautHands
    private lateinit var hud: GameHud
    private lateinit var interaction: InteractionSystem
    private lateinit var kit: PanelKit
    private lateinit var power: PowerPuzzle
    private lateinit var keypad: KeypadPuzzle
    private lateinit var tankPuzzle: TankPuzzle
    private lateinit var navPuzzle: NavPuzzle

    override fun create() {
        batch = ModelBatch()
        environment = Environment()
        setAmbient(0.26f)
        environment.add(DirectionalLight().set(
            Color(0.75f, 0.85f, 1f, 1f), Vector3(-1f, -0.8f, -0.5f)
        ))
        base = PlanetBase()
        player = FirstPersonPlayer(base.obstacles)
        hands = AstronautHands()
        hud = GameHud()
        interaction = InteractionSystem(base.interactives)
        kit = PanelKit()
        power = PowerPuzzle(hud.stage, kit) { onPowerRestored() }
        keypad = KeypadPuzzle(hud.stage, kit, AirlockCode.digits) { onAirlockCodeOk() }
        tankPuzzle = TankPuzzle(hud.stage, kit) { onTankFilled() }
        base.cabinet.onUse = { power.open() }
        base.tank.panel.onUse = { tankPuzzle.open() }
        navPuzzle = NavPuzzle(hud.stage, kit) { onNavSolved() }
        base.nav.terminal.onUse = { onNavUsed() }
        base.airlock.door.onUse = { onDoorUsed() }
        Gdx.input.inputProcessor = InputMultiplexer(hud.stage, player.lookInput)
        Gdx.graphics.setForegroundFPS(60)
    }

    private fun setAmbient(level: Float) {
        environment.set(ColorAttribute.createAmbientLight(level, level, level * 1.15f, 1f))
    }

    private fun onPowerRestored() {
        base.setPower(true)
        base.console.message = "La console s'allume. Courant retabli ! Reste a ouvrir le sas."
        base.cabinet.onUse = null
        base.cabinet.message = "Les cables sont branches : le courant circule."
        setAmbient(0.48f)
        hud.showMessage("Courant retabli ! Des ecrans s'allument au fond.")
    }

    private fun onDoorUsed() {
        if (base.powered) keypad.open() else hud.showMessage("Le sas est hors tension.")
    }

    private fun onAirlockCodeOk() {
        base.airlock.open()
        base.tank.unlock()
        hud.showMessage("Code accepte. Le sas s'ouvre !")
    }

    private fun onTankFilled() {
        base.tank.setFilled()
        base.tank.panel.onUse = null
        base.tank.panel.message = "Le reservoir est plein. La jauge est verte."
        hud.showMessage("Reservoir plein ! Direction la constellation.")
    }

    private fun onNavUsed() {
        if (tankPuzzle.solved) navPuzzle.open()
        else hud.showMessage("La console n'a plus de pression : le reservoir est vide.")
    }

    private fun onNavSolved() {
        base.nav.setSolved()
        base.nav.terminal.onUse = null
        base.nav.terminal.message = "Trajectoire calculee. La fusee peut decoller."
        hud.showMessage("Trajectoire calculee ! Reste le decollage.")
    }

    override fun render() {
        val delta = Gdx.graphics.deltaTime.coerceAtMost(0.05f)
        val busy = power.isOpen || keypad.isOpen || tankPuzzle.isOpen || navPuzzle.isOpen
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
        val moving = moveX * moveX + moveY * moveY > 0.01f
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
        kit.dispose()
    }
}
