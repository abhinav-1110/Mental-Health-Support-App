package com.example.mentalhealthsupportapp.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.app.AlertDialog
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.content.Context
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.mentalhealthsupportapp.R

class ProfileFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_profile,
            container,
            false
        )
    }
    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val tvProfileName = view.findViewById<TextView>(
            R.id.tvProfileName
        )

        val tvProfileEmail = view.findViewById<TextView>(
            R.id.tvProfileEmail
        )
        val sharedPreferences = requireContext().getSharedPreferences(
            "ProfileData",
            Context.MODE_PRIVATE
        )

// Load saved profile details
        tvProfileName.text = sharedPreferences.getString(
            "profile_name",
            "Abhinav Batra"
        )

        tvProfileEmail.text = sharedPreferences.getString(
            "profile_email",
            "abhinav@example.com"
        )
        val btnEditProfile = view.findViewById<Button>(
            R.id.btn_edit_profile
        )

        btnEditProfile.setOnClickListener {

            val dialogLayout = LinearLayout(requireContext())
            dialogLayout.orientation = LinearLayout.VERTICAL
            dialogLayout.setPadding(48, 16, 48, 0)

            val etName = EditText(requireContext())
            etName.hint = "Enter your name"
            etName.setText(tvProfileName.text)

            val etEmail = EditText(requireContext())
            etEmail.hint = "Enter your email"
            etEmail.setText(tvProfileEmail.text)

            dialogLayout.addView(etName)
            dialogLayout.addView(etEmail)

            AlertDialog.Builder(requireContext())
                .setTitle("Edit Profile")
                .setView(dialogLayout)
                .setPositiveButton("Save") { _, _ ->

                    val name = etName.text.toString().trim()
                    val email = etEmail.text.toString().trim()

                    if (name.isNotEmpty() && email.isNotEmpty()) {
                        tvProfileName.text = name
                        tvProfileEmail.text = email
                        sharedPreferences.edit()
                            .putString("profile_name", name)
                            .putString("profile_email", email)
                            .apply()

                        Toast.makeText(
                            requireContext(),
                            "Profile updated!",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Please fill in both fields",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()

        }

        val btnSettings = view.findViewById<Button>(
            R.id.btn_settings
        )

        btnSettings.setOnClickListener {
            val settingsOptions = arrayOf(
                "About App",
                "Privacy Information"
            )

            AlertDialog.Builder(requireContext())
                .setTitle("Settings")
                .setItems(settingsOptions) { _, position ->
                    when (position) {
                        0 -> {
                            AlertDialog.Builder(requireContext())
                                .setTitle("About App")
                                .setMessage(
                                    "This is a personal wellness app " +
                                            "designed to help you track your mood " +
                                            "and maintain a daily journal."
                                )
                                .setPositiveButton("OK", null)
                                .show()
                        }

                        1 -> {
                            AlertDialog.Builder(requireContext())
                                .setTitle("Privacy Information")
                                .setMessage(
                                    "Your mood history, journal entries, " +
                                            "and profile details are currently " +
                                            "stored locally on your device."
                                )
                                .setPositiveButton("OK", null)
                                .show()
                        }
                    }
                }
                .setNegativeButton("Close", null)
                .show()
        }

    }
}
