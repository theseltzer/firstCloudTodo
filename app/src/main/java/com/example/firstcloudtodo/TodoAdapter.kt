package com.example.firstcloudtodo

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TodoAdapter(
    private val todos: MutableList<Todo>,
    private val onToggle: (Todo) -> Unit,
    private val onDelete: (Todo) -> Unit,
    private val onCopy: (Todo) -> Unit
) : RecyclerView.Adapter<TodoAdapter.TodoViewHolder>() {

    inner class TodoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cbDone: CheckBox = view.findViewById(R.id.cbTodoDone)
        val tvText: TextView = view.findViewById(R.id.tvTodoText)
        val btnMenu: ImageButton = view.findViewById(R.id.btnTodoMenu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_todo, parent, false)
        return TodoViewHolder(view)
    }

    override fun onBindViewHolder(holder: TodoViewHolder, position: Int) {
        val todo = todos[position]

        holder.tvText.text = todo.text
        holder.cbDone.isChecked = todo.completed
        applyStrikethrough(holder.tvText, todo.completed)

        holder.cbDone.setOnCheckedChangeListener(null)
        holder.cbDone.setOnCheckedChangeListener { _, _ -> onToggle(todo) }

        holder.btnMenu.setOnClickListener { view ->
            val popup = PopupMenu(view.context, view)
            popup.menu.add("Delete")
            popup.menu.add("Copy")
            popup.setOnMenuItemClickListener { item ->
                when (item.title) {
                    "Delete" -> onDelete(todo)
                    "Copy" -> onCopy(todo)
                }
                true
            }
            popup.show()
        }
    }

    override fun getItemCount() = todos.size

    private fun applyStrikethrough(tv: TextView, completed: Boolean) {
        if (completed) {
            tv.paintFlags = tv.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            tv.alpha = 0.4f
        } else {
            tv.paintFlags = tv.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            tv.alpha = 1f
        }
    }
}
