package com.example.bloatlesspoints

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class LifeCounterViewModel : ViewModel() {

    companion object {
        const val DEFAULT_LIFE = 20
    }

    var baseLife by mutableIntStateOf(DEFAULT_LIFE)
        private set

    var lifePlayer1 by mutableIntStateOf(20)
        private set

    var lifePlayer2 by mutableIntStateOf(20)
        private set

    var isAmoledMode by mutableStateOf(false)
        private set

    var showDialog by mutableStateOf(false)
        private set

    fun updateLifePlayer1(value: Int) {
        lifePlayer1 = value
    }

    fun updateLifePlayer2(value: Int) {
        lifePlayer2 = value
    }

    fun toggleAmoledMode() {
        isAmoledMode = !isAmoledMode
    }

    fun updateAmoledMode(enabled: Boolean) {
        isAmoledMode = enabled
    }

    fun openDialog() {
        showDialog = true
    }

    fun dismissDialog() {
        showDialog = false
    }

    fun updateBaseLife(newBaseLife: Int) {
        baseLife = newBaseLife
        lifePlayer1 = newBaseLife
        lifePlayer2 = newBaseLife
        showDialog = false
    }

    fun resetToDefault() {
        baseLife = DEFAULT_LIFE
        lifePlayer1 = DEFAULT_LIFE
        lifePlayer2 = DEFAULT_LIFE
    }

    fun resetLifeCounters() {
        lifePlayer1 = baseLife
        lifePlayer2 = baseLife
    }
}
