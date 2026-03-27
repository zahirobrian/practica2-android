package com.example.practica2

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.practica2.databinding.ActivityTasksBinding
import kotlinx.coroutines.launch

class TasksActivity : AppCompatActivity() {
    private lateinit var b: ActivityTasksBinding
    private val taskList = mutableListOf<Task>()
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTasksBinding.inflate(layoutInflater)
        setContentView(b.root)

        adapter = TaskAdapter(taskList,
            onEdit = { task -> showEditDialog(task) },
            onDelete = { task -> deleteTask(task) }
        )
        b.recyclerView.layoutManager = LinearLayoutManager(this)
        b.recyclerView.adapter = adapter

        b.btnAdd.setOnClickListener { addTask() }
        b.btnLogout.setOnClickListener {
            SessionManager.clearToken(this)
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
        loadTasks()
    }

    private fun loadTasks() {
        lifecycleScope.launch {
            try {
                val res = RetrofitClient.instance.getTasks(SessionManager.bearerToken(this@TasksActivity))
                if (res.isSuccessful) {
                    taskList.clear(); taskList.addAll(res.body() ?: emptyList())
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) { toast("Error al cargar tareas") }
        }
    }

    private fun addTask() {
        val title = b.etTitle.text.toString().trim()
        val desc = b.etDescription.text.toString().trim()
        if (title.isEmpty()) { toast("El título es obligatorio"); return }
        lifecycleScope.launch {
            try {
                val res = RetrofitClient.instance.createTask(SessionManager.bearerToken(this@TasksActivity), Task(title = title, description = desc))
                if (res.isSuccessful) {
                    b.etTitle.setText(""); b.etDescription.setText("")
                    loadTasks()
                }
            } catch (e: Exception) { toast("Error al crear tarea") }
        }
    }

    private fun deleteTask(task: Task) {
        lifecycleScope.launch {
            try {
                RetrofitClient.instance.deleteTask(SessionManager.bearerToken(this@TasksActivity), task.id)
                loadTasks()
            } catch (e: Exception) { toast("Error al borrar") }
        }
    }

    private fun showEditDialog(task: Task) {
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 24, 48, 0) }
        val etTitle = EditText(this).apply { setText(task.title); hint = "Título" }
        val etDesc = EditText(this).apply { setText(task.description); hint = "Descripción" }
        layout.addView(etTitle); layout.addView(etDesc)

        AlertDialog.Builder(this).setTitle("Editar Tarea").setView(layout)
            .setPositiveButton("Guardar") { _, _ ->
                lifecycleScope.launch {
                    try {
                        RetrofitClient.instance.updateTask(
                            SessionManager.bearerToken(this@TasksActivity), task.id,
                            task.copy(title = etTitle.text.toString(), description = etDesc.text.toString())
                        )
                        loadTasks()
                    } catch (e: Exception) { toast("Error al editar") }
                }
            }.setNegativeButton("Cancelar", null).show()
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}