package dev.ridill.oar.settings.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.util.UtilConstants
import dev.ridill.oar.settings.data.local.CurrencyListDao
import dev.ridill.oar.settings.data.toEntity
import dev.ridill.oar.settings.domain.repositoty.CurrencyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.withContext

internal class CurrencyRepositoryImpl(
    private val currencyListDao: CurrencyListDao,
    private val currencyInfo: CurrencyInfoProvider
) : CurrencyRepository {

    override suspend fun initCurrenciesList(): Unit = withContext(Dispatchers.Default) {
        val entities = currencyInfo.localeCurrencies()
            .map { it.toEntity(displayName = currencyInfo.displayName(it)) }
            .toTypedArray()
        currencyListDao.upsert(*entities)
    }

    override fun getCurrencyListPaged(
        searchQuery: String
    ): Flow<PagingData<Currency>> = Pager(
        config = PagingConfig(pageSize = UtilConstants.DEFAULT_PAGE_SIZE),
        pagingSourceFactory = { currencyListDao.getAllCurrencyCodesPaged(searchQuery) }
    ).flow
        .mapLatest { pagingData ->
            pagingData.map { Currency(it) }
        }
}