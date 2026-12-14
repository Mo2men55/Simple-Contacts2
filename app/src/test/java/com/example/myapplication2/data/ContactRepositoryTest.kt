package com.example.myapplication2.data

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.check
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class ContactRepositoryTest {
    private val dao = mock<ContactDao>()
    private val repository = ContactRepository(dao)

    @Test
    fun saveWithNoIdInserts() = runTest {
        whenever(dao.insert(any())).thenReturn(4L)
        repository.save(Contact(name = "Sara", phone = "0100"))
        verify(dao).insert(any())
    }

    @Test
    fun saveWithIdUpdates() = runTest {
        val existing = Contact(id = 4, name = "Sara", phone = "0100")
        repository.save(existing)
        verify(dao).update(existing)
    }

    @Test
    fun addReturnsRowId() = runTest {
        whenever(dao.insert(any())).thenReturn(9L)
        val id = repository.add(Contact(name = "Omar", phone = "0111"))
        assertEquals(9L, id)
    }

    @Test
    fun toggleFavoriteFlipsFlag() = runTest {
        val contact = Contact(id = 2, name = "Ada", phone = "0100", isFavorite = false)
        repository.toggleFavorite(contact)
        verify(dao).update(check { updated ->
            assertEquals(true, updated.isFavorite)
            assertEquals(2L, updated.id)
        })
    }

    @Test
    fun deleteCallsDao() = runTest {
        val contact = Contact(id = 2, name = "Ada", phone = "0100")
        repository.delete(contact)
        verify(dao).delete(contact)
    }

    @Test
    fun searchOnceReturnsDaoRows() = runTest {
        val row = Contact(id = 1, name = "Sara", phone = "0100")
        whenever(dao.searchContacts("Sa")).thenReturn(listOf(row))
        assertEquals(listOf(row), repository.searchOnce("Sa"))
    }
}
