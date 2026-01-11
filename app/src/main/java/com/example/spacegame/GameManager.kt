package com.example.spacegame

import com.example.spacegame.interfaces.GameListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch


class GameManager private constructor(
    private val listener: GameListener
) {

    companion object {
        @Volatile
        private var instance: GameManager? = null

        fun init(listener: GameListener) {
            if (instance == null) {
                synchronized(this) {
                    if (instance == null) {
                        instance = GameManager(listener)
                    }
                }
            }
        }

        fun getInstance(): GameManager {
            return instance ?: throw kotlin.IllegalStateException(
                "GameManager must be initialized before use."
            )
        }

        const val maxColumns = 5
        const val maxRows = 7
        var DELAY: Long = 1000
        val GAME_TYPE_KEY = "GAME_TYPE_KEY"
        val GAME_TYPE_SENSORS = 0
        val GAME_TYPE_BUTTONS = 1
        val GAME_SPEED_KEY = "GAME_SPEED_KEY"
        val GAME_SPEED_SLOW: Long = 1000
        val GAME_SPEED_FAST: Long = 500
    }

    private var spaceShipColumn = 2
    private var lives = 3
    private var distance = 0
    private var score = 0
    
    private val logicalMap = Array(maxRows) { IntArray(maxColumns) { 0 } }

    private val objList = listOf(R.drawable.ic_asteroid_obstacle, R.drawable.anim_alien, R.drawable.anim_star)
    private val obstacleSound = R.raw.sound_obstacle_hit
    private val starSound = R.raw.sound_star
    private val hero = R.drawable.anim_space_ship
    private val gameOverSound = R.raw.sound_game_over
    private var isGamePaused = false
    private val gameScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    fun startGame(gameSpeed: Long) {
        DELAY = gameSpeed
        lives = 3
        distance = 0
        score = 0
        isGamePaused = false
        
        for (r in 0 until maxRows) {
            for (c in 0 until maxColumns) {
                logicalMap[r][c] = 0
                listener.onCellUpdate(r, c, null, false, false)
            }
        }
        
        listener.onLivesUpdate(lives)
        placeShip(spaceShipColumn)
        spawnTimer()
        distanceUpdate()
    }

    fun pauseGame() { isGamePaused = true }
    fun resumeGame() { isGamePaused = false }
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
        
        logicalMap[shipRow][oldColumn] = 0
        listener.onCellUpdate(shipRow, oldColumn, null, false, false)

        val itemInNewCell = logicalMap[shipRow][spaceShipColumn]
        if (itemInNewCell != 0 && itemInNewCell != hero) {
            crush(itemInNewCell)
        }

        logicalMap[shipRow][spaceShipColumn] = hero
        listener.onCellUpdate(shipRow, spaceShipColumn, hero, true, true)
    }

    private fun spawnTimer() {
        gameScope.launch {
            while (isActive) {
                waitForGameResumed()
                spawnObj()
                pauseAwareDelay(DELAY * 2)
            }
        }
    }

    private fun spawnObj() {
        val spawnColumn = (0 until maxColumns).random()
        val objID = objList.random()
        
        logicalMap[0][spawnColumn] = objID
        listener.onCellUpdate(0, spawnColumn, objID, true, objID != objList[0])
        
        moveObj(spawnColumn, objID)
    }

    private fun distanceUpdate() {
        gameScope.launch {
            while (isActive) {
                waitForGameResumed()
                pauseAwareDelay(DELAY)
                score++
                distance++
                listener.onUpdateScore(score)
                listener.onUpdateDistance(distance)
            }
        }
    }

    private fun moveObj(spawnColumn: Int, objID: Int) {
        gameScope.launch {
            pauseAwareDelay(DELAY)

            for (row in 1 until maxRows) {
                waitForGameResumed()
                
                if (logicalMap[row - 1][spawnColumn] != hero) {
                    logicalMap[row - 1][spawnColumn] = 0
                    listener.onCellUpdate(row - 1, spawnColumn, null, false, false)
                }

                val isAtShipRow = (row == maxRows - 1 && spawnColumn == spaceShipColumn)
                if (isAtShipRow) {
                    crush(objID)
                    break 
                }

                if (logicalMap[row][spawnColumn] == 0) {
                    logicalMap[row][spawnColumn] = objID
                    listener.onCellUpdate(row, spawnColumn, objID, true, objID != objList[0])
                    
                    pauseAwareDelay(DELAY)
                    
                    if (row == maxRows - 1) {
                        if (logicalMap[row][spawnColumn] != hero) {
                            logicalMap[row][spawnColumn] = 0
                            listener.onCellUpdate(row, spawnColumn, null, false, false)
                        }
                    }
                } else {
                    crush(objID)
                    break
                }
            }
        }
    }

    private fun crush(objID: Int) {
        if (objID == objList[0] || objID == objList[1]) {
            listener.onPlaySound(obstacleSound)
            listener.onVibrate(500)
            lives--
            listener.onLivesUpdate(lives)
            listener.onShowToast("HIT")
            
            if (lives < 1) {
                listener.onShowToast("DEATH")
                gameScope.cancel()
                listener.onEndGame(distance.toString() + "m", score, gameOverSound)
            }
        } else if (objID == objList[2]) {
            score += 10
            listener.onPlaySound(starSound)
            listener.onVibrate(500)
            listener.onUpdateScore(score)
            listener.onShowToast("BONUS")
        }
        
        logicalMap[maxRows - 1][spaceShipColumn] = hero
        listener.onCellUpdate(maxRows - 1, spaceShipColumn, hero, true, true)
    }

    private suspend fun waitForGameResumed() {
        while (isGamePaused) { delay(100) }
    }

    private suspend fun pauseAwareDelay(time: Long) {
        var remaining = time
        val step = 100L
        while (remaining > 0 && currentCoroutineContext().isActive) {
            waitForGameResumed()
            val currentStep = if (remaining > step) step else remaining
            delay(currentStep)
            remaining -= currentStep
        }
    }
}
