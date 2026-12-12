package com.example.myapplication2.agent

/**
 * One turn in the agent conversation.
 * [role] is "user", "model", or "tool". Tool turns carry [toolCall] or [toolResult].
 */
data class AgentMessage(
    val role: String,
    val text: String,
    val toolCall: ToolCall? = null,
    val toolResult: ToolResult? = null,
)

/**
 * A tool the model has already chosen. [arguments] are parsed values as strings
 * (ids as decimal text, booleans as "true" or "false"). This layer does not call the network.
 */
data class ToolCall(
    val name: String,
    val arguments: Map<String, String> = emptyMap(),
)

/** What [ContactAgent] returns after running one [ToolCall] against Room. */
data class ToolResult(
    val name: String,
    val output: String,
    val success: Boolean,
)
