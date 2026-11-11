
package com.example.travelwise

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class DestinationActivity : AppCompatActivity() {

    private lateinit var destinationTitle: TextView
    private lateinit var destinationDescription: TextView
    private lateinit var destinationFacts: TextView
    private lateinit var safetyText: TextView
    private lateinit var travelTips: TextView
    private lateinit var destinationImage: ImageView
    private lateinit var favoriteButton: Button
    private lateinit var backButton: Button

    private var destination = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_destination)

        destinationTitle = findViewById(R.id.destinationTitle)
        destinationDescription = findViewById(R.id.destinationDescription)
        destinationFacts = findViewById(R.id.destinationFacts)
        safetyText = findViewById(R.id.safetyText)
        travelTips = findViewById(R.id.travelTips)
        destinationImage = findViewById(R.id.destinationImage)
        favoriteButton = findViewById(R.id.favoriteButton)
        backButton = findViewById(R.id.backButton)

        destination = intent.getStringExtra("destination") ?: "Paris"

        destinationTitle.text = destination
        destinationDescription.text = "Discover everything you need to know about $destination."

        loadDestinationImage()
        loadDestinationInformation()
        setupFavoriteButton()
        setupBackButton()
    }

    private fun loadDestinationImage() {
        val imageUrl = when {
            destination.contains("Paris", true) ->
                "https://images.unsplash.com/photo-1502602898657-3e91760cbb34"
            destination.contains("Tokyo", true) ->
                "https://images.unsplash.com/photo-1540959733332-eab4deabeeaf"
            destination.contains("Rome", true) ->
                "https://images.unsplash.com/photo-1552832230-c0197dd311b5"
            destination.contains("Dubai", true) ->
                "https://images.unsplash.com/photo-1512453979798-5ea266f8880c"
            destination.contains("London", true) ->
                "https://images.unsplash.com/photo-1513635269975-59663e0ac1ad"
            destination.contains("Mexico", true) ->
                "https://images.unsplash.com/photo-1518105779142-d975f22f1b0a"
            else -> ""
        }

        Glide.with(this)
            .load(imageUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .centerCrop()
            .into(destinationImage)
    }

    private fun loadDestinationInformation() {
        destinationFacts.text = "Loading destination information..."
        Thread {
            try {
                val encodedDestination =
                    URLEncoder.encode(destination, "UTF-8")

                val apiUrl =
                    "https://en.wikivoyage.org/w/api.php" +
                            "?action=query" +
                            "&prop=extracts" +
                            "&exintro=true" +
                            "&explaintext=true" +
                            "&titles=$encodedDestination" +
                            "&format=json"

                val connection =
                    URL(apiUrl).openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.connectTimeout = 15000
                connection.readTimeout = 15000
                connection.setRequestProperty(
                    "User-Agent",
                    "TravelWiseAndroid/1.0"
                )

                val response =
                    connection.inputStream.bufferedReader().use {
                        it.readText()
                    }

                connection.disconnect()

                val json = JSONObject(response)
                val pages = json.getJSONObject("query")
                    .getJSONObject("pages")

                val page = pages.getJSONObject(pages.keys().next())
                val extract = page.optString("extract", "")

                runOnUiThread {
                    destinationFacts.text =
                        if (extract.isNotBlank()) extract
                        else "Information is currently unavailable."

                    travelTips.text = getTravelTips()
                    safetyText.text = getSafetyInformation()
                }

            } catch (e: Exception) {
                runOnUiThread {
                    destinationFacts.text =
                        "Unable to load information. Please check your internet connection."

                    travelTips.text = getTravelTips()
                    safetyText.text = getSafetyInformation()
                }
            }
        }.start()
    }

    private fun getTravelTips(): String {
        return """
            • Keep your passport and important documents secure.
            • Research local transportation before traveling.
            • Respect local customs and traditions.
            • Keep emergency contacts available.
            • Stay aware of your surroundings.
        """.trimIndent()
    }

    private fun getSafetyInformation(): String {
        return """
            Always review official government travel advisories before traveling.
            
            Stay aware of local conditions, follow local laws, and keep emergency contacts available.
            
            Travel conditions can change. Check current official guidance before your trip.
        """.trimIndent()
    }

    private fun setupFavoriteButton() {
        updateFavoriteButton()

        favoriteButton.setOnClickListener {
            val preferences = getSharedPreferences(
                "TravelWiseFavorites",
                MODE_PRIVATE
            )

            val savedDestinations = preferences.getStringSet(
                "favorites",
                emptySet()
            )?.toMutableSet() ?: mutableSetOf()

            if (savedDestinations.contains(destination)) {
                savedDestinations.remove(destination)
                Toast.makeText(
                    this,
                    "Removed from favorites",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                savedDestinations.add(destination)
                Toast.makeText(
                    this,
                    "Added to favorites!",
                    Toast.LENGTH_SHORT
                ).show()
            }

            preferences.edit()
                .putStringSet("favorites", savedDestinations)
                .apply()

            updateFavoriteButton()
        }
    }

    private fun updateFavoriteButton() {
        val preferences = getSharedPreferences(
            "TravelWiseFavorites",
            MODE_PRIVATE
        )

        val savedDestinations = preferences.getStringSet(
            "favorites",
            emptySet()
        ) ?: emptySet()

        favoriteButton.text =
            if (savedDestinations.contains(destination))
                "♥ Remove from Favorites"
            else
                "♡ Add to Favorites"
    }

    private fun setupBackButton() {
        backButton.setOnClickListener {
            finish()
        }
    }
}
