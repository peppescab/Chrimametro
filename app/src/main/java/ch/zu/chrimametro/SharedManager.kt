/*
 * Copyright © 2014-2024, TWINT AG.
 * All rights reserved.
*/
package ch.zu.chrimametro

import android.content.Context
import android.util.Log
import androidx.core.content.edit
import ch.zu.chrimametro.ui.budget.BudgetModel
import ch.zu.chrimametro.ui.budget.BudgetSpecificItem
import ch.zu.chrimametro.ui.earning.EarningModelUiState
import ch.zu.chrimametro.ui.expense.MonthWithdrawModel
import ch.zu.chrimametro.ui.monthbudget.MonthBudget
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SharedPreferenceManager @Inject constructor(
    private val firestore: FirebaseFirestore,
    @ApplicationContext context: Context
) {
    private val gson = Gson()
    private val appStateDoc = firestore.collection("chrimametro").document("app_state")
    private val legacyPreferences = context.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)

    private val MONTH_LIST = "monthWithdrawList"
    private val MONTH_BUDGET_LIST = "monthBudgetItemL"
    private val UISTATE = "uiEarningState"

    // In-memory cache to avoid repeated Firestore reads
    private val cache = mutableMapOf<String, String>()
    private var cacheLoaded = false

    // Debounce writes: collect changes and flush after a delay
    private val scope = CoroutineScope(Dispatchers.IO)
    private val pendingWrites = mutableMapOf<String, String>()
    private var writeJob: Job? = null
    private val writeDelayMs = 2000L

    private val loadMutex = Mutex()

    /**
     * Loads the app state from Firestore (server, or Firestore's offline cache).
     * Returns false when no data is available: in that case nothing must be written,
     * otherwise defaults or stale local data would overwrite the real remote data.
     */
    suspend fun ensureRemoteLoaded(): Boolean = loadMutex.withLock {
        if (cacheLoaded) return@withLock true
        val remoteState = fetchRemoteState() ?: return@withLock false
        cache.putAll(remoteState)
        cacheLoaded = true
        migrateLegacyPreferences()
        true
    }

    /** Force refresh from Firestore (e.g. on app resume). Keeps the current data if the fetch fails. */
    suspend fun refreshCache(): Boolean = loadMutex.withLock {
        val remoteState = fetchRemoteState() ?: return@withLock false
        cache.clear()
        cache.putAll(remoteState)
        synchronized(pendingWrites) { cache.putAll(pendingWrites) }
        cacheLoaded = true
        true
    }

    private suspend fun fetchRemoteState(): Map<String, String>? = try {
        val snapshot = appStateDoc.get().await()
        snapshot.data.orEmpty().mapNotNull { (key, value) -> (value as? String)?.let { key to it } }.toMap()
    } catch (e: Exception) {
        Log.w(TAG, "Unable to load app state from Firestore", e)
        null
    }

    /**
     * MyPrefs is the pre-Firestore storage. It is only used to seed a Firestore document that has
     * never stored months; once Firestore has the data the stale local copy is deleted.
     */
    private fun migrateLegacyPreferences() {
        val legacyMonths = legacyPreferences.getString(MONTH_LIST, null) ?: return
        if (cache[MONTH_LIST] == null) {
            storeStateJson(MONTH_LIST, legacyMonths)
        } else {
            legacyPreferences.edit { clear() }
        }
    }

    suspend fun removeMonthWithdrawList(monthName: String, amountToRemove: Float? = null, noteToRemove: String? = null) {
        val loadedList = loadMonthWithdrawList()
        val monthWithdrawModel = loadedList.find { it.name == monthName }
        if (amountToRemove == null) {
            monthWithdrawModel?.listNote?.remove(noteToRemove)
        } else {
            monthWithdrawModel?.expenses?.remove(amountToRemove)
        }
        storeToMonthList(loadedList)
    }

    suspend fun removeMonth(month: MonthWithdrawModel) {
        storeToMonthList(loadMonthWithdrawList().also {
            it.remove(month)
        })
    }

    suspend fun updateMonthFinances(monthName: String, salary: Float, fixedCosts: Float) {
        val loadedList = loadMonthWithdrawList()
        val index = loadedList.indexOfFirst { it.name == monthName }
        if (index >= 0) {
            val old = loadedList[index]
            loadedList[index] = old.copy(
                salary = salary,
                fixedCosts = fixedCosts,
                houseCost = fixedCosts,
                insuranceCost = 0f
            )
            storeToMonthList(loadedList)
        }
    }

    suspend fun updateMonthFinancialDetails(
        monthName: String,
        salary: Float,
        houseCost: Float,
        insuranceCost: Float,
        extraIncome: Float
    ) {
        val loadedList = loadMonthWithdrawList()
        val index = loadedList.indexOfFirst { it.name == monthName }
        if (index >= 0) {
            val old = loadedList[index]
            loadedList[index] = old.copy(
                salary = salary,
                fixedCosts = houseCost + insuranceCost,
                houseCost = houseCost,
                insuranceCost = insuranceCost,
                extraIncome = extraIncome
            )
            storeToMonthList(loadedList)
        }
    }

    suspend fun removeMonthBudget(month: MonthBudget) {
        storeToMonthBudgetList(loadMonthBudgetList().toMutableList().also {
            it.remove(month)
        })
    }

    suspend fun removeBudgetItemList(item: BudgetModel, currentMonth: String) {
        storeToMonthBudgetList(
            loadMonthBudgetList().toMutableList().also { monthBudgets ->
                monthBudgets.find { it.nameMonth == currentMonth }?.apply {
                    val updatedList = budgteItemList.toMutableList().apply {
                        remove(item)
                    }
                    budgteItemList = updatedList
                    calculateSum()
                }
            }
        )
    }

    suspend fun saveMonthWithdrawList(
        monthName: String, valueToAdd: Float? = null, noteToAdd: String? = null
    ) {
        val loadedList = loadMonthWithdrawList().toMutableList()
        val monthWithdrawModel = loadedList.find { it.name == monthName }
        valueToAdd?.let {
            monthWithdrawModel?.expenses?.add(it)
        } ?: run {
            if (noteToAdd == null) {
                val earningState = loadUiEarningState()
                val houseCost = earningState.houseCost.toFloatOrNull() ?: 0f
                val insuranceCost = earningState.insuranceCost.toFloatOrNull() ?: 0f
                val totalExpenses = insuranceCost + houseCost

                loadedList.add(
                    0, MonthWithdrawModel(
                        monthName,
                        mutableListOf(),
                        salary = earningState.netMonthlySalary.toFloat(),
                        fixedCosts = totalExpenses,
                        houseCost = houseCost,
                        insuranceCost = insuranceCost
                    )
                )
            } else {
                monthWithdrawModel?.listNote?.add(noteToAdd)
            }
        }
        storeToMonthList(loadedList)
    }

    suspend fun saveBudgetItemList(item: BudgetModel, currentMonth: String): Boolean {
        val listLoaded = loadBudgetItemList(currentMonth).toMutableList()
        if (listLoaded.find { it.nameBudget == item.nameBudget } != null) {
            return false
        }
        storeToMonthBudgetList(
            loadMonthBudgetList().toMutableList().also { monthBudgets ->
                monthBudgets.find { it.nameMonth == currentMonth }?.apply {
                    val updatedList = budgteItemList.toMutableList().apply {
                        add(item)
                    }
                    budgteItemList = updatedList
                    calculateSum()
                }
            }
        )
        return true
    }

    suspend fun saveSpecificItem(item: BudgetModel, newItem: BudgetSpecificItem, currentMonth: String) {
        storeToMonthBudgetList(
            loadMonthBudgetList().toMutableList().also { monthBudgets ->
                monthBudgets.find { it.nameMonth == currentMonth }?.apply {
                    this.budgteItemList.find { it.nameBudget == item.nameBudget }?.apply {
                        specificItemList.add(newItem)
                        calculateSum()
                    }?.let {
                        budgteItemList.toMutableList().add(it)
                    }
                    calculateSum()
                }
            }
        )
    }

    suspend fun removeSpecificItem(item: BudgetModel, oldItemToRemove: BudgetSpecificItem, currentMonth: String) {
        storeToMonthBudgetList(
            loadMonthBudgetList().toMutableList().also { monthBudgets ->
                monthBudgets.find { it.nameMonth == currentMonth }?.apply {
                    this.budgteItemList.find { it.nameBudget == item.nameBudget }?.apply {
                        specificItemList.remove(oldItemToRemove)
                        calculateSum()
                    }?.let {
                        budgteItemList.toMutableList().add(it)
                    }
                    calculateSum()
                }
            }
        )
    }

    suspend fun saveMonthBudget(item: MonthBudget) {
        storeToMonthBudgetList(loadedList = loadMonthBudgetList().toMutableList().also {
            it.add(item)
        })
    }

    suspend fun saveEarningState(state: EarningModelUiState) {
        storeUiEarning(state)
    }

    suspend fun loadMonthWithdrawList(): MutableList<MonthWithdrawModel> {
        val resolvedList = getStateJson(MONTH_LIST)?.let { parseMonthWithdrawList(it) }
            ?: stubList.toMutableList()

        return resolvedList.map { month ->
            val normalizedHouse = if (month.houseCost == 0f && month.insuranceCost == 0f && month.fixedCosts > 0f) {
                month.fixedCosts
            } else {
                month.houseCost
            }
            val normalizedInsurance = if (month.houseCost == 0f && month.insuranceCost == 0f && month.fixedCosts > 0f) {
                0f
            } else {
                month.insuranceCost
            }
            month.copy(
                houseCost = normalizedHouse,
                insuranceCost = normalizedInsurance,
                fixedCosts = normalizedHouse + normalizedInsurance
            )
        }.toMutableList()
    }

    suspend fun loadBudgetItemList(monthName: String): List<BudgetModel> {
        return loadMonthBudgetList().firstOrNull {
            it.nameMonth == monthName
        }?.budgteItemList ?: stubBudgetModelLists
    }

    suspend fun loadMonthBudgetList(): List<MonthBudget> {
        return getStateJson(MONTH_BUDGET_LIST)?.let { json ->
            val type = object : TypeToken<List<MonthBudget>>() {}.type
            gson.fromJson<List<MonthBudget>>(json, type)
        } ?: run {
            storeToMonthBudgetList(stubMonthBudgetList)
            stubMonthBudgetList
        }
    }

    suspend fun sortBudgetItemList(currentMonth: String) {
        storeToMonthBudgetList(
            loadMonthBudgetList().toMutableList().also { monthBudgets ->
                monthBudgets.find { it.nameMonth == currentMonth }?.apply {
                    val updatedList = budgteItemList.toMutableList().apply {
                        sortBy { it.levelOfRisk }
                    }
                    budgteItemList = updatedList
                }
            }
        )
    }

    suspend fun loadUiEarningState(): EarningModelUiState {
        return getStateJson(UISTATE)?.let { json ->
            val type = object : TypeToken<EarningModelUiState>() {}.type
            gson.fromJson<EarningModelUiState>(json, type)
        } ?: run {
            storeUiEarning(stubUiEarningState)
            stubUiEarningState
        }
    }

    private suspend fun storeToMonthList(loadedList: List<MonthWithdrawModel>) {
        val json = gson.toJson(loadedList)
        storeStateJson(MONTH_LIST, json)
    }

    suspend fun storeUiEarning(uiState: EarningModelUiState) {
        val json = gson.toJson(uiState)
        storeStateJson(UISTATE, json)
    }

    private suspend fun storeToMonthBudgetList(loadedList: List<MonthBudget>) {
        val json = gson.toJson(loadedList)
        storeStateJson(MONTH_BUDGET_LIST, json)
    }

    private suspend fun getStateJson(key: String): String? {
        if (!ensureRemoteLoaded()) throw RemoteStateUnavailableException()
        return cache[key]
    }

    private fun storeStateJson(key: String, json: String) {
        check(cacheLoaded) { "Refusing to write '$key' before the Firestore state is loaded" }
        cache[key] = json
        synchronized(pendingWrites) {
            pendingWrites[key] = json
        }
        scheduleFlush()
    }

    private fun scheduleFlush() {
        writeJob?.cancel()
        writeJob = scope.launch {
            delay(writeDelayMs)
            flushWrites()
        }
    }

    private suspend fun flushWrites() {
        val toWrite: Map<String, String>
        synchronized(pendingWrites) {
            if (pendingWrites.isEmpty()) return
            toWrite = pendingWrites.toMap()
            pendingWrites.clear()
        }
        try {
            appStateDoc.set(toWrite, SetOptions.merge()).await()
        } catch (e: Exception) {
            Log.e(TAG, "Unable to save app state to Firestore", e)
        }
    }

    /** Call on app pause/destroy to ensure pending data is saved */
    fun flushNow() {
        scope.launch { flushWrites() }
    }

    private fun parseMonthWithdrawList(json: String): MutableList<MonthWithdrawModel> {
        val type = object : TypeToken<MutableList<MonthWithdrawModel>>() {}.type
        return gson.fromJson<MutableList<MonthWithdrawModel>>(json, type)
    }

    private val stubMonthBudgetList = mutableListOf(
        MonthBudget(stubBudgetModelLists, "Jul 2024", 0, 0)
    )

    private val stubUiEarningState = EarningModelUiState()

    private companion object {
        const val TAG = "SharedPreferenceManager"
    }
}

class RemoteStateUnavailableException : IllegalStateException("App state could not be loaded from Firestore")

val stubList = mutableListOf(
    MonthWithdrawModel("Nov 2025", mutableListOf(999f, 847f, 999f), mutableListOf("400 marocco"), 7408f, 2650f),
    MonthWithdrawModel("Oct 2025", mutableListOf(300f, 999f, 463f), mutableListOf("tromso 200"), 7408f, 2650f),
    MonthWithdrawModel(
        "Sep 2025",
        mutableListOf(999f, 999f, 130f, 500f, 400f, 500f, 500f),
        mutableListOf("anelli 1000", "cardiologo 132", "dentista 112", "passaporto 115"),
        7408f,
        2650f
    ),
    MonthWithdrawModel(
        "Aug 2025",
        mutableListOf(999f, 150f, 463f, 400f, 300f),
        mutableListOf("ombrellone 400"),
        7408f,
        2650f
    ),
    MonthWithdrawModel("Jul 2025", mutableListOf(999f, 999f, 460f), mutableListOf(), 7408f, 2650f),
    MonthWithdrawModel(
        "Jun 2025",
        mutableListOf(999f, 999f, 999f, 999f, 663f, 485f),
        mutableListOf("televisione 605", "trasloco 600", "Ikea 240", "viaggio a bari 800", "Amazon 200"),
        7408f,
        2650f
    ),
    MonthWithdrawModel(
        "May 2025",
        mutableListOf(500f, 800f, 1000f, 534f, 333f),
        mutableListOf("stellato 175", "Ikea 2300"),
        7398f,
        2269f
    ),
    MonthWithdrawModel("Apr 2025", mutableListOf(666f, 999f, 300f), mutableListOf(), 7398f, 2269f),
    MonthWithdrawModel("Mar 2025", mutableListOf(999f, 333f, 333f, 333f), mutableListOf(), 7369f, 2269f),
    MonthWithdrawModel("Feb 2025", mutableListOf(999f, 999f, 999f, 999f), mutableListOf(), 7142f, 2269f),
    MonthWithdrawModel("Jan 2025", mutableListOf(999f, 999f), mutableListOf(), 7142f, 2269f),
    MonthWithdrawModel("Dec 2024", mutableListOf(999f, 999f, 999f), mutableListOf(), 7142f, 2269f),
    MonthWithdrawModel("Nov 2024", mutableListOf(999f, 665f), mutableListOf(), 7142f, 2269f),
    MonthWithdrawModel("Oct 2024", mutableListOf(999f, 999f), mutableListOf(), 7142f, 2269f),
    MonthWithdrawModel("Sep 2024", mutableListOf(999f, 333f, 200f), mutableListOf(), 7142f, 2269f),
    MonthWithdrawModel("Aug 2024", mutableListOf(999f, 999f, 999f, 999f), mutableListOf(), 7142f, 2269f),
    MonthWithdrawModel("Jul 2024", mutableListOf(999f, 999f), mutableListOf(), 7142f, 2269f),
    MonthWithdrawModel("Jun 2024", mutableListOf(999f, 999f, 999f), mutableListOf(), 7142f, 2269f),
    MonthWithdrawModel("May 2024", mutableListOf(999f, 999f, 999f), mutableListOf(), 7142f, 2269f),
    MonthWithdrawModel("Apr 2024", mutableListOf(999f, 999f, 500f, 333f), mutableListOf(), 7142f, 2269f),
    MonthWithdrawModel("Mar 2024", mutableListOf(1000f, 400f), mutableListOf(), 7142f, 2269f),
    MonthWithdrawModel(
        "Feb 2024",
        mutableListOf(999f, 340f, 999f, 903f),
        mutableListOf("Swica", "Viaggio in Calabria"),
        7142f,
        2269f
    ),
    MonthWithdrawModel(
        "Jan 2024",
        mutableListOf(130f, 999f),
        mutableListOf("Insurance", "Viaggio a Monaco"),
        7142f,
        2269f
    ),
    MonthWithdrawModel(
        "Dec 2023",
        mutableListOf(999f, 800f, 1000f),
        mutableListOf("Swica", "Viaggio in Calabria"),
        7142f,
        2269f
    ),
    MonthWithdrawModel(
        "Nov 2023",
        mutableListOf(999f, 800f, 1000f),
        mutableListOf("Swica", "Viaggio in Calabria"),
        7142f,
        2269f
    )

)

val stubBudgetModelLists = listOf(
    BudgetModel(
        nameBudget = "Cash",
        toBeTaxed = false,
        levelOfRisk = 0.1f,
        specificItemList = mutableListOf(
            BudgetSpecificItem(nameItem = "Ubs", moneyAdd = 24000),
            BudgetSpecificItem(nameItem = "Unicredit", moneyAdd = 4000)
        ), moneyAdded = 9493, actualValue = null
    ),
    BudgetModel(
        nameBudget = "Third Pillar",
        moneyAdded = 15000,
        toBeTaxed = true,
        levelOfRisk = 0.5f,
        specificItemList = mutableListOf()
    ),
    BudgetModel(
        nameBudget = "Crypto",
        toBeTaxed = false,
        levelOfRisk = 0.9f,
        specificItemList = mutableListOf(
            BudgetSpecificItem(nameItem = "Coinbase", moneyAdd = 4000),
            BudgetSpecificItem(nameItem = "Tangem", moneyAdd = 2400),
            BudgetSpecificItem(nameItem = "Bynance", moneyAdd = 3000)
        )
    )
)
