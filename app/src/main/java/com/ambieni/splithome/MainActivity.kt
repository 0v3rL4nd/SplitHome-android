package com.ambieni.splithome

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.ambieni.splithome.app.SplitHomeApplication
import com.ambieni.splithome.app.data.local.entity.DebtEntity
import com.ambieni.splithome.app.data.local.entity.FridgeMessageEntity
import com.ambieni.splithome.app.data.local.entity.HouseholdEntity
import com.ambieni.splithome.app.data.local.entity.ItemEntity
import com.ambieni.splithome.app.data.local.entity.TaskEntity
import com.ambieni.splithome.app.data.local.entity.UserEntity
import com.ambieni.splithome.app.data.local.entity.UserHouseholdCrossRef
import com.ambieni.splithome.app.viewmodel.FinanceViewModel
import com.ambieni.splithome.app.viewmodel.FridgeMessageViewModel
import com.ambieni.splithome.app.viewmodel.TaskViewModel
import com.ambieni.splithome.app.viewmodel.UserViewModel
import com.ambieni.splithome.app.viewmodel.factory.SplitHomeViewModelFactory
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    // -----------------------------------------------------------------------
    // Unica factory + ViewModel condivisi con tutti i fragment
    // -----------------------------------------------------------------------
    val viewModelFactory: SplitHomeViewModelFactory by lazy {
        val app = application as SplitHomeApplication
        SplitHomeViewModelFactory(
            app.userRepository, app.householdRepository,
            app.financeRepository, app.taskRepository, app.fridgeMessageRepository
        )
    }

    val userViewModel: UserViewModel by viewModels { viewModelFactory }
    val taskViewModel: TaskViewModel by viewModels { viewModelFactory }
    val financeViewModel: FinanceViewModel by viewModels { viewModelFactory }
    val fridgeViewModel: FridgeMessageViewModel by viewModels { viewModelFactory }

    private lateinit var navController: NavController

    private val authScreens = setOf(
        R.id.login_fragment,
        R.id.register_fragment,
        R.id.my_households_fragment
    )

    // Launcher per il permesso notifiche (Android 13+)
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* silenzioso: l'app funziona anche senza */  }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as SplitHomeApplication
        val session = app.sessionManager

        if (session.isLoggedIn) {
            userViewModel.restoreSession(session.loggedUserId, session.activeHouseholdId)
        }

        setContentView(R.layout.activity_main)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        setStartDestination(navController, session.isLoggedIn, session.hasHousehold)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            val isAuth = destination.id == R.id.login_fragment || destination.id == R.id.register_fragment
            
            // La Toolbar deve essere invisibile solo in login e register
            toolbar.visibility = if (isAuth) View.GONE else View.VISIBLE
            
            // Lo spinner e la bottom nav dipendono dal login e dalla schermata
            val isSetupPreLogin = destination.id == R.id.household_setup_fragment && !session.isLoggedIn
            val isMyHouseholds = destination.id == R.id.my_households_fragment
            
            val hideSpinner = isAuth || isSetupPreLogin || isMyHouseholds || !session.isLoggedIn
            findViewById<View>(R.id.layout_household_selector).visibility = 
                if (hideSpinner) View.GONE else View.VISIBLE
            
            bottomNav.visibility = if (isAuth || isSetupPreLogin || isMyHouseholds) View.GONE else View.VISIBLE
        }

        setupHouseholdSpinner(session)
        requestNotificationPermission()

        // Osserva il ruolo admin di sistema per mostrare il pannello segreto
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                userViewModel.isSystemAdmin.collect { invalidateOptionsMenu() }
            }
        }

        lifecycleScope.launch(Dispatchers.IO) { seedDatabaseOnFirstRun() }
    }

    // -----------------------------------------------------------------------
    // Toolbar menu (Profilo + Logout)
    // -----------------------------------------------------------------------
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.toolbar_menu, menu)
        
        val app = application as SplitHomeApplication
        val session = app.sessionManager

        // Mostra l'icona "Cambia casa" solo se l'utente è loggato
        val switchHouseItem = menu.findItem(R.id.action_switch_house)
        switchHouseItem?.isVisible = session.isLoggedIn
        
        // Mostra il pannello admin solo se l'utente ha il ruolo SYSTEM_ADMIN
        val adminItem = menu.findItem(R.id.action_admin_panel)
        adminItem?.isVisible = userViewModel.isSystemAdmin.value
        
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_switch_house -> {
                navController.navigate(R.id.my_households_fragment)
                true
            }
            R.id.action_profile -> {
                navController.navigate(R.id.profile_fragment)
                true
            }
            R.id.action_admin_panel -> {
                navController.navigate(R.id.system_admin_fragment)
                true
            }
            R.id.action_logout -> {
                val session = (application as SplitHomeApplication).sessionManager
                userViewModel.logout()
                session.logout()
                navController.navigate(
                    R.id.login_fragment,
                    null,
                    NavOptions.Builder()
                        .setPopUpTo(R.id.nav_graph, inclusive = true)
                        .build()
                )
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    // -----------------------------------------------------------------------
    // Spinner case
    // -----------------------------------------------------------------------
    private fun setupHouseholdSpinner(session: com.ambieni.splithome.app.session.SessionManager) {
        val spinner = findViewById<Spinner>(R.id.spinner_household)

        val adapter = ArrayAdapter<String>(
            this, R.layout.spinner_toolbar_item, mutableListOf()
        ).also { it.setDropDownViewResource(R.layout.spinner_toolbar_dropdown_item) }
        spinner.adapter = adapter

        var isProgrammaticSelection = false

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Osserva i cambiamenti alla lista delle case
                launch {
                    userViewModel.householdsForUser.collect { households ->
                        isProgrammaticSelection = true
                        adapter.clear()
                        if (households.isEmpty()) {
                            adapter.add("Nessuna casa")
                            spinner.isEnabled = false
                        } else {
                            households.forEach { adapter.add(it.name) }
                            spinner.isEnabled = true
                            
                            // Aggiorna la selezione basata sull'ID attivo corrente
                            val activeId = userViewModel.activeHouseholdId.value
                            val activeIndex = households.indexOfFirst { it.id == activeId }
                            if (activeIndex >= 0) {
                                spinner.setSelection(activeIndex, false)
                            }
                        }
                        isProgrammaticSelection = false
                    }
                }

                // Osserva i cambiamenti all'ID attivo (es. cambiati da un fragment)
                launch {
                    userViewModel.activeHouseholdId.collect { activeId ->
                        if (activeId == null) return@collect
                        val households = userViewModel.householdsForUser.value
                        val activeIndex = households.indexOfFirst { it.id == activeId }
                        if (activeIndex >= 0 && spinner.selectedItemPosition != activeIndex) {
                            isProgrammaticSelection = true
                            spinner.setSelection(activeIndex, false)
                            isProgrammaticSelection = false
                        }
                    }
                }
            }
        }

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                if (isProgrammaticSelection) return
                val households = userViewModel.householdsForUser.value
                if (position < households.size) {
                    val selected = households[position]
                    userViewModel.switchHousehold(selected.id)
                    session.activeHouseholdId = selected.id
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>) = Unit
        }
    }

    // -----------------------------------------------------------------------
    // Permesso notifiche Android 13+
    // -----------------------------------------------------------------------
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // -----------------------------------------------------------------------
    // Navigazione esterna (chiamata dai fragment)
    // -----------------------------------------------------------------------
    fun onHouseholdChanged(householdId: Long) {
        val session = (application as SplitHomeApplication).sessionManager
        userViewModel.switchHousehold(householdId)
        session.activeHouseholdId = householdId
    }

    // -----------------------------------------------------------------------
    // startDestination dinamico
    // -----------------------------------------------------------------------
    private fun setStartDestination(
        navController: NavController,
        isLoggedIn: Boolean,
        hasHousehold: Boolean
    ) {
        val graph = navController.navInflater.inflate(R.navigation.nav_graph)
        graph.setStartDestination(
            when {
                !isLoggedIn   -> R.id.login_fragment
                // Sia che abbia una casa o no, mostriamo sempre la lista case dopo login
                else          -> R.id.my_households_fragment
            }
        )
        navController.setGraph(graph, null)
    }

    // -----------------------------------------------------------------------
    // Seeder dati di esempio
    // -----------------------------------------------------------------------
    private suspend fun seedDatabaseOnFirstRun() {
        val app = application as SplitHomeApplication
        val db = app.database
        val userDao = db.userDao()
        if (userDao.getUserById(1L) != null) return

        val householdDao = db.householdDao()
        val taskDao      = db.taskDao()
        val messageDao   = db.fridgeMessageDao()
        val financeDao   = db.financeDao()

        // 1. UTENTI (SISTEMA)
        // Dale è l'admin supremo del sistema
        val coopId   = userDao.insertUser(UserEntity(username = "DaleCooper",  firstName = "Dale",   lastName = "Cooper",  role = "SYSTEM_ADMIN", password = "123"))
        // Altri utenti normali
        val trumanId = userDao.insertUser(UserEntity(username = "HarryTruman", firstName = "Harry",  lastName = "Truman",  role = "USER",  password = "123"))
        val audreyId = userDao.insertUser(UserEntity(username = "AudreyHorne", firstName = "Audrey", lastName = "Horne",   role = "USER",  password = "123"))
        val shellyId = userDao.insertUser(UserEntity(username = "ShellyJohnson", firstName = "Shelly", lastName = "Johnson", role = "USER", password = "123"))

        // 2. CASE
        val lodgeId = householdDao.insertHousehold(HouseholdEntity(name = "Twin Peaks Lodge", inviteCode = "COFFEE"))
        val dinerId = householdDao.insertHousehold(HouseholdEntity(name = "Double R Diner",   inviteCode = "PIE"))

        // 3. RUOLI NELLE CASE
        // Nella Lodge: Dale e Harry sono capi (HEAD), Audrey è membro
        householdDao.insertUserHouseholdCrossRef(UserHouseholdCrossRef(coopId,   lodgeId, "HEAD"))
        householdDao.insertUserHouseholdCrossRef(UserHouseholdCrossRef(trumanId, lodgeId, "HEAD"))
        householdDao.insertUserHouseholdCrossRef(UserHouseholdCrossRef(audreyId, lodgeId, "MEMBER"))

        // Nel Diner: Shelly è il capo, Dale è un membro (va lì solo a mangiare)
        householdDao.insertUserHouseholdCrossRef(UserHouseholdCrossRef(shellyId, dinerId, "HEAD"))
        householdDao.insertUserHouseholdCrossRef(UserHouseholdCrossRef(coopId,   dinerId, "MEMBER"))

        // 4. FACCENDE (Lodge)
        // Attive
        taskDao.insertTask(TaskEntity(householdId = lodgeId, title = "Fare il caffè",      description = "Un caffè dannatamente buono!", assignedUserId = coopId,   addedByUserId = trumanId))
        taskDao.insertTask(TaskEntity(householdId = lodgeId, title = "Indagare sul gufo",   description = "I gufi non sono quello che sembrano", assignedUserId = trumanId, addedByUserId = coopId))
        // Completate (con risolutore diverso dall'assegnatario per testare la nuova logica)
        taskDao.insertTask(TaskEntity(
            householdId = lodgeId,
            title = "Comprare ciambelle",
            description = "Almeno due dozzine",
            isCompleted = true,
            completionDateTimestamp = System.currentTimeMillis() - 86400000,
            assignedUserId = trumanId,
            addedByUserId = coopId,
            completedByUserId = audreyId // Audrey le ha prese per loro
        ))

        // 5. BACHECA (Lodge)
        messageDao.insertMessage(FridgeMessageEntity(householdId = lodgeId, authorId = coopId,   content = "Ho trovato un'altra traccia vicino alla grotta..."))
        messageDao.insertMessage(FridgeMessageEntity(householdId = lodgeId, authorId = audreyId, content = "C'è qualcuno per un ballo stasera?"))
        messageDao.insertMessage(FridgeMessageEntity(householdId = lodgeId, authorId = trumanId, content = "Dale, passa in centrale appena puoi."))

        // 6. SPESE E BILANCIO (Lodge)
        // Voce PENDENTE (già creata in lista, da completare nel Bilancio)
        val pendId = financeDao.insertItem(ItemEntity(
            householdId = lodgeId,
            name = "Detersivo per pavimenti",
            description = "Quello profumato al pino",
            price = 0.0,
            isPurchased = false,
            isCompleted = false,
            boughtByUserId = audreyId
        ))
        // Creiamo i debiti segnaposto per la voce pendente (divisa tra tutti e 3)
        financeDao.insertDebts(listOf(
            DebtEntity(householdId = lodgeId, itemId = pendId, debtorUserId = coopId,   amountOwed = 0.0),
            DebtEntity(householdId = lodgeId, itemId = pendId, debtorUserId = trumanId, amountOwed = 0.0),
            DebtEntity(householdId = lodgeId, itemId = pendId, debtorUserId = audreyId, amountOwed = 0.0)
        ))

        // Voce COMPLETATA (Storico)
        val completedId = financeDao.insertItem(ItemEntity(
            householdId    = lodgeId,
            name           = "Cena al RR Diner",
            description    = "Torta di ciliegie per tutti",
            price          = 30.0,
            isPurchased    = true,
            isCompleted    = true,
            receiptNote    = "Scontrino fiscale #42",
            boughtByUserId = coopId
        ))
        // Harry e Audrey devono 10€ a Dale (30€ / 3 persone)
        financeDao.insertDebts(listOf(
            DebtEntity(householdId = lodgeId, itemId = completedId, debtorUserId = trumanId, amountOwed = 10.0),
            DebtEntity(householdId = lodgeId, itemId = completedId, debtorUserId = audreyId, amountOwed = 10.0)
        ))

        // Voce COMPLETATA per CONTO TERZI (Dale ha pagato solo per Audrey)
        val thirdPartyId = financeDao.insertItem(ItemEntity(
            householdId = lodgeId,
            name = "Registratore a nastro",
            description = "Per Diane",
            price = 50.0,
            isPurchased = true,
            isCompleted = true,
            boughtByUserId = coopId
        ))
        financeDao.insertDebts(listOf(
            DebtEntity(householdId = lodgeId, itemId = thirdPartyId, debtorUserId = audreyId, amountOwed = 50.0)
        ))
    }
}
