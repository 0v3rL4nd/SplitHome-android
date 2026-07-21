package com.ambieni.splithome.app.ui.tasks

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ambieni.splithome.R
import android.widget.ImageButton
import com.ambieni.splithome.app.data.local.entity.TaskEntity
import com.ambieni.splithome.app.data.local.entity.detail.TaskDetail

// --- ADAPTER PER LE FACCENDE ATTIVE ---
class ActiveTaskAdapter(
    private val isHead: Boolean,
    private val onComplete: (TaskEntity) -> Unit,
    private val onDelete: (TaskEntity) -> Unit
) : ListAdapter<TaskDetail, ActiveTaskAdapter.ViewHolder>(TaskDiff()) {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.text_title)
        val creator: TextView = view.findViewById(R.id.text_creator)
        val assigned: TextView = view.findViewById(R.id.text_assigned)
        val btn: Button = view.findViewById(R.id.btn_complete)
        val btnDelete: ImageButton = view.findViewById(R.id.btn_delete_task)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_task_active, parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.title.text = item.task.title
        holder.creator.text = "Creata da: ${item.addedByUserName}"
        holder.assigned.text = item.assignedUserName
        
        holder.btn.setOnClickListener { onComplete(item.task) }
        
        // Solo il capo casa può eliminare una faccenda non ancora completata
        holder.btnDelete.visibility = if (isHead) View.VISIBLE else View.GONE
        holder.btnDelete.setOnClickListener { onDelete(item.task) }
    }
}