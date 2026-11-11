
package com.example.travelwise

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide

class FavoritesActivity : AppCompatActivity() {

    private lateinit var favoritesContainer: LinearLayout
    private lateinit var emptyText: TextView

    private val preferencesName = "TravelWiseFavorites"
    private val favoritesKey = "favorites"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorites)

        favoritesContainer = findViewById(R.id.favoritesContainer)
        emptyText = findViewById(R.id.emptyText)

        findViewById<Button>(R.id.backButton).setOnClickListener {
            finish()
        }

        loadFavorites()
    }

    override fun onResume() {
        super.onResume()
        loadFavorites()
    }

    private fun loadFavorites() {
        favoritesContainer.removeAllViews()

        val preferences = getSharedPreferences(
            preferencesName,
            MODE_PRIVATE
        )

        val favorites = preferences.getStringSet(
            favoritesKey,
            emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        emptyText.visibility =
            if (favorites.isEmpty()) android.view.View.VISIBLE
            else android.view.View.GONE

        for (destination in favorites.sorted()) {
            addFavoriteCard(destination)
        }
    }

    private fun addFavoriteCard(destination: String) {

        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.setPadding(12, 12, 12, 12)
        card.setBackgroundColor(
            ContextCompat.getColor(this, android.R.color.white)
        )

        val cardParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        cardParams.setMargins(0, 0, 0, 20)
        card.layoutParams = cardParams

        val image = ImageView(this)
        image.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            180
        )
        image.scaleType = ImageView.ScaleType.CENTER_CROP
        image.contentDescription = destination

        Glide.with(this)
            .load(getDestinationImage(destination))
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .centerCrop()
            .into(image)

        val title = TextView(this)
        title.text = "📍 $destination"
        title.textSize = 20f
        title.setTextColor(android.graphics.Color.rgb(23, 59, 112))
        title.setTypeface(null, android.graphics.Typeface.BOLD)
        title.setPadding(8, 14, 8, 10)

        val openButton = Button(this)
        openButton.text = "Explore Destination"
        openButton.textSize = 15f
        openButton.isAllCaps = false
        openButton.setTextColor(android.graphics.Color.WHITE)
        openButton.backgroundTintList =
            android.content.res.ColorStateList.valueOf(
                android.graphics.Color.rgb(22, 137, 255)
            )

        openButton.setOnClickListener {
            val intent = Intent(this, DestinationActivity::class.java)
            intent.putExtra("destination", destination)
            startActivity(intent)
        }

        val removeButton = Button(this)
        removeButton.text = "♥ Remove Favorite"
        removeButton.textSize = 15f
        removeButton.isAllCaps = false
        removeButton.setTextColor(android.graphics.Color.rgb(164, 59, 101))
        removeButton.backgroundTintList =
            android.content.res.ColorStateList.valueOf(
                android.graphics.Color.rgb(252, 225, 232)
            )

        removeButton.setOnClickListener {
            removeFavorite(destination)
        }

        card.addView(image)
        card.addView(title)
        card.addView(openButton)
        card.addView(removeButton)

        favoritesContainer.addView(card)
    }

    private fun removeFavorite(destination: String) {
        val preferences = getSharedPreferences(
            preferencesName,
            MODE_PRIVATE
        )

        val favorites = preferences.getStringSet(
            favoritesKey,
            emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        favorites.remove(destination)

        preferences.edit()
            .putStringSet(favoritesKey, favorites)
            .apply()

        loadFavorites()
    }

    private fun getDestinationImage(destination: String): String {
        return when {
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
    }
}
