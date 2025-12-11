package com.naya.myapplication

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DatabaseReference
import com.naya.myapplication.databinding.ItemTugasBinding

class TugasAdapter(
    private val list: MutableList<Tugas>,
    private val tugasRef: DatabaseReference,
    var onItemClick: ((Tugas, Int) -> Unit)? = null,
    var onDeleteClick: ((Tugas, Int) -> Unit)? = null
) : RecyclerView.Adapter<TugasAdapter.TugasViewHolder>() {

    inner class TugasViewHolder(val binding: ItemTugasBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(tugas: Tugas) {
            binding.tvTitle.text = tugas.judultugas
            binding.tvDescription.text = tugas.deskripsi
            binding.tvDeadline.text = tugas.deadline

            binding.cbTask.isChecked = tugas.done == true

            applyStyle(tugas.done == true)
        }

        fun applyStyle(isCompleted: Boolean) {
            if (isCompleted) {
                binding.cardTugas.setCardBackgroundColor(ContextCompat.getColor(itemView.context, R.color.gray))

                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvDescription.paintFlags = binding.tvDescription.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

                binding.tvDeadline.setBackgroundResource(R.drawable.bg_deadline_done)
                binding.tvDeadline.setTextColor(ContextCompat.getColor(itemView.context, R.color.dark_deadline_text))

            } else {
                binding.cardTugas.setCardBackgroundColor(ContextCompat.getColor(itemView.context, R.color.white))

                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvDescription.paintFlags = binding.tvDescription.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

                binding.tvDeadline.setBackgroundResource(R.drawable.bg_deadline_badge)
                binding.tvDeadline.setTextColor(ContextCompat.getColor(itemView.context, R.color.brown))
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TugasViewHolder {
        val binding = ItemTugasBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TugasViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TugasViewHolder, position: Int) {
        val tugas = list[position]
        holder.bind(tugas)

        holder.binding.cbTask.setOnClickListener {
            val newStatus = holder.binding.cbTask.isChecked
            updateCompletionStatus(tugas.id!!, newStatus)
            tugas.done = newStatus
            holder.applyStyle(newStatus)
        }

        holder.itemView.setOnClickListener {
            onItemClick?.invoke(tugas, position)
        }

        holder.binding.btnDelete.setOnClickListener {
            onDeleteClick?.invoke(tugas, position)
        }
    }

    override fun getItemCount() = list.size
    private fun updateCompletionStatus(taskId: String, newStatus: Boolean) {
        tugasRef.child(taskId)
            .child("done")
            .setValue(newStatus)
    }
}