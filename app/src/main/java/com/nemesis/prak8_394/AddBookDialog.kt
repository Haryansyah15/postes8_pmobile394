package com.nemesis.prak8_394

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference,
    private val book: Book? = null
) {

    fun show() {
        val dialog = BottomSheetDialog(context)
        val view = LayoutInflater.from(context)
            .inflate(R.layout.bottom_sheet_add_book, null)

        view.isClickable = true
        view.isFocusable = true

        dialog.setContentView(view)
        dialog.setCancelable(true)

        val tvTitle = view.findViewById<TextView>(R.id.tvDialogTitle)
        val edtTitle = view.findViewById<TextInputEditText>(R.id.editTextTitleBook)
        val edtDesc = view.findViewById<TextInputEditText>(R.id.editTextDesc)
        val edtRelease = view.findViewById<TextInputEditText>(R.id.editTextRelease)

        val btnAdd = view.findViewById<MaterialButton>(R.id.btnAddBook)
        val btnCancel = view.findViewById<MaterialButton>(R.id.btnCancel)

        // fokus
        edtTitle.isFocusable = true
        edtTitle.isFocusableInTouchMode = true

        edtDesc.isFocusable = true
        edtDesc.isFocusableInTouchMode = true

        // release -> datepicker only
        edtRelease.isFocusable = false
        edtRelease.isClickable = true

        edtRelease.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(context, { _, y, m, d ->
                val selected = Calendar.getInstance()
                selected.set(y, m, d)
                val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                edtRelease.setText(sdf.format(selected.time))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnCancel.setOnClickListener { dialog.dismiss() }

        // MODE EDIT
        if (book != null) {
            tvTitle.text = "Edit Tugas"
            btnAdd.text = "Simpan"

            edtTitle.setText(book.title)
            edtDesc.setText(book.desc)
            edtRelease.setText(book.release)

            btnAdd.setOnClickListener {
                val data = mapOf(
                    "title" to edtTitle.text.toString(),
                    "desc" to edtDesc.text.toString(),
                    "release" to edtRelease.text.toString()
                )

                booksRef.child(book.id).updateChildren(data)
                    .addOnSuccessListener {
                        Toast.makeText(context, "Berhasil diperbarui", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    }
            }

        } else {
            // MODE TAMBAH
            btnAdd.text = "Simpan"

            btnAdd.setOnClickListener {

                if (edtTitle.text.toString().trim().isEmpty()) {
                    Toast.makeText(context, "Judul tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val id = booksRef.push().key!!

                val newBook = Book(
                    id = id,
                    title = edtTitle.text.toString(),
                    desc = edtDesc.text.toString(),
                    release = edtRelease.text.toString(),
                    done = false
                )

                booksRef.child(id).setValue(newBook)
                    .addOnSuccessListener {
                        Toast.makeText(context, "Berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    }
            }
        }

        dialog.show()
    }
}
