package com.nemesis.prak8_394

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.*
import com.nemesis.prak8_394.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var booksRef: DatabaseReference
    private lateinit var adapter: BookAdapter
    // Hapus val bookList = mutableListOf<Book>() karena sudah ada di Adapter (sudah benar)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inisialisasi Firebase
        booksRef = FirebaseDatabase.getInstance().getReference("books")

        // Inisialisasi Adapter (Sudah Benar)
        adapter = BookAdapter(
            booksRef = booksRef, // ARGUMEN PERTAMA: Reference Database
            onDeleteClick = { id -> deleteBook(id) }, // Memanggil fungsi deleteBook di bawah
            onEditClick = { book ->
                // Menggunakan AddBookDialog untuk mode edit
                AddBookDialog(this, booksRef, book).show()
            }
        )

        binding.rvBooks.layoutManager = LinearLayoutManager(this)
        binding.rvBooks.adapter = adapter

        fetchBooks()
        binding.fabAddBooks.setOnClickListener {
            // Memanggil AddBookDialog untuk mode tambah
            AddBookDialog(this, booksRef).show()
        }
    }


    private fun deleteBook(id: String) {
        booksRef.child(id).removeValue()
            .addOnSuccessListener {
                Toast.makeText(this, "Tugas berhasil dihapus!", Toast.LENGTH_SHORT).show()
            }
    }

    // --- FUNGSI fetchBooks (Sudah Benar) ---
    private fun fetchBooks() {
        booksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val tempList = mutableListOf<Book>() // Gunakan temporary list

                if (!snapshot.exists()) {
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.rvBooks.visibility = View.GONE
                    return
                }

                for (item in snapshot.children) {
                    val book = item.getValue(Book::class.java)
                    if (book != null) tempList.add(book)
                }

                // --- LOGIKA PENGURUTAN (SORTING) ---
                val sortedList = tempList.sortedWith(
                    compareBy<Book> { it.done }
                )


                binding.tvEmpty.visibility = View.GONE
                binding.rvBooks.visibility = View.VISIBLE

                // Kirim list yang sudah diurutkan ke adapter
                adapter.submitList(sortedList)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, error.message, Toast.LENGTH_SHORT).show()
            }
        })
    }

    // Fungsi showEditDialog dihapus karena sudah dipanggil langsung di adapter.
}