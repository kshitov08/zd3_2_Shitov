package com.bignerdranch.android.zd3_2_shitov

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.bumptech.glide.Glide
import org.json.JSONObject

class MovieDetailsFragment : Fragment(R.layout.fragment_movie_details) {

    companion object {
        fun newInstance(imdbId: String, apiKey: String): MovieDetailsFragment {
            val fragment = MovieDetailsFragment()
            val bundle = Bundle()
            bundle.putString("imdbId", imdbId)
            bundle.putString("apiKey", apiKey)
            fragment.arguments = bundle
            return fragment
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivPoster = view.findViewById<ImageView>(R.id.frag_poster)
        val tvTitle = view.findViewById<TextView>(R.id.frag_title)
        val tvMeta = view.findViewById<TextView>(R.id.frag_meta)
        val tvPlot = view.findViewById<TextView>(R.id.frag_plot)
        val btnBack = view.findViewById<Button>(R.id.btn_back_channel)

        val imdbId = arguments?.getString("imdbId") ?: ""
        val apiKey = arguments?.getString("apiKey") ?: ""

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val baseUrl = "https://www." + "omdb" + "api.com/"
        val url = "$baseUrl?i=$imdbId&apikey=$apiKey"
        Volley.newRequestQueue(requireContext()).add(
            StringRequest(
                Request.Method.GET, url,
                { response ->
                    val json = JSONObject(response)
                    tvTitle.text = json.optString("Title", "Без названия")
                    tvMeta.text = "Год: ${json.optString("Year")} | Жанр: ${json.optString("Genre")} | IMDb: ${json.optString("imdbRating")}"
                    tvPlot.text = json.optString("Plot", "Описание недоступно")

                    Glide.with(this)
                        .load(json.optString("Poster"))
                        .placeholder(R.drawable.big_logo)
                        .into(ivPoster)
                },
                {
                    tvTitle.text = "Ошибка загрузки информации"
                }
            )
        )
    }
}