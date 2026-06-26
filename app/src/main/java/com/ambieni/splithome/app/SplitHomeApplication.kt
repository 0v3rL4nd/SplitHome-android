package com.ambieni.splithome.app

import android.app.Application
import com.ambieni.splithome.app.data.local.SplitHomeDatabase
import com.ambieni.splithome.app.data.repository.FinanceRepository
import com.ambieni.splithome.app.data.repository.FridgeMessageRepository
import com.ambieni.splithome.app.data.repository.HouseholdRepository
import com.ambieni.splithome.app.data.repository.TaskRepository
import com.ambieni.splithome.app.data.repository.UserRepository
import com.ambieni.splithome.app.session.SessionManager

class SplitHomeApplication : Application() {

    val database by lazy { SplitHomeDatabase.getDatabase(this) }

    val sessionManager by lazy { SessionManager(this) }

    val userRepository by lazy { UserRepository(database.userDao()) }
    val householdRepository by lazy { HouseholdRepository(database.householdDao()) }
    val taskRepository by lazy { TaskRepository(database.taskDao()) }
    val fridgeMessageRepository by lazy { FridgeMessageRepository(database.fridgeMessageDao()) }
    val financeRepository by lazy { FinanceRepository(database.financeDao()) }
}
