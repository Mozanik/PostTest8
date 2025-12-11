package com.naya.myapplication

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import com.naya.myapplication.databinding.UploadDialogBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTugasDialog(
    private val context: Context,
    private val tugasRef: DatabaseReference,
    private val isEdit: Boolean = false,
    private val oldTugas: Tugas? = null,
    private val onTaskUpdated: ((Tugas) -> Unit)? = null
) {

    fun show() {
        val binding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        // === PREFILL SAAT EDIT ===
        if (isEdit && oldTugas != null) {
            binding.editTextTitle.setText(oldTugas.judultugas)
            binding.editTextDesc.setText(oldTugas.deskripsi)
            binding.editTextDeadline.setText(oldTugas.deadline)
        }

        // === DATE PICKER ===
        binding.editTextDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()

            val datePicker = DatePickerDialog(
                context,
                { _, y, m, d ->
                    val picked = Calendar.getInstance()
                    picked.set(y, m, d)
                    val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    binding.editTextDeadline.setText(format.format(picked.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )

            datePicker.datePicker.minDate = Calendar.getInstance().timeInMillis
            datePicker.show()
        }

        // === DIALOG BUILDER ===
        val builder = MaterialAlertDialogBuilder(context)
            .setTitle(if (isEdit) "Edit Tugas" else "Tambah Tugas Baru")
            .setView(binding.root)
            .setPositiveButton(if (isEdit) "Update" else "Simpan") { _, _ ->

                val title = binding.editTextTitle.text.toString()
                val desc = binding.editTextDesc.text.toString()
                val deadline = binding.editTextDeadline.text.toString()

                if (title.isEmpty() || deadline.isEmpty()) {
                    Toast.makeText(context, "Isi semua data!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (isEdit && oldTugas != null) {
                    updateTask(oldTugas.id!!, title, desc, deadline)
                } else {
                    addNewTask(title, desc, deadline)
                }
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }

        // === TOMBOL HAPUS MUNCUL SAAT EDIT ===
        if (isEdit && oldTugas != null) {
            builder.setNeutralButton("Hapus") { dialog, _ ->
                // Panggil deleteTask. Toast akan muncul dari dalam fungsi deleteTask.
                deleteTask(oldTugas.id!!)
                dialog.dismiss() // Tutup dialog setelah memanggil operasi hapus
            }
        }

        builder.show()
    }

    // === Tambah Data ===
    private fun addNewTask(title: String, desc: String, deadline: String) {
        val id = tugasRef.push().key ?: return
        val task = Tugas(id, title, desc, deadline)
        tugasRef.child(id).setValue(task).addOnCompleteListener {
            if (it.isSuccessful) {
                Toast.makeText(context, "Tugas berhasil ditambahkan", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Gagal menambahkan tugas.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // === Update Data ===
    private fun updateTask(id: String, title: String, desc: String, deadline: String) {
        val task = Tugas(id, title, desc, deadline)
        // Gunakan addOnCompleteListener untuk konfirmasi keberhasilan update
        tugasRef.child(id).setValue(task).addOnCompleteListener {
            if (it.isSuccessful) {
                onTaskUpdated?.invoke(task)
                // TOAST UPDATE BERHASIL
                Toast.makeText(context, "Tugas berhasil diperbarui", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Gagal memperbarui tugas.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // === Hapus Data ===
    private fun deleteTask(id: String) {
        // Gunakan addOnCompleteListener untuk konfirmasi keberhasilan hapus
        tugasRef.child(id).removeValue().addOnCompleteListener {
            if (it.isSuccessful) {
                // TOAST HAPUS BERHASIL
                Toast.makeText(context, "Tugas dihapus", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Gagal menghapus tugas", Toast.LENGTH_SHORT).show()
            }
        }
    }

}