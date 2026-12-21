package com.example.myapplication2

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapplication2.agent.ContactAgent
import com.example.myapplication2.agent.GeminiClient
import com.example.myapplication2.data.ContactDatabase
import com.example.myapplication2.data.ContactRepository
import kotlinx.coroutines.launch

class AgentActivity : AppCompatActivity() {

    private val lines = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>
    private lateinit var client: GeminiClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agent)

        val repository = ContactRepository(ContactDatabase.getInstance(this).contactDao())
        client = GeminiClient(BuildConfig.GEMINI_API_KEY, ContactAgent(repository))

        val list = findViewById<ListView>(R.id.lv_chat)
        val input = findViewById<EditText>(R.id.et_message)
        val send = findViewById<Button>(R.id.btn_send)
        findViewById<android.view.View>(R.id.btn_back)?.setOnClickListener { finish() }
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, lines)
        list.adapter = adapter

        send.setOnClickListener {
            val text = input.text.toString().trim()
            if (text.isEmpty()) return@setOnClickListener
            input.text.clear()
            append("You: $text")
            send.isEnabled = false
            lifecycleScope.launch {
                val reply = try {
                    client.send(text)
                } catch (error: Exception) {
                    error.message ?: "Request failed"
                }
                append("Assistant: $reply")
                send.isEnabled = true
            }
        }
    }

    private fun append(line: String) {
        lines.add(line)
        adapter.notifyDataSetChanged()
    }
}
