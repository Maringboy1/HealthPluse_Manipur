package com.example.hackathon.ui.patient

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.firebase.FirebaseHealthRepository
import com.example.hackathon.data.health.BpTrendRange
import com.example.hackathon.data.health.BpTrendState
import com.example.hackathon.data.health.BloodPressureTrendCalculator
import com.example.hackathon.data.model.DailyHealthLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val Context.healthTrendsDataStore by preferencesDataStore(
  name = "health_trends_preferences"
)

private val RANGE_KEY = stringPreferencesKey("selected_bp_range")

/**
 * Supplies the Health Trends card with a StateFlow of chart data. The selected range is a UI
 * preference only, so it is the only value persisted in DataStore; blood pressure readings stay in
 * the private health store and are never copied into preferences.
 */
class HealthTrendsViewModel(application: Application) : AndroidViewModel(application) {

  private val selectedRange = MutableStateFlow(BpTrendRange.SEVEN_DAYS)
  private val savedLogs = MutableStateFlow<List<DailyHealthLog>>(emptyList())
  private val repository = FirebaseHealthRepository()

  val uiState: StateFlow<BpTrendState> = combine(
    HealthDataManager.dailyLogs,
    savedLogs,
    HealthDataManager.patientProfile,
    selectedRange
  ) { localLogs, saved, profile, range ->
    val remoteIds = saved.mapTo(mutableSetOf(), DailyHealthLog::id)
    val pendingLocal = localLogs.filter { log ->
      log.id !in remoteIds && log.timestamp > 0L &&
        (log.patientId.isBlank() || log.patientId == profile.uid)
    }
    val allLogs = (saved + pendingLocal).distinctBy(DailyHealthLog::id)
    BloodPressureTrendCalculator.calculate(
      logs = allLogs,
      range = range,
      nowMillis = System.currentTimeMillis()
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.Eagerly,
    initialValue = BloodPressureTrendCalculator.calculate(
      logs = HealthDataManager.dailyLogs.value,
      range = BpTrendRange.SEVEN_DAYS,
      nowMillis = System.currentTimeMillis()
    )
  )

  init {
    viewModelScope.launch {
      val saved = getApplication<Application>().healthTrendsDataStore.data
        .catch { emit(emptyPreferences()) }
        .first()[RANGE_KEY]
      BpTrendRange.entries.firstOrNull { it.name == saved }?.let { selectedRange.value = it }

      repository.fetchDailyCheckInHistory()
        .onSuccess { history -> savedLogs.value = history }
    }
  }

  fun selectRange(range: BpTrendRange) {
    if (selectedRange.value == range) return
    selectedRange.value = range
    viewModelScope.launch {
      getApplication<Application>().healthTrendsDataStore.edit { preferences ->
        preferences[RANGE_KEY] = range.name
      }
    }
  }
}
