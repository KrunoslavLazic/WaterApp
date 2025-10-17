package com.klazic.waterapp.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.klazic.waterapp.data.userFactorsDataStore
import com.klazic.waterapp.model.ActivityLevel
import com.klazic.waterapp.model.Sex
import com.klazic.waterapp.model.UserFactors
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class EnterDataViewModel(private val appContext: Context) : ViewModel() {

    var ui = UserFactors()
        private set

    var isValid: Boolean = false
        private set

    init {
        viewModelScope.launch {
            appContext.userFactorsDataStore.data.firstOrNull()?.let {
                ui = it
                validate()
            }
        }
    }

    fun updateWeightKg(input: String) {
        ui = ui.copy(weightKg = input.toDoubleOrNull() ?: 0.0)
        validate()
    }

    fun updateSex(value: Sex) {
        ui = ui.copy(sex = value)
        validate()
    }

    fun updateActivity(value: ActivityLevel) {
        ui = ui.copy(activityLevel = value)
        validate()
    }

    fun updateWakeTime(value: String) {
        ui = ui.copy(wakeTime = value.trim())
        validate()
    }

    fun updateBedTime(value: String) {
        ui = ui.copy(bedTime = value.trim())
        validate()
    }

    fun updateCoffeeDrinker(value: Boolean) {
        ui = ui.copy(isCoffeeDrinker = value)
    }

    private fun validate() {
        val weightOk = ui.weightKg in 25.0..300.0
        val timeOk = ui.wakeTime.isTime() && ui.bedTime.isTime()
        isValid = weightOk && timeOk
    }

    fun save(onSaved: () -> Unit) {
        viewModelScope.launch {
            val normalized = ui.copy(
                wakeTime = ui.wakeTime.normalizeTime(),   // 8:30 -> 08:30
                bedTime = ui.bedTime.normalizeTime(),
                hasEnteredData = true
            )
            appContext.userFactorsDataStore.updateData { normalized }
            onSaved()
        }
    }
}

/** Simple time validation: accepts H:mm or HH:mm (00–23:00–59) */
private fun String.isTime(): Boolean =
    matches(Regex("^(?:[0-1]?\\d|2[0-3]):[0-5]\\d$"))

private fun String.normalizeTime(): String {
    val parts = split(":")
    if (parts.size != 2) return this
    val h = parts[0].toIntOrNull() ?: return this
    val m = parts[1].toIntOrNull() ?: return this
    return String.format("%02d:%02d", h, m)
}

class EnterDataVMFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EnterDataViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EnterDataViewModel(context.applicationContext) as T
        }
        throw IllegalArgumentException("Unknown ViewModel")
    }
}