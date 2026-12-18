/*
 * Copyright © 2014-2024, TWINT AG.
 * All rights reserved.
*/
package ch.zu.chrimametro.ui.expense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ch.zu.chrimametro.SharedPreferenceManager
import ch.zu.chrimametro.Utils
import ch.zu.chrimametro.Utils.getCurrentMonth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

enum class DataLoadState { Loading, Ready, Error }

@HiltViewModel
class MainViewmodel @Inject constructor(
    private val sharedPreferenceManager: SharedPreferenceManager
) : ViewModel() {

    private val _loadState = MutableStateFlow(DataLoadState.Loading)
    val loadState: StateFlow<DataLoadState> = _loadState.asStateFlow()
    private val _myStateFlow = MutableStateFlow(emptyList<MonthWithdrawModel>())
    val myStateFlow: StateFlow<List<MonthWithdrawModel>> = _myStateFlow.asStateFlow()
    private val _scrollToMonth = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val scrollToMonth = _scrollToMonth.asSharedFlow()
    private val monthDateFormat = SimpleDateFormat("MMM yyyy", Locale.ENGLISH).apply {
        isLenient = false
    }

    init {
        initialize()
    }

    fun retry() {
        if (_loadState.value == DataLoadState.Error) initialize()
    }

    private fun initialize() {
        _loadState.value = DataLoadState.Loading
        viewModelScope.launch {
            if (sharedPreferenceManager.ensureRemoteLoaded()) {
                addNewMonthIfPossible()
                _loadState.value = DataLoadState.Ready
            } else {
                _loadState.value = DataLoadState.Error
            }
        }
    }

    fun load() {
        when (_loadState.value) {
            DataLoadState.Ready -> viewModelScope.launch {
                _myStateFlow.value = sharedPreferenceManager.loadMonthWithdrawList()
            }
            DataLoadState.Error -> initialize()
            DataLoadState.Loading -> Unit
        }
    }

    fun storeInput(nameMonth: String, inputVal: Float) {
        viewModelScope.launch {
            sharedPreferenceManager.saveMonthWithdrawList(nameMonth, valueToAdd = inputVal)
            load()
        }
    }

    fun deleteEntry(nameMonth: String, inputVal: Float) {
        viewModelScope.launch {
            sharedPreferenceManager.removeMonthWithdrawList(nameMonth, amountToRemove = inputVal)
            load()
        }
    }

    fun deleteNote(nameMonth: String, inputVal: String) {
        viewModelScope.launch {
            sharedPreferenceManager.removeMonthWithdrawList(nameMonth, noteToRemove = inputVal)
            load()
        }
    }

    private suspend fun addNewMonthIfPossible() {
        val listMonths = sharedPreferenceManager.loadMonthWithdrawList()
        val currentMonthName = getCurrentMonth()
        val currentDate = parseMonth(currentMonthName)

        // Remove future empty months (cleanup from previous bug)
        if (currentDate != null) {
            val futureJunk = listMonths.filter { month ->
                val d = parseMonth(month.name)
                d != null && d.after(currentDate) && month.expenses.isEmpty() && month.listNote.isEmpty()
            }
            futureJunk.forEach { sharedPreferenceManager.removeMonth(it) }
        }

        // Simply add current month if missing
        val refreshed = sharedPreferenceManager.loadMonthWithdrawList()
        if (refreshed.none { it.name == currentMonthName }) {
            sharedPreferenceManager.saveMonthWithdrawList(currentMonthName)
        }

        _myStateFlow.value = sharedPreferenceManager.loadMonthWithdrawList()
    }

    private fun parseMonth(value: String): Date? {
        return runCatching { monthDateFormat.parse(value) }.getOrNull()
    }

    fun addNextMonth() {
        viewModelScope.launch {
            val listMonths = sharedPreferenceManager.loadMonthWithdrawList().first()
            val nextMonth = Utils.addMonth(listMonths.name)
            sharedPreferenceManager.saveMonthWithdrawList(nextMonth)
            load()
            _scrollToMonth.tryEmit(nextMonth)
        }
    }

    private fun removeUpTo() {
        viewModelScope.launch {
            val listMonths = sharedPreferenceManager.loadMonthWithdrawList()
            val filteredList = listMonths.filterNot {
                it.name.contains("" + 2024)
                    || it.name.contains("" + 2023)
            }
            filteredList.forEach {
                sharedPreferenceManager.removeMonth(it)
            }
        }
        load()
    }

    fun deleteMonth(month: MonthWithdrawModel) {
        viewModelScope.launch {
            sharedPreferenceManager.removeMonth(month)
            load()
        }
    }

    fun addOrUpdateNoteForMonth(name: String, value: String) {
        viewModelScope.launch {
            sharedPreferenceManager.saveMonthWithdrawList(name, noteToAdd = value)
            load()
        }
    }

    fun updateMonthFinances(monthName: String, salary: Float, fixedCosts: Float) {
        viewModelScope.launch {
            sharedPreferenceManager.updateMonthFinances(monthName, salary, fixedCosts)
            load()
        }
    }

    suspend fun expenseAverage(): Double {
        val listMonth = sharedPreferenceManager.loadMonthWithdrawList().toMutableList()
        if (listMonth.isEmpty()) return 0.0

        val totalSpense = listMonth.sumOf {
            it.getTotal()
        }

        return (totalSpense).div(listMonth.size)
    }
}
