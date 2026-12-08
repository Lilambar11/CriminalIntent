package com.example.criminalintent

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

class CrimeDetailFragment : Fragment() {

    private lateinit var repository: CrimeRepository
    private lateinit var titleField: EditText
    private lateinit var suspectField: EditText
    private lateinit var solvedCheckBox: CheckBox
    private lateinit var dateButton: Button

    private var crimeId: UUID? = null
    private var selectedDate = Date()

    override fun onCreateView(
        inflater: android.view.LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        repository =
            (requireActivity().application as CrimeApplication).repository

        crimeId = arguments?.getString("crime_id")?.let {
            UUID.fromString(it)
        }

        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        val heading = TextView(requireContext()).apply {
            text = "Crime Details"
            textSize = 26f
        }

        titleField = EditText(requireContext()).apply {
            hint = "Crime Title"
            textSize = 18f
        }

        dateButton = Button(requireContext()).apply {
            text = "Select Crime Date"
        }

        suspectField = EditText(requireContext()).apply {
            hint = "Suspect Name"
            textSize = 18f
        }

        solvedCheckBox = CheckBox(requireContext()).apply {
            text = "This crime has been solved"
            textSize = 16f
        }

        val saveButton = Button(requireContext()).apply {
            text = "SAVE CRIME"
        }

        layout.addView(heading)
        layout.addView(titleField)
        layout.addView(dateButton)
        layout.addView(suspectField)
        layout.addView(solvedCheckBox)
        layout.addView(saveButton)

        dateButton.setOnClickListener {
            showDatePicker()
        }

        saveButton.setOnClickListener {
            saveCrime()
        }

        return layout
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        crimeId?.let { id ->

            viewLifecycleOwner.lifecycleScope.launch {

                val crime = repository.getCrime(id)

                crime?.let {
                    titleField.setText(it.title)
                    suspectField.setText(it.suspect)
                    solvedCheckBox.isChecked = it.isSolved

                    selectedDate = it.date
                    updateDateButton()
                }
            }
        }
    }

    private fun showDatePicker() {

        val calendar = Calendar.getInstance()
        calendar.time = selectedDate

        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->

                calendar.set(year, month, day)
                selectedDate = calendar.time

                updateDateButton()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun updateDateButton() {

        val formatter = SimpleDateFormat(
            "MMM dd, yyyy",
            Locale.getDefault()
        )

        dateButton.text = formatter.format(selectedDate)
    }

    private fun saveCrime() {

        val title = titleField.text.toString().trim()

        if (title.isEmpty()) {
            titleField.error = "Please enter a crime title"
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {

            val id = crimeId

            if (id == null) {

                val crime = Crime(
                    title = title,
                    date = selectedDate,
                    isSolved = solvedCheckBox.isChecked,
                    suspect = suspectField.text.toString()
                )

                repository.addCrime(crime)

            } else {

                val oldCrime = repository.getCrime(id)

                oldCrime?.let {

                    it.title = title
                    it.date = selectedDate
                    it.suspect = suspectField.text.toString()
                    it.isSolved = solvedCheckBox.isChecked

                    repository.updateCrime(it)
                }
            }

            parentFragmentManager.popBackStack()
        }
    }
}