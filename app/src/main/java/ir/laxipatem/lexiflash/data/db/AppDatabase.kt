package ir.laxipatem.lexiflash.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Local store for every deck, card, review and quiz result.
 *
 * Version 2 adds nullable topic metadata to cards. Version 3 tags quiz results
 * as final exams or practice. Migrations preserve all existing decks and study
 * history; old quiz results remain practice and can never unlock a course level.
 */
@Database(
    entities = [
        DeckEntity::class,
        CardEntity::class,
        CardStateEntity::class,
        ReviewLogEntity::class,
        QuizResultEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun deckDao(): DeckDao

    abstract fun reviewDao(): ReviewDao

    abstract fun quizDao(): QuizDao

    companion object {
        const val DATABASE_NAME = "lexiflash.db"

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE cards ADD COLUMN topicId TEXT")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE quiz_results ADD COLUMN isFinalExam INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun build(context: Context, inMemory: Boolean = false): AppDatabase {
            val builder = if (inMemory) {
                Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            } else {
                Room.databaseBuilder(context, AppDatabase::class.java, DATABASE_NAME)
            }
            return builder
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .allowMainThreadQueries()
                .fallbackToDestructiveMigrationOnDowngrade()
                .build()
        }
    }
}
