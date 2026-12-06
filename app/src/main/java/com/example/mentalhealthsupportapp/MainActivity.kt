package com.example.mentalhealthsupportapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.mentalhealthsupportapp.ui.home.HomeFragment
import com.example.mentalhealthsupportapp.ui.mood.MoodFragment
import com.example.mentalhealthsupportapp.ui.journal.JournalFragment
import com.example.mentalhealthsupportapp.ui.profile.ProfileFragment
import com.example.mentalhealthsupportapp.ui.home.BreathingFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bottomNavigation = findViewById(R.id.bottom_navigation)

        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }

        bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_home -> {
                    loadFragment(HomeFragment())
                    true
                }

                R.id.nav_mood -> {
                    loadFragment(MoodFragment())
                    true
                }

                R.id.nav_journal -> {
                    loadFragment(JournalFragment())
                    true
                }

                R.id.nav_profile -> {
                    loadFragment(ProfileFragment())
                    true
                }

                else -> false
            }
        }

        bottomNavigation.selectedItemId = R.id.nav_home
    }

    fun navigateTo(destinationId: Int) {
        bottomNavigation.selectedItemId = destinationId
    }
    fun openBreathingExercise() {
        loadFragment(BreathingFragment())
    }


    private fun loadFragment(fragment: androidx.fragment.app.Fragment) {

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
