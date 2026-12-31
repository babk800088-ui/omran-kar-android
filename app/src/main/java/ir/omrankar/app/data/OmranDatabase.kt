package ir.omrankar.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [ProjectEntity::class, CalculationEntity::class, WorkItemEntity::class, WorkMeasurementEntity::class, DailyReportEntity::class, QualityCheckEntity::class], version = 5, exportSchema = true)
abstract class OmranDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun calculationDao(): CalculationDao
    abstract fun workItemDao(): WorkItemDao
    abstract fun workMeasurementDao(): WorkMeasurementDao
    abstract fun dailyReportDao(): DailyReportDao
    abstract fun qualityCheckDao(): QualityCheckDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS calculations (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        projectId INTEGER,
                        title TEXT NOT NULL,
                        formula TEXT NOT NULL,
                        resultValue REAL NOT NULL,
                        unit TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                """.trimIndent())
            }
        }


        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS work_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        projectId INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        unit TEXT NOT NULL,
                        estimatedQuantity REAL NOT NULL,
                        executedQuantity REAL NOT NULL,
                        unitPrice REAL NOT NULL,
                        notes TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_work_items_projectId ON work_items(projectId)")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE work_items ADD COLUMN sectionName TEXT NOT NULL DEFAULT 'سایر'")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS work_measurements (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        workItemId INTEGER NOT NULL,
                        description TEXT NOT NULL,
                        method TEXT NOT NULL,
                        length REAL NOT NULL,
                        width REAL NOT NULL,
                        height REAL NOT NULL,
                        count REAL NOT NULL,
                        quantity REAL NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_work_measurements_workItemId ON work_measurements(workItemId)")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS daily_reports (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        projectId INTEGER NOT NULL,
                        reportDate TEXT NOT NULL,
                        workforce TEXT NOT NULL,
                        equipment TEXT NOT NULL,
                        weather TEXT NOT NULL,
                        activities TEXT NOT NULL,
                        obstacles TEXT NOT NULL,
                        photoUris TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_daily_reports_projectId ON daily_reports(projectId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_daily_reports_createdAt ON daily_reports(createdAt)")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS quality_checks (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        projectId INTEGER NOT NULL,
                        category TEXT NOT NULL,
                        itemKey TEXT NOT NULL,
                        isApproved INTEGER NOT NULL,
                        note TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_quality_checks_projectId_category_itemKey ON quality_checks(projectId, category, itemKey)")
            }
        }

        @Volatile private var INSTANCE: OmranDatabase? = null

        fun get(context: Context): OmranDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    OmranDatabase::class.java,
                    "omran_kar.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5).build().also { INSTANCE = it }
            }
    }
}
