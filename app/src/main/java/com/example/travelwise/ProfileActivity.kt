
package com.example.travelwise

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    private lateinit var favoritesCount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        favoritesCount = findViewById(R.id.favoritesCount)

        val preferencesButton =
            findViewById<Button>(R.id.preferencesButton)

        val aboutButton =
            findViewById<Button>(R.id.aboutButton)

        val homeButton =
            findViewById<Button>(R.id.homeButton)

        updateFavoritesCount()

        preferencesButton.setOnClickListener {
            Toast.makeText(
                this,
                "Travel preferences coming soon!",
                Toast.LENGTH_SHORT
            ).show()
        }

        aboutButton.setOnClickListener {
            Toast.makeText(
                this,
                "TravelWise helps you explore destinations, " +
                        "discover travel information, and find travel tips.",
                Toast.LENGTH_LONG
            ).show()
        }

        homeButton.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        updateFavoritesCount()
    }

    private fun updateFavoritesCount() {
        val preferences = getSharedPreferences(
            "TravelWiseFavorites",
            MODE_PRIVATE
        )

        val savedDestinations = preferences.getStringSet(
            "favorites",
            emptySet()
        ) ?: emptySet()

        favoritesCount.text =
            "⭐ Saved Destinations: ${savedDestinations.size}"
    }
}
