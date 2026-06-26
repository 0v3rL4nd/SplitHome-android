package com.ambieni.splithome.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ambieni.splithome.app.data.local.dao.*
import com.ambieni.splithome.app.data.local.entity.*

@Database(
    entities = [
        UserEntity::class,
        HouseholdEntity::class,
        UserHouseholdCrossRef::class,
        TaskEntity::class,
        FridgeMessageEntity::class,
        ItemEntity::class,
        DebtEntity::class
    ],
    version = 5, // v5: aggiunta completedByUserId a TaskEntity
    exportSchema = false
)
abstract class SplitHomeDatabase : RoomDatabase() {

    // Esposizione dei DAO al resto dell'applicazione
    abstract fun userDao(): UserDao
    abstract fun householdDao(): HouseholdDao
    abstract fun taskDao(): TaskDao
    abstract fun fridgeMessageDao(): FridgeMessageDao
    abstract fun financeDao(): FinanceDao

    companion object {
        @Volatile
        private var INSTANCE: SplitHomeDatabase? = null

        fun getDatabase(context: Context): SplitHomeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SplitHomeDatabase::class.java,
                    "splithome_database"
                )
                    // Fondamentale in fase di sviluppo: se cambiamo le tabelle e alziamo
                    // la versione, Room distrugge il vecchio DB e lo ricrea pulito senza crashare.
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}