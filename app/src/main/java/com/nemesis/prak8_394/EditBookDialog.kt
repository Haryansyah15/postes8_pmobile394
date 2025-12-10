package com.nemesis.prak8_394

import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Gravity
import android.widget.Toast
// Pastikan Anda sudah mengaktifkan View Binding di build.gradle (module:app)
import com.nemesis.prak8_394.databinding.BottomSheetAddBookBinding
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference,
    private val book: Book // Objek Book yang akan diedit
) {

    fun show() {

        // Menggunakan Dialog Biasa untuk tampilan di tengah layar
        val dialog = Dialog(context)
        val binding = BottomSheetAddBookBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(binding.root)

        // Pengaturan Tampilan Dialog di Tengah dan Rounded
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.window?.setGravity(Gravity.CENTER)

        // Mengganti judul dialog untuk mode Edit
        binding.tvDialogTitle.text = "Edit Tugas"

        // Mengisi field dengan data tugas yang sudah ada
        binding.editTextTitleBook.setText(book.title)
        binding.editTextDesc.setText(book.desc)
        binding.editTextRelease.setText(book.release)

        // Listener untuk tombol Batal
        binding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        // ===== DATE PICKER =====
        binding.editTextRelease.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(context, { _, y, m, d ->
                val selected = Calendar.getInstance()
                selected.set(y, m, d)
                val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                binding.editTextRelease.setText(format.format(selected.time))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        // Mengubah teks tombol Simpan
        binding.btnAddBook.text = "Simpan"

        // ===== LOGIKA UPDATE DATA =====
        binding.btnAddBook.setOnClickListener {

            val newTitle = binding.editTextTitleBook.text.toString().trim()
            val newDesc = binding.editTextDesc.text.toString().trim()
            val newDate = binding.editTextRelease.text.toString().trim()

            if (newTitle.isEmpty() || newDate.isEmpty()) {
                Toast.makeText(context, "Judul & Deadline wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Map data yang akan diupdate
            val updatedData = mapOf(
                "title" to newTitle,
                "desc" to newDesc,
                "release" to newDate,
                // PENTING: Sertakan status isCompleted agar status checklist tidak hilang saat di-update!
                "done" to book.done
            )

            // Update ke Firebase
            booksRef.child(book.id).updateChildren(updatedData)
                .addOnSuccessListener {
                    Toast.makeText(context, "Tugas berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Gagal memperbarui!", Toast.LENGTH_SHORT).show()
                }
        }

        dialog.show()
    }
}