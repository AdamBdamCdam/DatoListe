package com.example.datoliste

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.datoliste.databinding.FragmentListeBinding
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat

import java.util.Date
import java.util.Locale
import java.util.UUID

private lateinit var binding: FragmentListeBinding

class ListFragment : Fragment() {

    private val viewModel: CheeseViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
        ): View = FragmentListeBinding.inflate(inflater, container, false).also {
        binding = it
    }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.recyclerView) { view, insets ->
            // Toolbar height
            val toolbarHeight = requireActivity().findViewById< MaterialToolbar>(R.id.top_bar).height

            view.setPadding(0, toolbarHeight, 0, 0)
            insets
        }

        val adapter = CheeseAdapter() { cheeseToDelete ->
            viewModel.removeItem(cheeseToDelete)
        }

        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())

        viewModel.cheeses.observe(viewLifecycleOwner) { cheeseList ->
            adapter.submitList(cheeseList)
        }

        binding.addCheeseButton.setOnClickListener {
            showAddCheeseDialog()
        }
    }

    private fun showAddCheeseDialog() {
        // Create an EditText for cheese name
        val input = EditText(requireContext()).apply {
            hint = "Osten's navn"
            inputType = InputType.TYPE_CLASS_TEXT
        }

        // Variable to hold selected date
        var selectedDate: Date = Date() // default to today

        // Create MaterialDatePicker
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Vælg Udløbsdato")
            .setSelection(selectedDate.time)
            .build()

        // Button text to show selected date
        val dateButton = Button(requireContext()).apply {
            text = "Vælg Dato"
            setOnClickListener {
                datePicker.show(parentFragmentManager, "date_picker")
            }
        }

        // When date is picked
        datePicker.addOnPositiveButtonClickListener { selection ->
            selectedDate = Date(selection) // selection is milliseconds
            val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            dateButton.text = formatter.format(selectedDate)
        }

        // Layout for dialog
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 20, 40, 20)
            addView(input)
            addView(dateButton)
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Tilføj Ost")
            .setView(layout)
            .setPositiveButton("Tilføj") { dialog, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    val newCheese = Cheese(id = UUID.randomUUID().toString(), name = name, date = selectedDate)
                    viewModel.addItem(newCheese)
                }
                dialog.dismiss()
            }
            .setNegativeButton("Afbryd") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}