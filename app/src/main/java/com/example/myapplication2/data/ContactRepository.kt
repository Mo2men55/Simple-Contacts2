package com.example.myapplication2.data

import kotlinx.coroutines.flow.Flow

class ContactRepository(private val dao: ContactDao) {

    fun searchContacts(query: String): Flow<List<Contact>> = dao.search(query.trim())

    /** One-shot search for callers that are not collecting a [Flow], such as the agent. */
    suspend fun searchOnce(query: String): List<Contact> = dao.searchContacts(query.trim())

    fun observeContact(id: Long): Flow<Contact?> = dao.observeById(id)

    suspend fun getContact(id: Long): Contact? = dao.getById(id)

    /** Inserts a new contact and returns the Room row id. */
    suspend fun add(contact: Contact): Long = dao.insert(contact)

    suspend fun save(contact: Contact) {
        if (contact.id == 0L) dao.insert(contact) else dao.update(contact)
    }

    suspend fun toggleFavorite(contact: Contact) =
        dao.update(contact.copy(isFavorite = !contact.isFavorite))

    suspend fun delete(contact: Contact) = dao.delete(contact)
}
