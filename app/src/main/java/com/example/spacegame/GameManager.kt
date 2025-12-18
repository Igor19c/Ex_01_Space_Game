package com.example.spacegame

import android.graphics.drawable.AnimationDrawable
import android.view.View
import android.widget.ImageView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch


class GameManager private constructor(
    private val gameMap: Array<Array<ImageView>>,
    private val hearts: List<ImageView>,
    private val effectManager: EffectManager
) {

    companion object {

        @Volatile
        private var instance: GameManager? = null

        fun init(
            gameMap: Array<Array<ImageView>>,
            hearts: List<ImageView>,
            effectManager: EffectManager
        ) {
            if (instance == null) {
                synchronized(this) {
                    if (instance == null) {
                        instance = GameManager(gameMap, hearts, effectManager)
                    }
                }
            }
        }

        fun getInstance(): GameManager {
            return instance ?: throw kotlin.IllegalStateException(
                "GameManager must be initialized by calling init(context) before use."
            )
        }

        const val maxLives = 3
        const val maxColumns = 3
        const val maxRows = 5
        const val DELAY: Long = 1000
    }

    private var spaceShipColumn = 1
    private var lives = 3
    private val redHeart = R.drawable.ic_heart_red
    private val whiteHeart = R.drawable.ic_heart_white
    private val objList = listOf(R.drawable.ic_asteroid_obstacle, R.drawable.anim_alien)
    private val obstacleSound = R.raw.sound_obstacle_hit
    private val hero = R.drawable.anim_space_ship
    private var isGamePaused = false
    private val gameScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    fun startGame() {
        lives = 3
        isGamePaused = false
        placeShip(spaceShipColumn)
        spawnTimer()
    }

    fun pauseGame() {
        isGamePaused = true
    }

    fun resumeGame() {
        isGamePaused = false
    }

    fun destroyGame() {
        gameScope.cancel()
        instance = null
    }

    fun moveShip(direction: Int) {
        val oldColumn = spaceShipColumn
        val newColumn = (spaceShipColumn + direction).coerceIn(0, maxColumns - 1)

        if (oldColumn != newColumn) {
            spaceShipColumn = newColumn
            placeShip(oldColumn)
        }
    }

    private fun placeShip(oldColumn: Int) {
        val shipRow = maxRows - 1
        val oldShipCell = gameMap[shipRow][oldColumn]
        (oldShipCell.drawable as? AnimationDrawable)?.stop()
        oldShipCell.visibility = View.INVISIBLE

        val currentShipCell = gameMap[shipRow][spaceShipColumn]
        if (currentShipCell.visibility == View.VISIBLE) {
            crush()
        }

        currentShipCell.setImageResource(hero)
        val animationDrawable = currentShipCell.drawable as AnimationDrawable
        animationDrawable.start()

        currentShipCell.visibility = View.VISIBLE
    }

    private fun spawnTimer() {
        gameScope.launch() {
            while (isActive) {
                waitForGameResumed()
                spawnObj()
                delay(DELAY * 2)

            }
        }
    }

    private fun spawnObj() {
        val spawnRow = 0
        val spawnColumn = (0 until maxColumns).random()
        val objID = objList.random()

        val cellToSpawnIn = gameMap[spawnRow][spawnColumn]

        cellToSpawnIn.setImageResource(objID)
        cellToSpawnIn.visibility = View.VISIBLE
        (cellToSpawnIn.drawable as? AnimationDrawable)?.start()

        moveObj(spawnColumn, objID)
    }


    private fun moveObj(spawnColumn: Int, objID: Int) {
        gameScope.launch() {
            waitForGameResumed()
            delay(DELAY)
            waitForGameResumed()

            for (row in 1 until maxRows) {
                waitForGameResumed()
                val previousCell = gameMap[row - 1][spawnColumn]
                (previousCell.drawable as? AnimationDrawable)?.stop()
                previousCell.visibility = View.INVISIBLE
                val currentCell = gameMap[row][spawnColumn]

                if (currentCell.visibility == View.INVISIBLE) {
                    setObject(currentCell, objID)
                    delay(DELAY)
                    waitForGameResumed()
                    handleEndOfTrack(currentCell, row, spawnColumn)

                } else {
                    crush()
                    break
                }
            }
        }
    }

    private fun handleEndOfTrack(cell: ImageView, row: Int, column: Int) {
        if (row == maxRows - 1 && column != spaceShipColumn) {
            (cell.drawable as? AnimationDrawable)?.stop()
            cell.visibility = View.INVISIBLE
        }
    }

    private fun setObject(cell: ImageView, objID: Int) {
        cell.setImageResource(objID)
        cell.visibility = View.VISIBLE
        (cell.drawable as? AnimationDrawable)?.start()
    }

    private fun crush() {
        effectManager.playSoundEffect(obstacleSound)
        effectManager.makeVibration(500)
        lives--
        updateHearts()
        effectManager.toast("HIT")

    }

    private fun updateHearts() {
        for (i in 0 until maxLives) {
            hearts[i].setImageResource(if (lives >= i + 1) redHeart else whiteHeart)
        }

        if (lives < 1) {
            EffectManager.getInstance().toast("DEATH")
            lives = maxLives
            updateHearts()
        }
    }

    private suspend fun waitForGameResumed() {
        while (isGamePaused) {
            delay(100)
        }
    }

}