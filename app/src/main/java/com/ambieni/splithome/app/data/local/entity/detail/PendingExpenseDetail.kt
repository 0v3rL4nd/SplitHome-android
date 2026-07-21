package com.ambieni.splithome.app.data.local.entity.detail

/**
 * Voce di spesa PENDENTE: creata nella schermata Spese senza prezzo.
 * Appare nel Bilancio dove l'utente può completarla inserendo l'importo reale.
 */
data class PendingExpenseDetail(
    val itemId: Long,
    val itemName: String,
    val dateTimestamp: Long,
    val creatorUsername: String,
    val creatorFirstName: String,
    val creatorLastName: String,
    val participantNames: String?  // es. "Harry Truman, Audrey Horne"
) {
    val creatorFullName: String get() = "$creatorFirstName $creatorLastName"
    val participantsDisplay: String get() = participantNames ?: "Solo tu"
}
