package dev.ridill.oar.core.data.db

import androidx.room.AutoMigration
import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.ProvidedAutoMigrationSpec
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import dev.ridill.oar.aggregations.data.local.AggregationsDao
import dev.ridill.oar.budgetCycles.data.local.BudgetCycleDao
import dev.ridill.oar.budgetCycles.data.local.entity.BudgetCycleEntity
import dev.ridill.oar.budgetCycles.data.local.view.BudgetCycleDetailsView
import dev.ridill.oar.core.domain.util.logE
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.folders.data.local.FolderDao
import dev.ridill.oar.folders.data.local.entity.FolderEntity
import dev.ridill.oar.folders.data.local.entity.FolderFtsEntity
import dev.ridill.oar.moneyPiles.data.local.MoneyPileDao
import dev.ridill.oar.moneyPiles.data.local.entity.MoneyPileEntity
import dev.ridill.oar.moneyPiles.data.local.entity.MoneyPileFtsEntity
import dev.ridill.oar.moneyPiles.data.local.entity.MoneyPileTransactionsEntity
import dev.ridill.oar.moneyPiles.data.local.view.MoneyPileAggregateView
import dev.ridill.oar.moneyPiles.data.local.view.MoneyPileTransactionDao
import dev.ridill.oar.schedules.data.local.SchedulesDao
import dev.ridill.oar.schedules.data.local.entity.ScheduleEntity
import dev.ridill.oar.settings.data.local.ConfigDao
import dev.ridill.oar.settings.data.local.CurrencyListDao
import dev.ridill.oar.settings.data.local.entity.ConfigEntity
import dev.ridill.oar.settings.data.local.entity.CurrencyListEntity
import dev.ridill.oar.statistics.data.local.StatisticsCardDao
import dev.ridill.oar.statistics.data.local.entity.StatisticsCardEntity
import dev.ridill.oar.tags.data.local.TagTrigramDao
import dev.ridill.oar.tags.data.local.TagsDao
import dev.ridill.oar.tags.data.local.entity.TagEntity
import dev.ridill.oar.tags.data.local.entity.TagFtsEntity
import dev.ridill.oar.tags.data.local.entity.TagTrigramEntity
import dev.ridill.oar.tags.domain.util.TrigramGenerator
import dev.ridill.oar.transactions.data.local.TransactionDao
import dev.ridill.oar.transactions.data.local.entity.TransactionEntity
import dev.ridill.oar.transactions.data.local.entity.TransactionFtsEntity
import dev.ridill.oar.transactions.data.local.views.TransactionDetailsView
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

@Database(
    entities = [
        BudgetCycleEntity::class,
        ConfigEntity::class,
        TransactionEntity::class,
        TagEntity::class,
        FolderEntity::class,
        ScheduleEntity::class,
        CurrencyListEntity::class,
        MoneyPileEntity::class,
        MoneyPileTransactionsEntity::class,
        TransactionFtsEntity::class,
        TagFtsEntity::class,
        FolderFtsEntity::class,
        MoneyPileFtsEntity::class,
        TagTrigramEntity::class,
        StatisticsCardEntity::class,
    ],
    views = [
        BudgetCycleDetailsView::class,
        TransactionDetailsView::class,
        MoneyPileAggregateView::class,
    ],
    version = OarDatabase.VERSION,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 7, to = 8),
        AutoMigration(from = 8, to = 9),
        AutoMigration(from = 9, to = 10, spec = FtsIndexRebuildSpec::class),
        AutoMigration(from = 10, to = 11),
        AutoMigration(from = 11, to = 12, spec = TagTrigramBackfillSpec::class),
        AutoMigration(from = 12, to = 13),
        AutoMigration(from = 13, to = 14),
    ]
)
@TypeConverters(DateTimeConverter::class)
@ConstructedBy(OarDatabaseConstructor::class)
abstract class OarDatabase : RoomDatabase() {
    companion object {
        const val NAME = "Oar.db"

        /**
         * The schema version. Bump it only with a migration, the schema JSON and a migration test
         * (DEV-40). Restore refuses backups whose database is newer than this.
         */
        const val VERSION = 14
    }

    // Dao Methods
    internal abstract fun aggregationDao(): AggregationsDao
    abstract fun budgetCycleDao(): BudgetCycleDao
    abstract fun transactionDao(): TransactionDao
    abstract fun tagsDao(): TagsDao
    internal abstract fun folderDao(): FolderDao
    abstract fun schedulesDao(): SchedulesDao
    internal abstract fun currencyListDao(): CurrencyListDao
    abstract fun configDao(): ConfigDao
    abstract fun moneyPileDao(): MoneyPileDao
    abstract fun moneyPileTransactionsDao(): MoneyPileTransactionDao
    abstract fun tagTrigramDao(): TagTrigramDao
    internal abstract fun statisticsCardDao(): StatisticsCardDao
}

// Room generates the actual object for each target
@Suppress("KotlinNoActualForExpect")
internal expect object OarDatabaseConstructor : RoomDatabaseConstructor<OarDatabase> {
    override fun initialize(): OarDatabase
}

/**
 * Room's generated 9->10 auto-migration creates the FTS4 tables and content-sync triggers, but
 * leaves them empty - the `rebuild` command backfills them from the already-migrated content
 * tables so existing rows are searchable immediately, not just after their next edit.
 */
class FtsIndexRebuildSpec : AutoMigrationSpec {
    // Overrides the SQLiteConnection variant: with a SQLiteDriver configured, Room never calls the
    // SupportSQLiteDatabase one.
    override fun onPostMigrate(connection: SQLiteConnection) {
        listOf("transaction_fts", "tag_fts", "folder_fts", "money_pile_fts").forEach { table ->
            connection.execSQL("INSERT INTO `$table`(`$table`) VALUES('rebuild')")
        }
    }
}

/**
 * Room's generated 11->12 auto-migration creates the `tag_trigram` table/indices/FK, but it's
 * empty until each tag is next written - this backfills it from every tag that already exists,
 * batched inside one transaction so large tag lists don't hold everything in memory at once.
 */
@ProvidedAutoMigrationSpec
class TagTrigramBackfillSpec(
    // Provided to the database builder, because Room can only create specs with no-arg
    // constructors itself
    private val trigramGenerator: TrigramGenerator
) : AutoMigrationSpec {

    // Overrides the SQLiteConnection variant: with a SQLiteDriver configured, Room never calls the
    // SupportSQLiteDatabase one. Room already runs auto-migrations inside a transaction.
    override fun onPostMigrate(connection: SQLiteConnection) {
        val tags = buildList {
            connection.prepare("SELECT id, name FROM tag_table").use { statement ->
                while (statement.step()) add(statement.getLong(0) to statement.getText(1))
            }
        }
        connection.prepare(
            "INSERT OR IGNORE INTO tag_trigram (trigram, tagId) VALUES (?, ?)"
        ).use { insert ->
            tags.chunked(BACKFILL_BATCH_SIZE).forEach { batch ->
                batch.forEach { (tagId, name) ->
                    trigramGenerator.forName(name).forEach { trigram ->
                        insert.bindText(1, trigram)
                        insert.bindLong(2, tagId)
                        insert.step()
                        insert.reset()
                    }
                }
            }
        }
    }

    private companion object {
        const val BACKFILL_BATCH_SIZE = 500
    }
}

private const val MIGRATION_TAG = "OarDatabaseMigration"

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(connection: SQLiteConnection) {
        logI(MIGRATION_TAG) { "Migrating database 5 -> 6" }
        val zone = TimeZone.currentSystemDefault()
        migrateColumn(connection, zone, "transaction_table", "id", "timestamp")
        migrateColumn(connection, zone, "schedules_table", "id", "last_payment_timestamp")
        migrateColumn(connection, zone, "schedules_table", "id", "next_payment_timestamp")
        migrateColumn(connection, zone, "folder_table", "id", "created_timestamp")
        migrateColumn(connection, zone, "tag_table", "id", "created_timestamp")
        logI(MIGRATION_TAG) { "Migrated database 5 -> 6" }
    }

    private fun migrateColumn(
        connection: SQLiteConnection,
        zone: TimeZone,
        table: String,
        idColumn: String,
        column: String
    ) {
        var convertedCount = 0
        var unparsableCount = 0
        try {
            // Read every row before updating, so the UPDATEs can't disturb the scan
            val rows = buildList {
                connection.prepare(
                    "SELECT $idColumn, $column FROM $table WHERE $column IS NOT NULL"
                ).use { statement ->
                    while (statement.step()) add(statement.getLong(0) to statement.getText(1))
                }
            }
            connection.prepare("UPDATE $table SET $column = ? WHERE $idColumn = ?").use { update ->
                rows.forEach { (id, value) ->
                    // Skip rows that are already in UTC instant format
                    if (value.endsWith('Z') || value.contains('+')) return@forEach
                    val utcStr = runCatching {
                        LocalDateTime.parse(value)
                            .toInstant(zone)
                            .toString()
                    }.getOrNull() ?: run {
                        unparsableCount++
                        return@forEach
                    }
                    update.bindText(1, utcStr)
                    update.bindLong(2, id)
                    update.step()
                    update.reset()
                    convertedCount++
                }
            }
        } catch (t: Throwable) {
            // Swallowed so a bad row can't block the upgrade, but the skipped conversion must be traceable
            logE(t, MIGRATION_TAG) { "Failed converting $table.$column after $convertedCount row(s)" }
        } finally {
            logI(MIGRATION_TAG) {
                "$table.$column: converted = $convertedCount, unparsable = $unparsableCount"
            }
        }
    }
}

// TransactionType(CREDIT, DEBIT) was renamed to FundMovement(IN, OUT); stored enum names must
// be rewritten and the dependent views recreated with the updated column/literal references.
val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(connection: SQLiteConnection) {
        logI(MIGRATION_TAG) { "Migrating database 6 -> 7" }
        // Views reference the `type` column and old enum literals; drop dependents before views.
        connection.execSQL("DROP VIEW IF EXISTS `budget_cycle_details_view`")
        connection.execSQL("DROP VIEW IF EXISTS `transaction_details_view`")

        connection.execSQL("UPDATE transaction_table SET type = 'IN' WHERE type = 'CREDIT'")
        connection.execSQL("UPDATE transaction_table SET type = 'OUT' WHERE type = 'DEBIT'")
        connection.execSQL("UPDATE schedules_table SET type = 'IN' WHERE type = 'CREDIT'")
        connection.execSQL("UPDATE schedules_table SET type = 'OUT' WHERE type = 'DEBIT'")

        connection.execSQL(
            """CREATE VIEW `transaction_details_view` AS SELECT tx.id AS transactionId,
        tx.note AS transactionNote,
        tx.amount AS transactionAmount,
        tx.timestamp AS transactionTimestamp,
        tx.type AS fundMovement,
        tx.currency_code AS currencyCode,
        cyc.id AS cycleId,
        cyc.start_date AS cycleStartDate,
        cyc.end_date AS cycleEndDate,
        tag.id AS tagId,
        tag.name AS tagName,
        tag.color_code AS tagColorCode,
        tag.created_timestamp AS tagCreatedTimestamp,
        folder.id AS folderId,
        folder.name AS folderName,
        folder.created_timestamp AS folderCreatedTimestamp,
        tx.schedule_id as scheduleId,
        (CASE WHEN 1 IN (tx.is_excluded, tag.is_excluded, folder.is_excluded) THEN 1 ELSE 0 END) AS excluded
        FROM transaction_table tx
        JOIN budget_cycle_table cyc ON tx.cycle_id = cyc.id
        LEFT OUTER JOIN tag_table tag ON tx.tag_id = tag.id
        LEFT OUTER JOIN folder_table folder ON tx.folder_id = folder.id"""
        )

        connection.execSQL(
            """CREATE VIEW `budget_cycle_details_view` AS SELECT bdgt.id AS id,
        bdgt.start_date AS startDate,
        bdgt.end_date as endDate,
        bdgt.budget AS budget,
        bdgt.currency_code AS currencyCode,
        IFNULL(SUM(
                CASE
                    WHEN tx.fundMovement = 'OUT' THEN tx.transactionAmount
                    WHEN tx.fundMovement = 'IN' THEN -tx.transactionAmount
                END
        ), 0) as aggregate,
        CASE
            WHEN cnfg.config_value IS NOT NULL THEN 1
            ELSE 0
        END AS active
        FROM budget_cycle_table bdgt
        LEFT OUTER JOIN config_table cnfg ON (cnfg.config_key = 'ACTIVE_CYCLE_ID' AND cnfg.config_value = bdgt.id)
        LEFT OUTER JOIN transaction_details_view tx ON (tx.cycleId = bdgt.id AND tx.currencyCode = bdgt.currency_code AND tx.excluded = 0)
        GROUP BY bdgt.id"""
        )
        logI(MIGRATION_TAG) { "Migrated database 6 -> 7" }
    }
}
