package com.example.myapplication2.agent

import com.example.myapplication2.data.Contact
import com.example.myapplication2.data.ContactRepository

/**
 * Runs one already-parsed [ToolCall] against [ContactRepository].
 * The model never touches Room. Callers (the chat client) send the tool name and arguments.
 */
class ContactAgent(private val repository: ContactRepository) {

    suspend fun execute(call: ToolCall): ToolResult {
        val name = call.name.trim()
        return try {
            when (name) {
                AgentTools.SEARCH -> search(call)
                AgentTools.ADD -> add(call)
                AgentTools.UPDATE -> update(call)
                AgentTools.DELETE -> delete(call)
                AgentTools.TOGGLE_FAVORITE -> toggleFavorite(call)
                else -> failure(name, "Unknown tool: $name. Use ${AgentTools.all.joinToString { it.name }}.")
            }
        } catch (error: Exception) {
            failure(name, error.message ?: "Tool $name failed.")
        }
    }

    private suspend fun search(call: ToolCall): ToolResult {
        val query = call.arguments["query"]?.trim() ?: ""
        val matches = repository.searchOnce(query)
        if (matches.isEmpty()) {
            val scope = if (query.isEmpty()) "contacts" else "contacts matching \"$query\""
            return success(call.name, "Found 0 $scope.")
        }
        val shown = matches.take(MAX_LISTED)
        val lines = shown.joinToString(separator = "\n") { contact -> formatContact(contact) }
        val extra = matches.size - shown.size
        val header = if (query.isEmpty()) {
            "Found ${matches.size} contacts."
        } else {
            "Found ${matches.size} contacts matching \"$query\"."
        }
        val more = if (extra > 0) "\n... and $extra more." else ""
        return success(call.name, "$header\n$lines$more")
    }

    private suspend fun add(call: ToolCall): ToolResult {
        val name = requiredText(call, "name") ?: return failure(call.name, "Name is required.")
        val phone = requiredText(call, "phone") ?: return failure(call.name, "Phone is required.")
        val email = call.arguments["email"]?.trim().orEmpty()
        val favorite = optionalBoolean(call.arguments["is_favorite"]) ?: false
        val id = repository.add(
            Contact(
                name = name,
                phone = phone,
                email = email,
                isFavorite = favorite,
            )
        )
        val star = if (favorite) ", favorite" else ""
        return success(call.name, "Added $name (id=$id, phone $phone$star).")
    }

    private suspend fun update(call: ToolCall): ToolResult {
        val id = requiredId(call) ?: return failure(call.name, "id is required and must be a positive number.")
        val existing = repository.getContact(id)
            ?: return failure(call.name, "No contact with id=$id.")

        val nameArg = call.arguments["name"]
        val phoneArg = call.arguments["phone"]
        val emailArg = call.arguments["email"]
        val favoriteArg = call.arguments["is_favorite"]
        if (nameArg == null && phoneArg == null && emailArg == null && favoriteArg == null) {
            return failure(call.name, "Nothing to update for id=$id. Send name, phone, email, or is_favorite.")
        }

        val name = if (nameArg != null) {
            nameArg.trim().takeIf { it.isNotEmpty() }
                ?: return failure(call.name, "Name cannot be empty.")
        } else {
            existing.name
        }
        val phone = if (phoneArg != null) {
            phoneArg.trim().takeIf { it.isNotEmpty() }
                ?: return failure(call.name, "Phone cannot be empty.")
        } else {
            existing.phone
        }
        val email = emailArg?.trim() ?: existing.email
        val favorite = optionalBoolean(favoriteArg) ?: existing.isFavorite

        val updated = existing.copy(
            name = name,
            phone = phone,
            email = email,
            isFavorite = favorite,
        )
        repository.save(updated)
        return success(call.name, "Updated ${updated.name} (id=${updated.id}). ${formatContact(updated)}")
    }

    private suspend fun delete(call: ToolCall): ToolResult {
        val id = requiredId(call) ?: return failure(call.name, "id is required and must be a positive number.")
        val existing = repository.getContact(id)
            ?: return failure(call.name, "No contact with id=$id.")
        repository.delete(existing)
        return success(call.name, "Deleted ${existing.name} (id=${existing.id}).")
    }

    private suspend fun toggleFavorite(call: ToolCall): ToolResult {
        val id = requiredId(call) ?: return failure(call.name, "id is required and must be a positive number.")
        val existing = repository.getContact(id)
            ?: return failure(call.name, "No contact with id=$id.")
        repository.toggleFavorite(existing)
        val nowFavorite = !existing.isFavorite
        val status = if (nowFavorite) "is now a favorite" else "is no longer a favorite"
        return success(call.name, "${existing.name} (id=${existing.id}) $status.")
    }

    private fun requiredText(call: ToolCall, key: String): String? =
        call.arguments[key]?.trim()?.takeIf { it.isNotEmpty() }

    private fun requiredId(call: ToolCall): Long? =
        call.arguments["id"]?.trim()?.toLongOrNull()?.takeIf { it > 0L }

    /**
     * Missing key means "not set" (null). A present value must be true/false, 1/0, or yes/no.
     */
    private fun optionalBoolean(raw: String?): Boolean? {
        if (raw == null) return null
        return when (raw.trim().lowercase()) {
            "true", "1", "yes" -> true
            "false", "0", "no" -> false
            else -> throw IllegalArgumentException("is_favorite must be true or false.")
        }
    }

    private fun formatContact(contact: Contact): String {
        val favorite = if (contact.isFavorite) "yes" else "no"
        val email = if (contact.email.isBlank()) "" else ", email ${contact.email}"
        return "- id=${contact.id} ${contact.name}, phone ${contact.phone}$email, favorite=$favorite"
    }

    private fun success(name: String, output: String) = ToolResult(name, output, success = true)

    private fun failure(name: String, output: String) = ToolResult(name, output, success = false)

    private companion object {
        const val MAX_LISTED = 25
    }
}
