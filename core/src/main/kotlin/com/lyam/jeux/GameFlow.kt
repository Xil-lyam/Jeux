package com.lyam.jeux

import com.lyam.jeux.audio.SoundBank
import com.lyam.jeux.puzzles.AirlockCode
import com.lyam.jeux.puzzles.Hints
import com.lyam.jeux.puzzles.KeypadPuzzle
import com.lyam.jeux.puzzles.NavPuzzle
import com.lyam.jeux.puzzles.PowerPuzzle
import com.lyam.jeux.puzzles.Puzzle
import com.lyam.jeux.puzzles.SwitchPuzzle
import com.lyam.jeux.puzzles.TankPuzzle
import com.lyam.jeux.ui.GameHud
import com.lyam.jeux.ui.PanelKit
import com.lyam.jeux.world.PlanetBase

/** Enchaîne les cinq énigmes : branche les objets du décor aux panneaux et aux messages. */
class GameFlow(
    private val base: PlanetBase,
    private val hud: GameHud,
    kit: PanelKit,
    private val sounds: SoundBank,
    private val save: SaveGame,
    private val setAmbient: (Float) -> Unit,
    private val onLaunch: () -> Unit
) {
    private val power = PowerPuzzle(hud.stage, kit) { onPowerRestored() }
    private val keypad = KeypadPuzzle(hud.stage, kit, AirlockCode.digits) { onAirlockCodeOk() }
    private val tank = TankPuzzle(hud.stage, kit) { onTankFilled() }
    private val nav = NavPuzzle(hud.stage, kit) { onNavSolved() }
    private val switches = SwitchPuzzle(hud.stage, kit) { onSwitchesDone() }
    private val puzzles: List<Puzzle> = listOf(power, keypad, tank, nav, switches)

    /** Nombre d'énigmes résolues (0 à 5) : sert aux indices et à la sauvegarde. */
    var progress = 0
        private set
    private var restoring = false

    val hint: String get() = Hints.forStage(progress)

    /** Vrai quand un panneau d'énigme est ouvert (le joueur ne doit pas bouger). */
    val busy: Boolean get() = puzzles.any { it.isOpen }

    init {
        base.cabinet.onUse = { power.open() }
        base.airlock.door.onUse = { onDoorUsed() }
        base.tank.panel.onUse = { tank.open() }
        base.nav.terminal.onUse = { onNavUsed() }
        base.launch.panel.onUse = { onPanelUsed() }
        base.launch.lever.onUse = { onLeverUsed() }
    }

    private fun advance(step: Int) {
        progress = step
        if (restoring) return
        save.store(step)
        sounds.play(SoundBank.Fx.OK)
    }

    /** Rejoue en silence les énigmes déjà résolues d'après la sauvegarde. */
    fun restore() {
        val saved = save.load()
        if (saved <= 0) return
        restoring = true
        val steps: List<() -> Unit> = listOf(
            { onPowerRestored() }, { onAirlockCodeOk() }, { onTankFilled() },
            { onNavSolved() }, { onSwitchesDone() }
        )
        for (i in 0 until minOf(saved, steps.size)) steps[i]()
        restoring = false
        hud.showMessage("Partie reprise.")
    }

    private fun onPowerRestored() {
        advance(1)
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
        advance(2)
        if (!restoring) sounds.play(SoundBank.Fx.DOOR)
        base.airlock.open()
        base.tank.unlock()
        hud.showMessage("Code accepte. Le sas s'ouvre !")
    }

    private fun onTankFilled() {
        advance(3)
        base.tank.setFilled()
        base.tank.panel.onUse = null
        base.tank.panel.message = "Le reservoir est plein. La jauge est verte."
        hud.showMessage("Reservoir plein ! Direction la constellation.")
    }

    private fun onNavUsed() {
        if (progress >= 3) nav.open()
        else hud.showMessage("La console n'a plus de pression : le reservoir est vide.")
    }

    private fun onNavSolved() {
        advance(4)
        base.nav.setSolved()
        base.nav.terminal.onUse = null
        base.nav.terminal.message = "Trajectoire calculee. La fusee peut decoller."
        hud.showMessage("Trajectoire calculee ! Reste le decollage.")
    }

    private fun onPanelUsed() {
        if (progress >= 4) switches.open()
        else hud.showMessage("Le pupitre est eteint : il manque la trajectoire.")
    }

    private fun onSwitchesDone() {
        advance(5)
        base.launch.setLeverReady()
        base.launch.panel.onUse = null
        base.launch.panel.message = "Sequence validee. Le levier est libere."
        hud.showMessage("Sequence validee ! Le levier est debloque.")
    }

    private fun onLeverUsed() {
        if (progress < 5) {
            hud.showMessage("Le levier est bloque : la sequence n'est pas validee.")
            return
        }
        base.launch.lever.onUse = null
        onLaunch()
    }
}
