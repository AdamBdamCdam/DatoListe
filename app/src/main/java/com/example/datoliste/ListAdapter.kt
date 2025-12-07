package com.example.datoliste

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.datoliste.databinding.ListeItemBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CheeseAdapter(
    private val onDeleteClicked: (Cheese) -> Unit
) : ListAdapter<Cheese, CheeseAdapter.CheeseHolder>(CheeseDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CheeseHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ListeItemBinding.inflate(inflater, parent, false)
        return CheeseHolder(binding)
    }

    override fun onBindViewHolder(holder: CheeseHolder, position: Int) {
        val cheese = getItem(position)
        holder.bind(cheese)
    }

    inner class CheeseHolder(private val binding: ListeItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(cheese: Cheese) {
            val formatter = SimpleDateFormat("dd MMM", Locale.getDefault())
            binding.itemName.text = cheese.name
            binding.itemDate.text = formatter.format(cheese.date)

            // Calculate days until expiration
            val today = Calendar.getInstance()
            val cheeseCal = Calendar.getInstance().apply { time = cheese.date }
            val diff = ((cheeseCal.timeInMillis - today.timeInMillis) / (1000 * 60 * 60 * 24)).toInt()

            // Set accent color based on expiration
            val accentColor = when {
                diff <= 0 -> ContextCompat.getColor(itemView.context, R.color.red)     // expires today
                diff <= 2 -> ContextCompat.getColor(itemView.context, R.color.yellow)  // expires soon
                else -> Color.TRANSPARENT                                               // normal
            }
            binding.accentBar.setBackgroundColor(accentColor)

            // Delete button
            binding.button.setOnClickListener {
                MaterialAlertDialogBuilder(itemView.context)
                    .setTitle("Delete Cheese")
                    .setMessage("Are you sure you want to delete '${cheese.name}'?")
                    .setPositiveButton("Yes") { dialog, _ ->
                        onDeleteClicked(cheese)  // Call the ViewModel to remove item
                        dialog.dismiss()
                    }
                    .setNegativeButton("Cancel") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            }
        }
    }
}

class CheeseDiffCallback : DiffUtil.ItemCallback<Cheese>() {

    override fun areItemsTheSame(oldItem: Cheese, newItem: Cheese): Boolean {
        // Use unique ID if available
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Cheese, newItem: Cheese): Boolean {
        return oldItem == newItem
    }
}