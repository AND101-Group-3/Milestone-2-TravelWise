
package com.example.travelwise

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SearchView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class MainActivity : AppCompatActivity() {

    private lateinit var searchView: SearchView
    private lateinit var statusText: TextView
    private lateinit var resultsContainer: LinearLayout
    private lateinit var popularRecyclerView: RecyclerView

    private val destinations = listOf(
        Destination(
            "Paris",
            "France",
            "https://images.unsplash.com/photo-1502602898657-3e91760cbb34"
        ),
        Destination(
            "Tokyo",
            "Japan",
            "https://images.unsplash.com/photo-1540959733332-eab4deabeeaf"
        ),
        Destination(
            "Rome",
            "Italy",
            "https://images.unsplash.com/photo-1552832230-c0197dd311b5"
        ),
        Destination(
            "Dubai",
            "UAE",
            "https://images.unsplash.com/photo-1512453979798-5ea266f8880c"
        ),
        Destination(
            "London",
            "United Kingdom",
            "https://images.unsplash.com/photo-1513635269975-59663e0ac1ad"
        ),
        Destination(
            "Mexico City",
            "Mexico",
            "https://images.unsplash.com/photo-1518105779142-d975f22f1b0a"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        searchView = findViewById(R.id.searchView)
        statusText = findViewById(R.id.statusText)
        resultsContainer = findViewById(R.id.resultsContainer)
        popularRecyclerView = findViewById(R.id.popularRecyclerView)

        setupRecyclerView()
        setupSearch()
        setupNavigation()
    }

    private fun setupRecyclerView() {
        popularRecyclerView.layoutManager =
            LinearLayoutManager(this)

        popularRecyclerView.adapter =
            DestinationAdapter(destinations) { destination ->

                openDestination(
                    "${destination.name}, ${destination.country}"
                )
            }
    }

    private fun setupSearch() {
        searchView.setOnQueryTextListener(
            object : SearchView.OnQueryTextListener {

                override fun onQueryTextSubmit(query: String): Boolean {
                    searchDestinations(query.trim())
                    searchView.clearFocus()
                    return true
                }

                override fun onQueryTextChange(newText: String): Boolean {
                    return false
                }
            }
        )
    }

    private fun searchDestinations(query: String) {
        if (query.isBlank()) {
            Toast.makeText(
                this,
                "Enter a destination to search",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        statusText.visibility = View.VISIBLE
        statusText.text = "Searching destinations..."
        resultsContainer.removeAllViews()

        Thread {
            try {
                val encodedQuery =
                    URLEncoder.encode(query, "UTF-8")

                val apiUrl =
                    "https://en.wikivoyage.org/w/api.php" +
                            "?action=query" +
                            "&list=search" +
                            "&srsearch=$encodedQuery" +
                            "&srnamespace=0" +
                            "&srlimit=10" +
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

                val searchResults = json
                    .getJSONObject("query")
                    .getJSONArray("search")

                runOnUiThread {
                    resultsContainer.removeAllViews()

                    if (searchResults.length() == 0) {
                        statusText.text = "No destinations found."
                        return@runOnUiThread
                    }

                    statusText.text = "Search Results"

                    for (i in 0 until searchResults.length()) {
                        val item = searchResults.getJSONObject(i)
                        val title = item.getString("title")

                        val resultButton = Button(this).apply {
                            text = "🌍  $title"
                            textSize = 16f
                            isAllCaps = false
                            setTextColor(android.graphics.Color.WHITE)

                            setBackgroundColor(
                                android.graphics.Color.rgb(
                                    22,
                                    137,
                                    255
                                )
                            )
                        }

                        resultButton.setOnClickListener {
                            openDestination(title)
                        }

                        resultsContainer.addView(resultButton)
                    }
                }

            } catch (e: Exception) {
                runOnUiThread {
                    statusText.text =
                        "Search failed. Check your internet connection."

                    Toast.makeText(
                        this,
                        "Unable to search destinations",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }.start()
    }

    private fun setupNavigation() {
        findViewById<Button>(R.id.homeNav).setOnClickListener {
            // Already on Home
        }

        findViewById<Button>(R.id.favoritesNav).setOnClickListener {
            startActivity(
                Intent(this, FavoritesActivity::class.java)
            )
        }

        findViewById<Button>(R.id.profileNav).setOnClickListener {
            startActivity(
                Intent(this, ProfileActivity::class.java)
            )
        }
    }

    private fun openDestination(destination: String) {
        val intent = Intent(
            this,
            DestinationActivity::class.java
        )

        intent.putExtra("destination", destination)
        startActivity(intent)
    }
}
