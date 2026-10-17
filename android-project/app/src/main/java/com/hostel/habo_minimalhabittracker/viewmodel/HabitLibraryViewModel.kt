package com.hostel.habo_minimalhabittracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hostel.habo_minimalhabittracker.data.model.Habit
import com.hostel.habo_minimalhabittracker.data.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HabitLibraryUiState(val habits: List<Habit> = emptyList(), val loading: Boolean = true, val error: String? = null)

@HiltViewModel
class HabitLibraryViewModel @Inject constructor(private val repository: HabitRepository) : ViewModel() {
    private val state = MutableStateFlow(HabitLibraryUiState())
    val uiState = state.asStateFlow()
    init { load() }
    fun load() { viewModelScope.launch {
        state.update { it.copy(loading = true, error = null) }
        try { repository.getAllActiveHabits().collect { rows -> state.update { it.copy(habits = rows, loading = false) } } }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { state.update { it.copy(loading = false, error = "Couldn't load your habits. Please try again.") } }
    } }
    fun delete(habit: Habit) = change { repository.deleteHabit(habit) }
    fun archive(habit: Habit) = change { repository.setArchived(habit.id, true) }
    fun clearError() { state.update { it.copy(error = null) } }
    private fun change(action: suspend () -> Unit) { viewModelScope.launch {
        try { action() }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { state.update { it.copy(error = "That change couldn't be saved. Please try again.") } }
    } }
}
