package com.ambieni.splithome.app


import android.app.Application
import com.ambieni.splithome.app.data.local.SplitHomeDatabase
import com.ambieni.splithome.app.data.repository.*


class SplitHomeApplication : Application() {

    // Il Database viene istanziato solo quando serve la prima volta
    val database by lazy { SplitHomeDatabase.getDatabase(this) }

    // I nostri 5 Repository aggiornati
    val userRepository by lazy { UserRepository(database.userDao()) }
    val householdRepository by lazy { HouseholdRepository(database.householdDao()) } // <-- NUOVO!
    val financeRepository by lazy { FinanceRepository(database.debtDao(), database.itemDao()) }
    val taskRepository by lazy { TaskRepository(database.taskDao()) }
    val fridgeMessageRepository by lazy { FridgeMessageRepository(database.fridgeMessageDao()) }
}