// File: com.nemesis.prak8_394/BookAdapter.kt

package com.nemesis.prak8_394

import android.graphics.Paint // Import baru
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.CheckBox
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DatabaseReference // Import baru

class BookAdapter(
    // PERBAIKAN: Menerima DatabaseReference dan menghapus List<Book> dari konstruktor
    private val booksRef: DatabaseReference,
    private val onDeleteClick: (String) -> Unit,
    private val onEditClick: (Book) -> Unit
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    // PERBAIKAN: Gunakan mutable list di dalam adapter
    private var booksList = mutableListOf<Book>()

    inner class BookViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val checkBox: CheckBox = itemView.findViewById(R.id.checkBox)
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvDesc: TextView = itemView.findViewById(R.id.tvDesc)
        val tvRelease: TextView = itemView.findViewById(R.id.tvRelease)
        val badgeDate: TextView = itemView.findViewById(R.id.badgeDate)
        val btnEdit: ImageView = itemView.findViewById(R.id.btnEdit)
        val btnDelete: ImageView = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book, parent, false)
        return BookViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        val book = booksList[position]

        holder.tvTitle.text = book.title
        holder.tvDesc.text = book.desc
        holder.tvRelease.text = book.release
        holder.badgeDate.text = book.release.take(5)

        // Hapus listener lama sebelum setChecked
        holder.checkBox.setOnCheckedChangeListener(null)
        // PERBAIKAN: Menggunakan isCompleted
        holder.checkBox.isChecked = book.done

        if (book.done) {

            // Terapkan Coretan
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.tvDesc.paintFlags = holder.tvDesc.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

            // Redupkan tampilan
            holder.tvTitle.alpha = 0.5f
            holder.tvDesc.alpha = 0.5f
            holder.checkBox.alpha = 0.5f
        } else {
            // Hapus Coretan
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.tvDesc.paintFlags = holder.tvDesc.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

            // Tampilan normal
            holder.tvTitle.alpha = 1.0f
            holder.tvDesc.alpha = 1.0f
            holder.checkBox.alpha = 1.0f
        }

        // --- LOGIKA FIREBASE UPDATE DENGAN CHECKBOX ---
        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            val updates = HashMap<String, Any>()
            updates["isCompleted"] = isChecked // Update hanya field isCompleted

            booksRef.child(book.id).updateChildren(updates)
            // Ini akan memicu fetchBooks() di MainActivity dan mengurutkan ulang list.
        }

        // Listener Edit dan Delete tetap sama
        holder.btnDelete.setOnClickListener {
            onDeleteClick(book.id)
        }

        holder.btnEdit.setOnClickListener {
            onEditClick(book)
        }
    }

    override fun getItemCount(): Int = booksList.size

    // PERBAIKAN: Fungsi untuk menerima list baru yang sudah diurutkan dari MainActivity
    fun submitList(newList: List<Book>) {
        booksList.clear()
        booksList.addAll(newList)
        notifyDataSetChanged()
    }
}