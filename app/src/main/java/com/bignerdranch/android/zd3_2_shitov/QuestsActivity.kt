package com.bignerdranch.android.zd3_2_shitov

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class QuestsActivity : FragmentActivity() {

    private val omdbApiKey = "d1b9943e"

    private val currentList = ArrayList<Quests>()
    private val allChannelMovies = ArrayList<Quests>()
    private lateinit var adapter: QuestRecycler
    private lateinit var tvTitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quests)

        tvTitle = findViewById(R.id.texts)
        val rec: RecyclerView = findViewById(R.id.recyclers)
        val etSearch: EditText = findViewById(R.id.et_search_movie)

        rec.layoutManager = GridLayoutManager(this, 3)
        adapter = QuestRecycler(this, currentList) { selectedMovie ->
            val fragment = MovieDetailsFragment.newInstance(selectedMovie.imdbId, omdbApiKey)
            supportFragmentManager.beginTransaction()
                .replace(R.id.details_container, fragment)
                .addToBackStack(null)
                .commit()
        }
        rec.adapter = adapter

        findViewById<Button>(R.id.btn_genre_action).setOnClickListener {
            loadGenreChannel("Боевики", "Action")
        }
        findViewById<Button>(R.id.btn_genre_comedy).setOnClickListener {
            loadGenreChannel("Комедии", "Comedy")
        }
        findViewById<Button>(R.id.btn_genre_scifi).setOnClickListener {
            loadGenreChannel("Фантастика", "Space")
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim().lowercase()
                currentList.clear()
                if (query.isEmpty()) {
                    currentList.addAll(allChannelMovies)
                } else {
                    currentList.addAll(allChannelMovies.filter {
                        it.title.lowercase().contains(query)
                    })
                }
                adapter.notifyDataSetChanged()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        loadGenreChannel("Боевики", "Action")
    }

    private fun loadGenreChannel(channelTitle: String, apiQuery: String) {
        tvTitle.text = channelTitle
        val baseUrl = "https://www." + "omdb" + "api.com/"
        val url = "$baseUrl?s=$apiQuery&type=movie&apikey=$omdbApiKey"

        Volley.newRequestQueue(this).add(
            StringRequest(
                Request.Method.GET, url,
                { response ->
                    val json = JSONObject(response)
                    if (json.optString("Response") == "True") {
                        val searchArray = json.getJSONArray("Search")
                        allChannelMovies.clear()
                        for (i in 0 until searchArray.length()) {
                            val item = searchArray.getJSONObject(i)
                            allChannelMovies.add(
                                Quests(
                                    imdbId = item.optString("imdbID"),
                                    imageUrl = item.optString("Poster"),
                                    title = item.optString("Title"),
                                    text = "Год выпуска: ${item.optString("Year")}\nНажмите Details для описания"
                                )
                            )
                        }
                        currentList.clear()
                        currentList.addAll(allChannelMovies)
                        adapter.notifyDataSetChanged()
                    } else {
                        Toast.makeText(this, "OmdbAPI: ${json.optString("Error")}", Toast.LENGTH_SHORT).show()
                    }
                },
                {
                    Toast.makeText(this, "Ошибка сети", Toast.LENGTH_SHORT).show()
                }
            )
        )
    }
}