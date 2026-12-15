package dev.ridill.oar.budgetCycles.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.filter
import androidx.paging.map
import dev.ridill.oar.core.data.db.withWriteTransaction
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.error_cycle_not_active
import dev.ridill.oar.shared.resources.error_cycle_not_found
import dev.ridill.oar.shared.resources.error_failed_to_start_cycle
import dev.ridill.oar.shared.resources.error_illegal_cycle_action
import dev.ridill.oar.shared.resources.error_unknown
import dev.ridill.oar.aggregations.data.local.AggregationsDao
import dev.ridill.oar.budgetCycles.data.local.BudgetCycleDao
import dev.ridill.oar.budgetCycles.data.local.entity.BudgetCycleEntity
import dev.ridill.oar.budgetCycles.data.toEntity
import dev.ridill.oar.budgetCycles.data.toEntry
import dev.ridill.oar.budgetCycles.data.toHistoryEntry
import dev.ridill.oar.budgetCycles.domain.cycleManager.CycleManager
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleConfig
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleEntry
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleError
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleSummary
import dev.ridill.oar.budgetCycles.domain.model.CycleDurationUnit
import dev.ridill.oar.budgetCycles.domain.model.CycleHistoryEntry
import dev.ridill.oar.budgetCycles.domain.model.CycleSelector
import dev.ridill.oar.budgetCycles.domain.model.CycleStartDay
import dev.ridill.oar.budgetCycles.domain.model.CycleStartDayType
import dev.ridill.oar.budgetCycles.domain.repository.BudgetCycleRepository
import dev.ridill.oar.budgetCycles.domain.repository.CycleEntryCreationFailedThrowable
import dev.ridill.oar.budgetCycles.domain.repository.CycleNotActiveThrowable
import dev.ridill.oar.budgetCycles.domain.repository.CycleNotFoundThrowable
import dev.ridill.oar.budgetCycles.domain.repository.IllegalCycleThrowable
import dev.ridill.oar.budgetCycles.domain.repository.NoActiveCycleThrowable
import dev.ridill.oar.budgetCycles.domain.util.CycleDateCalculator
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.EntityIds
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.UtilConstants
import dev.ridill.oar.core.domain.util.logD
import dev.ridill.oar.core.domain.util.logE
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.domain.util.orZero
import dev.ridill.oar.core.domain.util.rethrowIfCoroutineCancellation
import dev.ridill.oar.core.domain.util.tryOrNull
import dev.ridill.oar.folders.domain.model.AggregateType
import dev.ridill.oar.settings.data.local.ConfigDao
import dev.ridill.oar.settings.data.local.ConfigKey
import dev.ridill.oar.settings.data.local.entity.ConfigEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.withContext
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.YearMonth
import kotlinx.datetime.atTime
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth
import kotlin.math.absoluteValue

private const val TAG = "BudgetCycleRepository"

internal class BudgetCycleRepositoryImpl(
    private val db: OarDatabase,
    private val cycleDao: BudgetCycleDao,
    private val aggDao: AggregationsDao,
    private val configDao: ConfigDao,
    private val manager: CycleManager,
    private val cycleDateCalculator: CycleDateCalculator,
    private val currencyInfo: CurrencyInfoProvider,
    private val dateFormatter: DateFormatter
) : BudgetCycleRepository {

    override fun getActiveCycleFlow(): Flow<BudgetCycleEntry?> = cycleDao
        .getActiveCycleFlow()
        .mapLatest { it?.toEntry() }

    override suspend fun getActiveCycle(): BudgetCycleEntry? = withContext(Dispatchers.IO) {
        cycleDao.getActiveCycleDetailsView()?.toEntry()
    }

    override suspend fun requireActiveCycle(): BudgetCycleEntry = withContext(Dispatchers.IO) {
        cycleDao.getActiveCycleDetailsView()?.toEntry()
            ?: throw NoActiveCycleThrowable()
    }

    override suspend fun getCycleConfig(): BudgetCycleConfig = withContext(Dispatchers.IO) {
        val budgetAmount = configDao.getCycleBudget()?.toLongOrNull().orZero()
        val budgetCurrency = configDao.getCycleCurrencyCode()
            ?.let { Currency(it) }
            ?: currencyInfo.deviceCurrency

        val type = configDao.getCycleStartDayType()
            ?.let { tryOrNull { CycleStartDayType.valueOf(it) } }
            ?: CycleStartDayType.LAST_DAY_OF_MONTH

        val startDay = when (type) {
            CycleStartDayType.FIRST_DAY_OF_MONTH -> CycleStartDay.FirstDayOfMonth

            CycleStartDayType.LAST_DAY_OF_MONTH -> CycleStartDay.LastDayOfMonth

            CycleStartDayType.SPECIFIC_DAY_OF_MONTH -> {
                val dayOfMonth =
                    configDao.getValueForKey(ConfigKey.CYCLE_START_DAY_OF_MONTH)
                        ?.toIntOrNull() ?: 1
                CycleStartDay.SpecificDayOfMonth(dayOfMonth)
            }
        }

        val duration = configDao.getCycleDuration()?.toLongOrNull() ?: 1L
        val durationUnit = configDao.getCycleDurationUnit()
            ?.let { tryOrNull { CycleDurationUnit.valueOf(it) } }
            ?: CycleDurationUnit.MONTH

        return@withContext BudgetCycleConfig(
            budget = budgetAmount,
            currency = budgetCurrency,
            startDay = startDay,
            duration = duration,
            durationUnit = durationUnit
        )
    }

    override suspend fun updateCycleConfig(
        budget: Long,
        currency: Currency,
        startDay: CycleStartDay,
        duration: Long,
        durationUnit: CycleDurationUnit
    ): Unit = withContext(Dispatchers.IO) {
        val startDayOfMonth = when (startDay) {
            is CycleStartDay.FirstDayOfMonth -> 1
            is CycleStartDay.SpecificDayOfMonth -> startDay.dayOfMonth
            is CycleStartDay.LastDayOfMonth -> -1
        }
        // One upsert inside the transaction: coroutines launched outside the transaction's
        // context can't use its connection, and would wait on it forever
        db.withWriteTransaction {
            configDao.upsert(
                ConfigEntity(ConfigKey.CYCLE_BUDGET_AMOUNT, budget.toString()),
                ConfigEntity(ConfigKey.CYCLE_CURRENCY_CODE, currency.currencyCode),
                ConfigEntity(ConfigKey.CYCLE_START_DAY_TYPE, startDay.type.name),
                ConfigEntity(ConfigKey.CYCLE_START_DAY_OF_MONTH, startDayOfMonth.toString()),
                ConfigEntity(ConfigKey.CYCLE_DURATION, duration.toString()),
                ConfigEntity(ConfigKey.CYCLE_DURATION_UNIT, durationUnit.name)
            )
        }
    }

    override suspend fun updateBudgetForActiveCycle(value: Long) = withContext(Dispatchers.IO) {
        db.withWriteTransaction {
            configDao.upsert(
                ConfigEntity(
                    configKey = ConfigKey.CYCLE_BUDGET_AMOUNT,
                    configValue = value.toString()
                )
            )
            cycleDao.updateBudgetForActiveCycle(value)
        }
    }

    override suspend fun updateCurrencyForActiveCycle(
        currency: Currency
    ) = withContext(Dispatchers.IO) {
        db.withWriteTransaction {
            configDao.upsert(
                ConfigEntity(
                    configKey = ConfigKey.CYCLE_CURRENCY_CODE,
                    configValue = currency.currencyCode
                )
            )
            cycleDao.updateCurrencyCodeForActiveCycle(currency.currencyCode)
        }
    }

    override suspend fun getLastCycle(): BudgetCycleEntry? = withContext(Dispatchers.IO) {
        cycleDao.getLastCycle()?.toEntry()
    }

    override fun scheduleCycleCompletion(
        cycle: BudgetCycleEntry
    ): Result<Unit, BudgetCycleError> = manager
        .scheduleCycleCompletion(
            cycleId = cycle.id,
            endDate = cycle.endDate
                .plus(1, DateTimeUnit.DAY)
                .atTime(0, 0)
        )

    override suspend fun scheduleLastCycleOrNew(): Result<Unit, BudgetCycleError> =
        withContext(Dispatchers.IO) {
            try {
                val lastCycle = getLastCycle()
                val dateNow = DateUtil.dateNow()
                logD(TAG) { "lastCycle ID = ${lastCycle?.id}" }
                if (lastCycle?.active == true && (lastCycle.endDate < dateNow)) {
                    logI(TAG) { "Last cycle is overdue, completing it" }
                    return@withContext when (val result = completeOverdueCycleIfAny()) {
                        is Result.Success -> Result.Success(Unit)
                        is Result.Error -> Result.Error(result.error, result.message)
                    }
                }

                // Last day of a cycle is still part of it
                val isLastCycleActiveRightNow = lastCycle?.active == true
                        && !(lastCycle.endDate < dateNow)
                logD(TAG) { "isLastCycleActiveRightNow = $isLastCycleActiveRightNow" }

                return@withContext if (isLastCycleActiveRightNow) {
                    // Continue Ongoing cycle
                    // Schedule its completion alarm
                    logI(TAG) { "Continuing ongoing cycle" }
                    scheduleCycleCompletion(lastCycle)
                } else {
                    logI(TAG) { "Creating new cycle" }
                    createNewCycleAndScheduleCompletion(month = dateNow.yearMonth)
                }
            } catch (t: Throwable) {
                t.rethrowIfCoroutineCancellation()
                logE(t, TAG) { "scheduleLastCycleOrNew failed" }
                Result.Error(
                    error = BudgetCycleError.UNKNOWN,
                    message = UiText.StringResource(Res.string.error_failed_to_start_cycle, true)
                )
            }
        }

    override suspend fun completeOverdueCycleIfAny(): Result<BudgetCycleSummary?, BudgetCycleError> =
        withContext(Dispatchers.IO) {
            val activeCycle = getActiveCycle() ?: return@withContext Result.Success(null)
            if (!(activeCycle.endDate < DateUtil.dateNow())) {
                // Still running; (re)schedule its alarm in case it was lost
                return@withContext when (val result = scheduleCycleCompletion(activeCycle)) {
                    is Result.Success -> Result.Success(null)
                    is Result.Error -> Result.Error(result.error, result.message)
                }
            }
            logI(TAG) { "Active cycle ${activeCycle.id} is overdue, completing" }
            completeCycleNowAndStartNext(activeCycle.id)
        }

    override suspend fun createNewCycleAndScheduleCompletion(
        month: YearMonth,
        startNow: Boolean
    ): Result<Unit, BudgetCycleError> = withContext(Dispatchers.IO) {
        try {
            logI(TAG) { "createNewCycleAndScheduleCompletion() called with: month = $month" }
            val entry = createCycleEntryFromConfigForMonth(month = month, startNow = startNow)
            logI(TAG) { "inserting cycle from ${entry.startDate} to ${entry.endDate}" }
            val existingCycle = cycleDao
                .getCycleForDate(startDate = entry.startDate, endDate = entry.endDate)
            logI(TAG) { "existing cycle found with ID = ${existingCycle?.id}" }

            val cycleId = existingCycle?.id
                ?: cycleDao.upsert(entry.toEntity()).first()
                    .takeIf { it != -1L }
                ?: throw CycleEntryCreationFailedThrowable(entry)

            logI(TAG) { "continuing with cycleId = $cycleId" }
            updateActiveCycleId(cycleId)
            val activeCycle = cycleDao.getActiveCycle()
                ?: throw CycleNotFoundThrowable(cycleId)
            logD(TAG) { "cycle created with ID = $cycleId" }
            existingCycle?.id?.let { manager.cancelCycleCompletion(it) }
            scheduleCycleCompletion(activeCycle.toEntry(true))
        } catch (t: CycleEntryCreationFailedThrowable) {
            logE(t, TAG) { "createNewCycleAndScheduleCompletion" }
            Result.Error(
                error = BudgetCycleError.CREATION_FAILED,
                message = UiText.StringResource(Res.string.error_failed_to_start_cycle, true)
            )
        } catch (t: Throwable) {
            t.rethrowIfCoroutineCancellation()
            logE(t, TAG) { "createNewCycleAndScheduleCompletion" }
            Result.Error(
                error = BudgetCycleError.UNKNOWN,
                message = UiText.StringResource(Res.string.error_unknown, true)
            )
        }
    }

    override suspend fun createCycleEntryFromConfigForMonth(
        month: YearMonth,
        startNow: Boolean
    ): BudgetCycleEntry = withContext(Dispatchers.IO) {
        logI(TAG) { "createCycleEntryFromConfigForMonth() called with: month = $month" }
        val config = getCycleConfig()
        val dateNow = DateUtil.dateNow()
        logD(TAG) { "createCycleEntryFromConfigForMonth: startDay = ${config.startDay}" }
        val period = cycleDateCalculator.periodForMonth(config.startDay, month)
        val startDate = if (startNow) dateNow else period.start
        val endDate = period.end

        logD(TAG) { "startDate = $startDate, endDate = $endDate" }

        return@withContext BudgetCycleEntry(
            id = EntityIds.DEFAULT_ID_LONG,
            startDate = startDate,
            endDate = endDate,
            budget = config.budget,
            currency = config.currency,
            active = false
        )
    }

    override suspend fun completeCycleNowAndStartNext(
        id: Long
    ): Result<BudgetCycleSummary, BudgetCycleError> = withContext(Dispatchers.IO) {
        logI(TAG) { "completeCurrentCycleAndStartNext() called with ID = $id" }
        try {
            db.withWriteTransaction {
                val cycleById = cycleDao.getCycleById(id)
                    ?: throw CycleNotFoundThrowable(id)
                logD(TAG) { "cycle found, active = ${cycleById.active}" }

                if (!cycleById.active) throw CycleNotActiveThrowable(id)

                val enforcedCycleEndDate = DateUtil.dateNow().minus(1L, DateTimeUnit.DAY)
                if ((cycleById.startDate > enforcedCycleEndDate))
                    throw IllegalCycleThrowable()

                if (cycleById.endDate != enforcedCycleEndDate) {
                    // Update active cycles endDate to yesterday
                    cycleDao.upsert(
                        BudgetCycleEntity(
                            id = id,
                            startDate = cycleById.startDate,
                            endDate = enforcedCycleEndDate,
                            budget = cycleById.budget,
                            currencyCode = cycleById.currencyCode,
                        )
                    )
                }

                // Create Next Cycle Entry
                val newCycleResult = createNewCycleAndScheduleCompletion(
                    month = cycleDateCalculator.nextCycleMonth(
                        startDay = getCycleConfig().startDay,
                        // Scheduled end, so completing late doesn't skip a period
                        completedCycleScheduledEnd = cycleById.endDate,
                        today = DateUtil.dateNow()
                    ),
                    startNow = true
                )

                return@withWriteTransaction when (newCycleResult) {
                    is Result.Error -> Result.Error(
                        error = newCycleResult.error,
                        message = newCycleResult.message
                    )

                    is Result.Success -> {
                        // Get Aggregate
                        val cycleConfig = getCycleConfig()
                        val aggregateForCycle = aggDao.getAggregateAmountForCycle(id)
                        val aggregateType = AggregateType.fromAmount(aggregateForCycle)
                        val summary = BudgetCycleSummary(
                            aggregateAmount = aggregateForCycle.absoluteValue,
                            aggregateType = aggregateType,
                            currency = cycleConfig.currency
                        )
                        logD(TAG) { "summary built with aggregateType = ${summary.aggregateType}" }

                        Result.Success(summary)
                    }
                }
            }
        } catch (t: CycleNotFoundThrowable) {
            logE(t) { "completeCurrentCycleAndStartNext" }
            Result.Error(
                error = BudgetCycleError.CYCLE_NOT_FOUND,
                message = UiText.StringResource(Res.string.error_cycle_not_found, true)
            )
        } catch (t: CycleNotActiveThrowable) {
            logE(t) { "completeCurrentCycleAndStartNext" }
            Result.Error(
                error = BudgetCycleError.CYCLE_NOT_ACTIVE,
                message = UiText.StringResource(Res.string.error_cycle_not_active, true)
            )
        } catch (t: IllegalCycleThrowable) {
            logE(t) { "completeCurrentCycleAndStartNext" }
            Result.Error(
                error = BudgetCycleError.ILLEGAL_CYCLE,
                message = UiText.StringResource(Res.string.error_illegal_cycle_action, true)
            )
        } catch (t: CycleEntryCreationFailedThrowable) {
            logE(t) { "completeCurrentCycleAndStartNext" }
            Result.Error(
                error = BudgetCycleError.CREATION_FAILED,
                message = UiText.StringResource(Res.string.error_failed_to_start_cycle, true)
            )
        } catch (t: Throwable) {
            logE(t) { "completeCurrentCycleAndStartNext" }
            t.rethrowIfCoroutineCancellation()
            Result.Error(
                error = BudgetCycleError.UNKNOWN,
                message = UiText.StringResource(Res.string.error_unknown)
            )
        }
    }

    override fun getCycleByIdFlow(id: Long): Flow<BudgetCycleEntry?> = cycleDao
        .getCycleByIdFlow(id)
        .mapLatest { it?.toEntry() }
        .distinctUntilChanged()

    override suspend fun updateConfigAndCreateNewCycle(
        budget: Long,
        currency: Currency,
        startDay: CycleStartDay,
        month: YearMonth,
        duration: Long,
        durationUnit: CycleDurationUnit,
        startNow: Boolean
    ): Result<Unit, BudgetCycleError> = withContext(Dispatchers.IO) {
        db.withWriteTransaction {
            updateCycleConfig(
                budget = budget,
                currency = currency,
                startDay = startDay,
                duration = duration,
                durationUnit = durationUnit
            )

            createNewCycleAndScheduleCompletion(
                month = month,
                startNow = startNow
            )
        }
    }

    private suspend fun updateActiveCycleId(id: Long) = withContext(Dispatchers.IO) {
        logD(TAG) { "updateActiveCycleId() called with: id = $id" }
        configDao.upsert(
            ConfigEntity(
                configKey = ConfigKey.ACTIVE_CYCLE_ID,
                configValue = id.toString()
            )
        )
        logI(TAG) { "set Id = $id as active cycle" }
    }

    override suspend fun getCyclesSelectorsPagingData(
        query: String
    ): Flow<PagingData<CycleSelector>> = Pager(
        config = PagingConfig(pageSize = UtilConstants.DEFAULT_PAGE_SIZE),
        pagingSourceFactory = { cycleDao.getCycleSelectionItems() }
    ).flow
        .mapLatest { pagingData ->
            pagingData.filter {
                dateFormatter.dateRange(it.startDate, it.endDate).contains(query, ignoreCase = true)
                        || query.contains(
                    other = dateFormatter.monthShortName(it.startDate.month),
                    ignoreCase = true
                )
                        || query.contains(
                    other = dateFormatter.monthShortName(it.endDate.month),
                    ignoreCase = true
                )
                        || query.contains(it.startDate.year.toString())
                        || query.contains(it.endDate.year.toString())
            }
        }

    override fun getActiveCycleDetails(): Flow<CycleHistoryEntry?> = cycleDao
        .getActiveCycleFlow()
        .mapLatest { it?.toHistoryEntry() }

    override fun getCompletedCycleDetails(): Flow<PagingData<CycleHistoryEntry>> = Pager(
        config = PagingConfig(pageSize = UtilConstants.DEFAULT_PAGE_SIZE),
        pagingSourceFactory = { cycleDao.getNotActiveCycleDetails() }
    ).flow
        .mapLatest { pagingData ->
            pagingData.map { it.toHistoryEntry() }
        }
}