package com.example.firstcloudtodo

import android.app.Dialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val todos = mutableListOf<Todo>()
    private lateinit var adapter: TodoAdapter
    private lateinit var userId: String
    private var todoAddCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val username = intent.getStringExtra("username") ?: "friend"
        userId = intent.getStringExtra("userId") ?: ""
        findViewById<TextView>(R.id.tvGreeting).text = "Hello, $username!"

        adapter = TodoAdapter(
            todos,
            onToggle = { todo -> toggleTodo(todo) },
            onDelete = { todo -> deleteTodo(todo) },
            onCopy   = { todo -> copyTodo(todo) }
        )

        val rv = findViewById<RecyclerView>(R.id.rvTodos)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        loadTodos()

        findViewById<Button>(R.id.btnAddTodo).setOnClickListener {
            val input = findViewById<EditText>(R.id.etTodoInput)
            val text = input.text.toString().trim()
            if (text.isEmpty()) return@setOnClickListener
            addTodo(text)
            input.setText("")
        }
    }

    private fun loadTodos() {
        db.collection("users").document(userId)
            .collection("todos")
            .get()
            .addOnSuccessListener { result ->
                todos.clear()
                for (doc in result) {
                    todos.add(
                        Todo(
                            id = doc.id,
                            text = doc.getString("text") ?: "",
                            completed = doc.getBoolean("completed") ?: false
                        )
                    )
                }
                adapter.notifyDataSetChanged()
            }
    }

    private fun addTodo(text: String) {
        val data = hashMapOf("text" to text, "completed" to false)
        db.collection("users").document(userId)
            .collection("todos")
            .add(data)
            .addOnSuccessListener { ref ->
                val newTodo = Todo(id = ref.id, text = text, completed = false)
                todos.add(newTodo)
                adapter.notifyItemInserted(todos.size - 1)

                todoAddCount++
                if (todoAddCount % 3 == 0) fetchRandomQuote()
            }
    }

    private fun toggleTodo(todo: Todo) {
        val newCompleted = !todo.completed
        db.collection("users").document(userId)
            .collection("todos").document(todo.id)
            .update("completed", newCompleted)
            .addOnSuccessListener {
                val index = todos.indexOfFirst { it.id == todo.id }
                if (index != -1) {
                    todos[index] = todo.copy(completed = newCompleted)
                    adapter.notifyItemChanged(index)
                }
            }
    }

    private fun deleteTodo(todo: Todo) {
        db.collection("users").document(userId)
            .collection("todos").document(todo.id)
            .delete()
            .addOnSuccessListener {
                val index = todos.indexOfFirst { it.id == todo.id }
                if (index != -1) {
                    todos.removeAt(index)
                    adapter.notifyItemRemoved(index)
                }
            }
    }

    private fun copyTodo(todo: Todo) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("todo", todo.text))
        Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_SHORT).show()
    }

    private fun fetchRandomQuote() {
        db.collection("quotes")
            .get()
            .addOnSuccessListener { result ->
                if (result.isEmpty) return@addOnSuccessListener
                val quote = result.documents.random().getString("text") ?: return@addOnSuccessListener
                showQuoteDialog(quote)
            }
    }

    private fun showQuoteDialog(quote: String) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_quote)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCanceledOnTouchOutside(true)

        dialog.findViewById<TextView>(R.id.tvQuoteText).text = quote
        dialog.findViewById<Button>(R.id.btnCloseQuote).visibility = android.view.View.GONE

        dialog.show()
    }
}
