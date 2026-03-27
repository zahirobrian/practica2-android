package com.example.practica2

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.practica2.databinding.ItemTaskBinding

class TaskAdapter(
    private val tasks: List<Task>,
    private val onEdit: (Task) -> Unit,
    private val onDelete: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.VH>() {

    inner class VH(val b: ItemTaskBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = tasks.size

    override fun onBindViewHolder(holder: VH, pos: Int) {
        val task = tasks[pos]
        holder.b.tvTitle.text = task.title
        holder.b.tvDescription.text = task.description
        holder.b.btnEdit.setOnClickListener { onEdit(task) }
        holder.b.btnDelete.setOnClickListener { onDelete(task) }
    }
}