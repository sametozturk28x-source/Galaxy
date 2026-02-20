package com.global.prayer.qibla.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.global.prayer.qibla.domain.model.AsrMethod
import com.global.prayer.qibla.domain.model.CalculationMethod
import com.global.prayer.qibla.utils.PreferenceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _calculationMethod = MutableStateFlow(preferenceManager.calculationMethod)
    val calculationMethod: StateFlow<Int> = _calculationMethod.asStateFlow()

    private val _asrMethod = MutableStateFlow(preferenceManager.asrMethod)
    val asrMethod: StateFlow<Int> = _asrMethod.asStateFlow()

    private val _highLatitudeRule = MutableStateFlow(preferenceManager.highLatitudeRule)
    val highLatitudeRule: StateFlow<Int> = _highLatitudeRule.asStateFlow()

    fun updateCalculationMethod(methodId: Int) {
        preferenceManager.calculationMethod = methodId
        _calculationMethod.value = methodId
    }

    fun updateAsrMethod(methodId: Int) {
        preferenceManager.asrMethod = methodId
        _asrMethod.value = methodId
    }

    fun updateHighLatitudeRule(ruleId: Int) {
        preferenceManager.highLatitudeRule = ruleId
        _highLatitudeRule.value = ruleId
    }
}
