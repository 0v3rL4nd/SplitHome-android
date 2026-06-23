package com.ambieni.splithome.app.ui.tasks

import androidx.recyclerview.widget.DiffUtil
import com.ambieni.splithome.app.data.local.entity.detail.TaskDetail

class TaskDiff : DiffUtil.ItemCallback<TaskDetail>() {
    override fun areItemsTheSame(oldItem: TaskDetail, newItem: TaskDetail) = oldItem.task.id == newItem.task.id
    override fun areContentsTheSame(oldItem: TaskDetail, newItem: TaskDetail) = oldItem == newItem
}