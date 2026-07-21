package com.ambieni.splithome.app.ui.tasks

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ambieni.splithome.R
import com.ambieni.splithome.app.data.local.entity.detail.TaskDetail

// --- ADAPTER PER LO STORICO ---
class HistoryTaskAdapter : ListAdapter<TaskDetail, HistoryTaskAdapter.ViewHolder>(TaskDiff()) {
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.text_title_history)
        val completedBy: TextView = view.findViewById(R.id.text_completed_by)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_task_history, parent, false)
    )
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.title.text = item.task.title
        // Effetto testo barrato tipico delle To-Do list completate!
        holder.title.paintFlags = holder.title.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        // Mostriamo chi l'ha effettivamente risolta
        holder.completedBy.text = item.completedByUserName ?: item.assignedUserName
    }
}

