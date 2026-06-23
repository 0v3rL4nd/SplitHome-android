package com.ambieni.splithome


import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.ambieni.splithome.app.SplitHomeApplication
import com.ambieni.splithome.app.data.local.entity.UserEntity
import com.ambieni.splithome.app.viewmodel.UserViewModel
import com.ambieni.splithome.app.viewmodel.factory.SplitHomeViewModelFactory
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class MainActivity : AppCompatActivity() {

    private val viewModelFactory: SplitHomeViewModelFactory by lazy {
        val app = application as SplitHomeApplication
        SplitHomeViewModelFactory(
            app.userRepository,
            app.householdRepository,
            app.financeRepository,
            app.taskRepository,
            app.fridgeMessageRepository

        )
    }

    private val userViewModel: UserViewModel by viewModels { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNavigationView.setupWithNavController(navController)

        // LA MAGIA: Nascondi la BottomBar sul Login e Register
        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id == R.id.login_fragment || destination.id == R.id.register_fragment) {
                bottomNavigationView.visibility = View.GONE
            } else {
                bottomNavigationView.visibility = View.VISIBLE
            }
        }

        seedDatabaseOnFirstRun()
    }

    private fun seedDatabaseOnFirstRun() {
        lifecycleScope.launch(Dispatchers.IO) {
            val app = application as SplitHomeApplication
            val userDao = app.database.userDao()
            if (userDao.getUserById(1L) == null) {
                // Aggiunta la colonna password fittizia al Seeder!
                userDao.insertUser(UserEntity(username = "DaleCooper", firstName = "Dale", lastName = "Cooper", role = "ADMIN", password = "123"))
                userDao.insertUser(UserEntity(username = "HarryTruman", firstName = "Harry", lastName = "Truman", role = "USER", password = "123"))
                userDao.insertUser(UserEntity(username = "AudreyHorne", firstName = "Audrey", lastName = "Horne", role = "USER", password = "123"))
            }
        }
    }

}