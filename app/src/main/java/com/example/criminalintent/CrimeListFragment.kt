package com.example.criminalintent

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class CrimeListFragment : Fragment() {

    private lateinit var repository: CrimeRepository
    private lateinit var crimeList: LinearLayout

    override fun onCreateView(
        inflater: android.view.LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        repository =
            (requireActivity().application as CrimeApplication).repository

        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        val heading = TextView(requireContext()).apply {
            text = "Crime Records"
            textSize = 26f
        }

        val addButton = Button(requireContext()).apply {
            text = "ADD NEW CRIME"
        }

        crimeList = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
        }

        layout.addView(heading)
        layout.addView(addButton)
        layout.addView(crimeList)

        addButton.setOnClickListener {
            openCrimeDetails(null)
        }

        return layout
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {

            repository.crimes.collect { crimes ->

                displayCrimes(crimes)
            }
        }
    }

    private fun displayCrimes(crimes: List<Crime>) {

        crimeList.removeAllViews()

        if (crimes.isEmpty()) {

            val emptyMessage = TextView(requireContext()).apply {
                text = "No crime records available."
                textSize = 16f
                setPadding(0, 30, 0, 0)
            }

            crimeList.addView(emptyMessage)

            return
        }

        val formatter = SimpleDateFormat(
            "MMM dd, yyyy",
            Locale.getDefault()
        )

        crimes.forEach { crime ->

            val itemLayout = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(8, 16, 8, 16)
            }

            val title = TextView(requireContext()).apply {
                text = crime.title
                textSize = 20f
            }

            val date = TextView(requireContext()).apply {
                text = "Date: ${formatter.format(crime.date)}"
            }

            val status = TextView(requireContext()).apply {
                text = if (crime.isSolved) {
                    "Status: SOLVED"
                } else {
                    "Status: UNSOLVED"
                }
            }

            val suspect = TextView(requireContext()).apply {
                text = "Suspect: ${crime.suspect.ifBlank { "Unknown" }}"
            }

            val editButton = Button(requireContext()).apply {
                text = "EDIT CRIME"
            }

            val solveButton = Button(requireContext()).apply {
                text = if (crime.isSolved) {
                    "MARK UNSOLVED"
                } else {
                    "MARK SOLVED"
                }
            }

            val deleteButton = Button(requireContext()).apply {
                text = "DELETE CRIME"
            }

            editButton.setOnClickListener {
                openCrimeDetails(crime.id.toString())
            }

            solveButton.setOnClickListener {

                viewLifecycleOwner.lifecycleScope.launch {

                    crime.isSolved = !crime.isSolved

                    repository.updateCrime(crime)
                }
            }

            deleteButton.setOnClickListener {

                viewLifecycleOwner.lifecycleScope.launch {

                    repository.deleteCrime(crime)
                }
            }

            itemLayout.setOnClickListener {
                openCrimeDetails(crime.id.toString())
            }

            itemLayout.addView(title)
            itemLayout.addView(date)
            itemLayout.addView(status)
            itemLayout.addView(suspect)
            itemLayout.addView(editButton)
            itemLayout.addView(solveButton)
            itemLayout.addView(deleteButton)

            crimeList.addView(itemLayout)

            val divider = View(requireContext()).apply {
                setBackgroundColor(0xFFCCCCCC.toInt())
            }

            crimeList.addView(
                divider,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    2
                )
            )
        }
    }

    private fun openCrimeDetails(crimeId: String?) {

        val fragment = CrimeDetailFragment().apply {

            arguments = Bundle().apply {

                putString("crime_id", crimeId)
            }
        }

        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}