package com.naya.myapplication

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.Query // DITAMBAHKAN: Import untuk Query
import com.naya.myapplication.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var rvTugas: RecyclerView
    private lateinit var tugasRef : DatabaseReference
    private lateinit var binding: ActivityMainBinding

    private lateinit var emptyStateView: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        rvTugas = binding.rvTugas
        rvTugas.layoutManager = LinearLayoutManager(this)
        emptyStateView = binding.emptyStateView

        tugasRef = FirebaseDatabase.getInstance().getReference("tugas")

        fetchData()
        setupAddButton()
    }

    private fun fetchData() {
        val tugasQuery: Query = tugasRef.orderByChild("done")

        tugasQuery.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Tugas>()
                for (data in snapshot.children) {
                    val tugas = data.getValue(Tugas::class.java)
                    tugas?.let { list.add(it) }
                }

                val adapter = TugasAdapter(list, tugasRef)
                rvTugas.adapter = adapter

                adapter.onItemClick = { tugas, position -> showEditDialog(tugas) }

                adapter.onDeleteClick = { tugas, position ->
                    MaterialAlertDialogBuilder(this@MainActivity)
                        .setTitle("Hapus Tugas?")
                        .setMessage("Yakin ingin menghapus '${tugas.judultugas}'?")
                        .setPositiveButton("Hapus") { _, _ ->
                            tugasRef.child(tugas.id!!).removeValue()
                            Toast.makeText(this@MainActivity, "Tugas dihapus", Toast.LENGTH_SHORT).show()
                        }
                        .setNegativeButton("Batal", null)
                        .show()
                }

                updateViewVisibility(list.isEmpty())
            }

            private fun updateViewVisibility(books: Boolean) {
                if (books) {
                    emptyStateView.visibility = View.VISIBLE
                    rvTugas.visibility = View.GONE
                } else {
                    emptyStateView.visibility = View.GONE
                    rvTugas.visibility = View.VISIBLE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupAddButton() {
        binding.fabAddTugas.setOnClickListener {
            val dialog = AddTugasDialog(this, tugasRef)
            dialog.show()
        }
    }

    private fun showEditDialog(tugas: Tugas) {

        val dialog = AddTugasDialog(
            context = this,
            tugasRef = tugasRef,
            isEdit = true,
            oldTugas = tugas,
            onTaskUpdated = {
            }
        )

        dialog.show()
    }
}