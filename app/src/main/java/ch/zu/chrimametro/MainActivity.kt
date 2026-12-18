package ch.zu.chrimametro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import ch.zu.chrimametro.navigation.BottomNavigationBar
import ch.zu.chrimametro.navigation.Screen
import ch.zu.chrimametro.ui.budget.BudgetViewModel
import ch.zu.chrimametro.ui.cashflow.CashFlowScreen
import ch.zu.chrimametro.ui.earning.EarningsScreen
import ch.zu.chrimametro.ui.earning.EarningsViewModel
import ch.zu.chrimametro.ui.expense.DataLoadState
import ch.zu.chrimametro.ui.expense.ExpensesScreen
import ch.zu.chrimametro.ui.expense.MainViewmodel
import ch.zu.chrimametro.ui.fire.FireScreen
import ch.zu.chrimametro.ui.fire.FireViewModel
import ch.zu.chrimametro.ui.graphs.GraphViewModel
import ch.zu.chrimametro.ui.loading.DataLoadErrorScreen
import ch.zu.chrimametro.ui.loading.DataLoadingScreen
import ch.zu.chrimametro.ui.monthbudget.MonthBudgetViewModel
import ch.zu.chrimametro.ui.split.SplitViewModel
import ch.zu.chrimametro.ui.theme.ChrimametroTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.concurrent.TimeUnit

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewmodel by viewModels()
    private val budgetViewmodel: BudgetViewModel by viewModels()
    private val monthBudgetViewModel: MonthBudgetViewModel by viewModels()
    private val pieChartViewModel: GraphViewModel by viewModels()
    private val earningsViewModel: EarningsViewModel by viewModels()
    private val splitViewModel: SplitViewModel by viewModels()
    private val fireViewModel: FireViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ChrimametroTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val loadState by viewModel.loadState.collectAsState()
                    Crossfade(targetState = loadState, label = "dataLoadState") { state ->
                        when (state) {
                            DataLoadState.Loading -> DataLoadingScreen()
                            DataLoadState.Error -> DataLoadErrorScreen(onRetry = viewModel::retry)
                            DataLoadState.Ready -> MainContent()
                        }
                    }
                }
            }
        }

        val workRequest: PeriodicWorkRequest = PeriodicWorkRequest.Builder(
            DataSyncWorker::class.java,
            repeatInterval = 1, // Specify the repeat interval in hours
            repeatIntervalTimeUnit = TimeUnit.HOURS
        ).build()
        // Enqueue the work request with WorkManager
        WorkManager.getInstance(applicationContext).enqueue(workRequest)
    }

    @Composable
    private fun MainContent() {
        val navController = rememberNavController()
        val navBackStackEntry = navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry.value?.destination?.route
        Scaffold(
            bottomBar = { BottomNavigationBar(navController = navController) },
            floatingActionButton = {
                if (currentRoute == Screen.HomeScreen.route) {
                    FloatingActionButton(
                        onClick = { viewModel.addNextMonth() },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.cd_add_month)
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.HomeScreen.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.HomeScreen.route) {
                    ExpensesScreen(viewModel = viewModel)
                }

                composable(Screen.EarnScreen.route) {
                    EarningsScreen(earningsViewModel)
                }
                composable(Screen.CashFlowScreen.route) {
                    CashFlowScreen(viewModel)
                }
                composable(Screen.FireScreen.route) {
                    FireScreen(fireViewModel)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.load()
    }
}
