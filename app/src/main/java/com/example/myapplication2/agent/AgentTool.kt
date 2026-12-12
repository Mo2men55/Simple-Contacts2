package com.example.myapplication2.agent

/**
 * One parameter on a Gemini function declaration.
 * [type] is an OpenAPI type: STRING, INTEGER, or BOOLEAN.
 */
data class AgentToolParameter(
    val name: String,
    val type: String,
    val description: String,
    val required: Boolean,
)

/** A tool the model is allowed to call. Execution lives in [ContactAgent]. */
data class AgentTool(
    val name: String,
    val description: String,
    val parameters: List<AgentToolParameter>,
)

object AgentTools {
    const val SEARCH = "search_contacts"
    const val ADD = "add_contact"
    const val UPDATE = "update_contact"
    const val DELETE = "delete_contact"
    const val TOGGLE_FAVORITE = "toggle_favorite"

    val all: List<AgentTool> = listOf(
        AgentTool(
            name = SEARCH,
            description = "Find contacts whose name or phone contains the query. An empty query returns every contact.",
            parameters = listOf(
                AgentToolParameter(
                    name = "query",
                    type = "STRING",
                    description = "Name or phone fragment to search for. Use an empty string to list all contacts.",
                    required = true,
                ),
            ),
        ),
        AgentTool(
            name = ADD,
            description = "Create a contact. Name and phone are required.",
            parameters = listOf(
                AgentToolParameter("name", "STRING", "Contact display name.", required = true),
                AgentToolParameter("phone", "STRING", "Phone number.", required = true),
                AgentToolParameter("email", "STRING", "Email address. Optional.", required = false),
                AgentToolParameter(
                    "is_favorite",
                    "BOOLEAN",
                    "Whether the new contact is a favorite. Defaults to false.",
                    required = false,
                ),
            ),
        ),
        AgentTool(
            name = UPDATE,
            description = "Change fields on an existing contact. Only fields you send are changed.",
            parameters = listOf(
                AgentToolParameter("id", "INTEGER", "Id from search_contacts.", required = true),
                AgentToolParameter("name", "STRING", "New name.", required = false),
                AgentToolParameter("phone", "STRING", "New phone number.", required = false),
                AgentToolParameter("email", "STRING", "New email. Send an empty string to clear it.", required = false),
                AgentToolParameter("is_favorite", "BOOLEAN", "New favorite flag.", required = false),
            ),
        ),
        AgentTool(
            name = DELETE,
            description = "Delete a contact by id.",
            parameters = listOf(
                AgentToolParameter("id", "INTEGER", "Id of the contact to delete.", required = true),
            ),
        ),
        AgentTool(
            name = TOGGLE_FAVORITE,
            description = "Flip the favorite flag on a contact.",
            parameters = listOf(
                AgentToolParameter("id", "INTEGER", "Id of the contact to favorite or unfavorite.", required = true),
            ),
        ),
    )

    fun find(name: String): AgentTool? = all.find { it.name == name }

    /** JSON array of Gemini function declarations, ready to drop into a tools request. */
    fun declarationsJson(): String = all.joinToString(prefix = "[", postfix = "]") { it.toDeclarationJson() }
}

fun AgentTool.toDeclarationJson(): String {
    val properties = parameters.joinToString(prefix = "{", postfix = "}") { param ->
        "${jsonString(param.name)}:{\"type\":${jsonString(param.type)},\"description\":${jsonString(param.description)}}"
    }
    val required = parameters.filter { it.required }
        .joinToString(prefix = "[", postfix = "]") { jsonString(it.name) }
    return buildString {
        append("{\"name\":${jsonString(name)},")
        append("\"description\":${jsonString(description)},")
        append("\"parameters\":{\"type\":\"OBJECT\",\"properties\":$properties,\"required\":$required}}")
    }
}

private fun jsonString(value: String): String = buildString {
    append('"')
    value.forEach { ch ->
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            else -> append(ch)
        }
    }
    append('"')
}
