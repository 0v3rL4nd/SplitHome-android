package com.splithome.app.ui.tasks.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ambieni.splithome.R
import com.ambieni.splithome.app.data.local.entity.TaskEntity


class TaskAdapter(private val onTaskCompleted: (TaskEntity) -> Unit) :
    ListAdapter<TaskEntity, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view, onTaskCompleted)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class TaskViewHolder(itemView: View, private val onTaskCompleted: (TaskEntity) -> Unit) :
        RecyclerView.ViewHolder(itemView) {

        private val textTitle: TextView = itemView.findViewById(R.id.text_task_title)
        private val textDesc: TextView = itemView.findViewById(R.id.text_task_desc)
        private val btnComplete: Button = itemView.findViewById(R.id.btn_complete_task)

        fun bind(task: TaskEntity) {
            textTitle.text = task.title
            textDesc.text = task.description

            // Agganciamo il click del bottone alla funzione passata dal Fragment
            btnComplete.setOnClickListener {
                onTaskCompleted(task)
            }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<TaskEntity>() {
        override fun areItemsTheSame(oldItem: TaskEntity, newItem: TaskEntity): Boolean {
            return oldItem.id == newItem.id
        }
        override fun areContentsTheSame(oldItem: TaskEntity, newItem: TaskEntity): Boolean {
            return oldItem == newItem
        }
    }
}