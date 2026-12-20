package com.example.myapplication2.agent

import com.example.myapplication2.data.Contact
import com.example.myapplication2.data.ContactDao
import com.example.myapplication2.data.ContactRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.check
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class ContactAgentTest {

    private val dao = mock<ContactDao>()
    private val repository = ContactRepository(dao)
    private val agent = ContactAgent(repository)

    @Test
    fun searchContactsReturnsFormattedResults() = runTest {
        val contact = Contact(id = 1L, name = "Sara Ahmed", phone = "01001234567", email = "sara@example.com", isFavorite = true)
        whenever(dao.searchContacts("Sara")).thenReturn(listOf(contact))

        val call = ToolCall(AgentTools.SEARCH, mapOf("query" to "Sara"))
        val result = agent.execute(call)

        assertTrue(result.success)
        assertTrue(result.output.contains("Sara Ahmed"))
        verify(dao).searchContacts("Sara")
    }

    @Test
    fun addContactDelegatesToRepository() = runTest {
        whenever(dao.insert(any())).thenReturn(10L)

        val args = mapOf(
            "name" to "Omar Ali",
            "phone" to "01112223333",
            "email" to "omar@example.com",
            "is_favorite" to "true"
        )
        val call = ToolCall(AgentTools.ADD, args)
        val result = agent.execute(call)

        assertTrue(result.success)
        assertTrue(result.output.contains("Added Omar Ali"))
        verify(dao).insert(check {
            assertEquals("Omar Ali", it.name)
            assertEquals("01112223333", it.phone)
            assertEquals("omar@example.com", it.email)
            assertEquals(true, it.isFavorite)
        })
    }

    @Test
    fun updateContactModifiesFields() = runTest {
        val existing = Contact(id = 5L, name = "Old Name", phone = "01000000000", isFavorite = false)
        whenever(dao.getById(5L)).thenReturn(existing)

        val args = mapOf("id" to "5", "name" to "New Name")
        val call = ToolCall(AgentTools.UPDATE, args)
        val result = agent.execute(call)

        assertTrue(result.success)
        assertTrue(result.output.contains("Updated New Name"))
        verify(dao).update(check {
            assertEquals(5L, it.id)
            assertEquals("New Name", it.name)
            assertEquals("01000000000", it.phone)
        })
    }

    @Test
    fun deleteContactRemovesFromRepository() = runTest {
        val existing = Contact(id = 3L, name = "To Delete", phone = "01234567890")
        whenever(dao.getById(3L)).thenReturn(existing)

        val call = ToolCall(AgentTools.DELETE, mapOf("id" to "3"))
        val result = agent.execute(call)

        assertTrue(result.success)
        assertTrue(result.output.contains("Deleted To Delete"))
        verify(dao).delete(existing)
    }

    @Test
    fun toggleFavoriteFlipsFavoriteState() = runTest {
        val existing = Contact(id = 2L, name = "Favorite Contact", phone = "01122334455", isFavorite = false)
        whenever(dao.getById(2L)).thenReturn(existing)

        val call = ToolCall(AgentTools.TOGGLE_FAVORITE, mapOf("id" to "2"))
        val result = agent.execute(call)

        assertTrue(result.success)
        assertTrue(result.output.contains("is now a favorite"))
        verify(dao).update(check {
            assertEquals(true, it.isFavorite)
            assertEquals(2L, it.id)
        })
    }
}
