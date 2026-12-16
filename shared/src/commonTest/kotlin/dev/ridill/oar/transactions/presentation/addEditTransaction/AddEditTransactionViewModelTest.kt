package dev.ridill.oar.transactions.presentation.addEditTransaction

import androidx.lifecycle.SavedStateHandle
import androidx.paging.PagingData
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleConfig
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleEntry
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleError
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleSummary
import dev.ridill.oar.budgetCycles.domain.model.CycleDurationUnit
import dev.ridill.oar.budgetCycles.domain.model.CycleHistoryEntry
import dev.ridill.oar.budgetCycles.domain.model.CycleSelector
import dev.ridill.oar.budgetCycles.domain.model.CycleStartDay
import dev.ridill.oar.budgetCycles.domain.repository.BudgetCycleRepository
import dev.ridill.oar.core.data.service.PlatformFormatting
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.service.ExpEvalService
import dev.ridill.oar.core.domain.util.EventBus
import dev.ridill.oar.core.ui.navigation.AddEditTransactionRoute
import dev.ridill.oar.transactions.domain.model.Transaction
import dev.ridill.oar.transactions.domain.repository.AddEditTransactionRepository
import dev.ridill.oar.util.PlatformTest
import dev.ridill.oar.util.TestMainDispatcher
import dev.ridill.oar.util.assertThat
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class AddEditTransactionViewModelTest : PlatformTest() {

    private val mainDispatcher = TestMainDispatcher()

    @BeforeTest
    fun setUp() {
        mainDispatcher.set()
    }

    @AfterTest
    fun tearDown() {
        mainDispatcher.reset()
    }

    private val transactionRepo = FakeAddEditTransactionRepository()
    private val numberFormatter = PlatformFormatting.numberFormatter("en-US")

    private fun viewModel() = AddEditTransactionViewModel(
        route = AddEditTransactionRoute(),
        savedStateHandle = SavedStateHandle(),
        cycleRepo = FakeBudgetCycleRepository(),
        transactionRepo = transactionRepo,
        evalService = ExpEvalService(),
        eventBus = EventBus(),
        currencyInfo = PlatformFormatting.currencyInfoProvider(),
        numberFormatter = numberFormatter,
        dateFormatter = PlatformFormatting.dateFormatter("en-US")
    )

    @Test
    fun recommendedAmountClick_fillsAmountField() = runTest(mainDispatcher.testDispatcher) {
        val vm = viewModel()
        backgroundScope.launch { vm.state.collect {} }

        vm.onRecommendedAmountClick(100L)

        assertThat(vm.amountInputState.text.toString())
            .isEqualTo(numberFormatter.number(value = 100L, isGroupingUsed = false))
    }

    @Test
    fun recommendedAmountClick_replacesTypedAmount() = runTest(mainDispatcher.testDispatcher) {
        val vm = viewModel()
        backgroundScope.launch { vm.state.collect {} }

        vm.amountInputState.edit { replace(0, length, "42") }
        vm.onRecommendedAmountClick(150L)

        assertThat(vm.amountInputState.text.toString())
            .isEqualTo(numberFormatter.number(value = 150L, isGroupingUsed = false))
    }

    @Test
    fun recommendedAmountClick_thenSave_persistsAmount() = runTest(mainDispatcher.testDispatcher) {
        val vm = viewModel()
        backgroundScope.launch { vm.state.collect {} }
        backgroundScope.launch { vm.events.collect {} }

        vm.onRecommendedAmountClick(50L)
        vm.onSaveClick()

        assertThat(transactionRepo.saved.map { it.amount }).containsExactly("50.0")
    }
}

private class FakeAddEditTransactionRepository : AddEditTransactionRepository {
    val saved = mutableListOf<Transaction>()

    override suspend fun getTransactionById(id: Long): Transaction? = null
    override fun getAmountRecommendations(): Flow<List<Long>> = flowOf(listOf(50L, 100L, 150L))
    override suspend fun saveTransaction(transaction: Transaction): Long {
        saved += transaction
        return saved.size.toLong()
    }

    override suspend fun deleteTransaction(id: Long) = Unit
    override suspend fun toggleExclusionById(id: Long, excluded: Boolean) = Unit
    override fun getFolderNameForId(id: Long?): Flow<String?> = flowOf(null)
}

private class FakeBudgetCycleRepository : BudgetCycleRepository {
    override fun getActiveCycleFlow(): Flow<BudgetCycleEntry?> = flowOf(null)
    override suspend fun getActiveCycle(): BudgetCycleEntry? = null
    override fun getCycleByIdFlow(id: Long): Flow<BudgetCycleEntry?> = flowOf(null)

    override suspend fun requireActiveCycle(): BudgetCycleEntry = TODO()
    override suspend fun getCycleConfig(): BudgetCycleConfig = TODO()
    override suspend fun updateCycleConfig(
        budget: Long,
        currency: Currency,
        startDay: CycleStartDay,
        duration: Long,
        durationUnit: CycleDurationUnit
    ) = TODO()

    override suspend fun updateBudgetForActiveCycle(value: Long) = TODO()
    override suspend fun updateCurrencyForActiveCycle(currency: Currency) = TODO()
    override suspend fun getLastCycle(): BudgetCycleEntry? = TODO()
    override fun scheduleCycleCompletion(cycle: BudgetCycleEntry): Result<Unit, BudgetCycleError> =
        TODO()

    override suspend fun scheduleLastCycleOrNew(): Result<Unit, BudgetCycleError> = TODO()
    override suspend fun completeOverdueCycleIfAny(): Result<BudgetCycleSummary?, BudgetCycleError> =
        TODO()

    override suspend fun createNewCycleAndScheduleCompletion(
        month: YearMonth,
        startNow: Boolean
    ): Result<Unit, BudgetCycleError> = TODO()

    override suspend fun createCycleEntryFromConfigForMonth(
        month: YearMonth,
        startNow: Boolean
    ): BudgetCycleEntry = TODO()

    override suspend fun updateConfigAndCreateNewCycle(
        budget: Long,
        currency: Currency,
        startDay: CycleStartDay,
        month: YearMonth,
        duration: Long,
        durationUnit: CycleDurationUnit,
        startNow: Boolean
    ): Result<Unit, BudgetCycleError> = TODO()

    override suspend fun completeCycleNowAndStartNext(id: Long): Result<BudgetCycleSummary, BudgetCycleError> =
        TODO()

    override suspend fun getCyclesSelectorsPagingData(query: String): Flow<PagingData<CycleSelector>> =
        TODO()

    override fun getActiveCycleDetails(): Flow<CycleHistoryEntry?> = TODO()
    override fun getCompletedCycleDetails(): Flow<PagingData<CycleHistoryEntry>> = TODO()
}
