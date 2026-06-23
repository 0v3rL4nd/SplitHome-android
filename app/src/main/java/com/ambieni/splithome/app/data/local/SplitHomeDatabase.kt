package com.ambieni.splithome.app.data.local


import android.content.Context
import androidx.room.RoomDatabase
import androidx.room.*
import com.ambieni.splithome.app.data.local.entity.*
import com.ambieni.splithome.app.data.local.dao.*


// L'annotazione @Database è obbligatoria. Qui elenchiamo TUTTE le nostre tabelle.
@Database(
    entities = [
        UserEntity::class,
        TaskEntity::class,
        ItemEntity::class,
        DebtEntity::class,
        FridgeMessageEntity::class,
        UserHouseholdCrossRef::class,
        HouseholdEntity::class
               ],
    version = 4, // La versione del DB. Si alza se in futuro aggiungerai nuove colonne.
    exportSchema = false
)
abstract class SplitHomeDatabase : RoomDatabase() {

    // Colleghiamo i DAO al database. Room scriverà automaticamente il codice dietro le quinte per noi!
    abstract fun userDao(): UserDao
    abstract fun taskDao(): TaskDao
    abstract fun itemDao(): ItemDao
    abstract fun debtDao(): DebtDao
    abstract fun fridgeMessageDao(): FridgeMessageDao
    abstract fun householdDao(): HouseholdDao

    // Companion Object (Equivalente ai metodi e variabili 'static' in Java)
    companion object {
        // @Volatile assicura che il valore di INSTANCE sia sempre aggiornato per tutti i thread
        @Volatile
        private var INSTANCE: SplitHomeDatabase? = null

        // Questa funzione implementa il pattern SINGLETON
        fun getDatabase(context: Context): SplitHomeDatabase {
            // Se l'istanza esiste già, la restituisce. Altrimenti, crea il database.
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SplitHomeDatabase::class.java,
                    "splithome_database" // Il nome del file fisico che verrà salvato sul telefono
                )
                    // Durante lo sviluppo è normale cambiare spesso le tabelle.
                    // Questo comando dice ad Android: "Se cambio una colonna, cancella il vecchio DB e ricrealo da zero"
                    // (Da rimuovere o gestire diversamente quando l'app andrà in produzione sul Play Store)
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}