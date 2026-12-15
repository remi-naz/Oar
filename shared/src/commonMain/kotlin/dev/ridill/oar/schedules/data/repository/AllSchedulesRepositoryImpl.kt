package dev.ridill.oar.schedules.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.insertSeparators
import androidx.paging.map
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.error_schedule_not_found
import dev.ridill.oar.shared.resources.error_unknown
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.data.preferences.animPreferences.AnimPreferencesManager
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.UtilConstants
import dev.ridill.oar.core.domain.util.isSameMonthAs
import dev.ridill.oar.core.domain.util.logW
import dev.ridill.oar.core.domain.util.rethrowIfCoroutineCancellation
import dev.ridill.oar.core.domain.util.withDayOfMonth
import dev.ridill.oar.schedules.data.local.SchedulePagingSource
import dev.ridill.oar.schedules.data.local.SchedulesDao
import dev.ridill.oar.schedules.data.toScheduleItem
import dev.ridill.oar.schedules.domain.model.ScheduleListItemUiModel
import dev.ridill.oar.schedules.domain.model.ScheduleSeparator
import dev.ridill.oar.schedules.domain.repository.AllSchedulesRepository
import dev.ridill.oar.schedules.domain.repository.ScheduleError
import dev.ridill.oar.schedules.domain.repository.SchedulesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.atTime
import kotlinx.datetime.plus

internal class AllSchedulesRepositoryImpl(
    private val dao: SchedulesDao,
    private val repo: SchedulesRepository,
    private val animPreferencesManager: AnimPreferencesManager,
    private val db: OarDatabase,
    private val applicationScope: CoroutineScope,
) : AllSchedulesRepository {
    private val _currentDate = MutableStateFlow(DateUtil.dateNow())
    private val currentDate = _currentDate.asStateFlow()

    override fun refreshCurrentDate() {
        _currentDate.update { DateUtil.dateNow() }
    }

    override fun getSchedulesPagingData(): Flow<PagingData<ScheduleListItemUiModel>> = currentDate
        .flatMapLatest { dateNow ->
            Pager(
                config = PagingConfig(UtilConstants.DEFAULT_PAGE_SIZE),
                pagingSourceFactory = {
                    SchedulePagingSource(
                        dao = dao,
                        db = db,
                        applicationScope = applicationScope,
                        dateNow = dateNow
                    )
                }
            ).flow.mapLatest { pagingData ->
                val currentMonthStartDateTime = dateNow
                    .withDayOfMonth(1)
                    .atTime(0, 0)
                val nextMonthStartDateTime = dateNow
                    .withDayOfMonth(1)
                    .plus(1, DateTimeUnit.MONTH)
                    .atTime(0, 0)

                pagingData.map { entity ->
                    entity.toScheduleItem(
                        canMarkPaid = entity.nextPaymentTimestamp?.isSameMonthAs(dateNow) == true
                                || entity.nextPaymentTimestamp?.let { it < currentMonthStartDateTime } == true
                    )
                }
                    .insertSeparators<ScheduleListItemUiModel.ScheduleItem, ScheduleListItemUiModel> { before, after ->
                        when {
                            before?.nextPaymentTimestamp
                                ?.isSameMonthAs(currentMonthStartDateTime) != true
                                    && after?.nextPaymentTimestamp
                                ?.isSameMonthAs(currentMonthStartDateTime) == true
                                -> ScheduleListItemUiModel.TypeSeparator(ScheduleSeparator.THIS_MONTH)

                            before?.nextPaymentTimestamp?.let { it < currentMonthStartDateTime } != true
                                    && after?.nextPaymentTimestamp?.let { it < currentMonthStartDateTime } == true
                                -> ScheduleListItemUiModel.TypeSeparator(ScheduleSeparator.PAST_DUE)

                            before?.nextPaymentTimestamp?.let { it > nextMonthStartDateTime } != true
                                    && after?.nextPaymentTimestamp?.let { it > nextMonthStartDateTime } == true
                                -> ScheduleListItemUiModel.TypeSeparator(ScheduleSeparator.UPCOMING)

                            (before == null
                                    || before.nextPaymentTimestamp != null)
                                    && after != null
                                    && after.nextPaymentTimestamp == null ->
                                ScheduleListItemUiModel.TypeSeparator(ScheduleSeparator.RETIRED)

                            else -> null
                        }
                    }
            }
        }

    override suspend fun markScheduleAsPaid(
        id: Long
    ): Result<Unit, ScheduleError> = withContext(Dispatchers.IO) {
        try {
            val schedule = repo.getScheduleById(id)
                ?: throw ScheduleNotFoundThrowable()
            repo.addPaymentToSchedule(schedule)
            Result.Success(Unit)
        } catch (_: ScheduleNotFoundThrowable) {
            logW { "Mark schedule as paid failed, schedule $id not found" }
            Result.Error(
                ScheduleError.SCHEDULE_NOT_FOUND,
                UiText.StringResource(Res.string.error_schedule_not_found)
            )
        } catch (t: Throwable) {
            t.rethrowIfCoroutineCancellation()
            logW { "Mark schedule as paid failed for schedule $id: ${t::class.simpleName}" }
            Result.Error(
                ScheduleError.UNKNOWN,
                t.message?.let {
                    UiText.DynamicString(it)
                } ?: UiText.StringResource(Res.string.error_unknown)
            )
        }
    }

    override suspend fun deleteSchedulesById(ids: Set<Long>) = withContext(Dispatchers.IO) {
        repo.deleteSchedulesByIds(ids)
    }

    override fun shouldShowActionPreview(): Flow<Boolean> = animPreferencesManager.preferences
        .mapLatest { it.showScheduleItemActionPreview }
        .distinctUntilChanged()

    override suspend fun disableActionPreview() =
        animPreferencesManager.disableScheduleItemActionPreview()
}

internal class ScheduleNotFoundThrowable : Throwable("Schedule not found")