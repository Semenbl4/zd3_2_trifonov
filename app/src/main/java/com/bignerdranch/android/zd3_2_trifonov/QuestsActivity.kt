package com.bignerdranch.android.zd3_2_trifonov

import android.app.Activity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.URL

data class Quests(val image: Int, val title: String, val text: String, val imageUrl: String = "")

class QuestsActivity : FragmentActivity(), QuestRecycler.OnItemClickListener {
    private lateinit var rec: RecyclerView
    private lateinit var adapter: QuestRecycler
    private var baseList = ArrayList<Quests>()
    private val apiKey = "6f8cf622"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quests)

        rec = findViewById(R.id.recyclers)
        rec.layoutManager = GridLayoutManager(this, 3)
        loadLocalQuests()

        adapter = QuestRecycler(this, baseList, this)
        rec.adapter = adapter

        val etSearch = findViewById<EditText>(R.id.etSearch)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filter(s.toString())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        findViewById<Button>(R.id.btnAll).setOnClickListener { loadLocalQuests(); adapter.updateList(baseList) }
        findViewById<Button>(R.id.btnAction).setOnClickListener { loadGenreFromApi("Batman") }
        findViewById<Button>(R.id.btnComedy).setOnClickListener { loadGenreFromApi("Comedy") }
    }

    private fun loadLocalQuests() {
        baseList.clear()
        for (i in 1..6) {
            baseList.add(Quests(R.drawable.kazan, "Welcome to Kazan", "Now you must go to Kazan Expo and find next key. And there are many more interesting information."))
        }
    }

    private fun loadGenreFromApi(query: String) {
        CoroutineScope(Dispatchers.Main).launch {
            val movies = fetchMovies(query)
            if (movies.isNotEmpty()) {
                baseList.clear()
                baseList.addAll(movies)
                adapter.updateList(baseList)
            }
        }
    }

    private suspend fun fetchMovies(query: String): List<Quests> = withContext(Dispatchers.IO) {
        val list = mutableListOf<Quests>()
        try {
            val response = URL("https://omdbapi.com").readText()
            val json = JSONObject(response)
            if (json.has("Search")) {
                val array = json.getJSONArray("Search")
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    list.add(Quests(
                        image = R.drawable.kazan,
                        title = item.getString("Title"),
                        text = "Год выпуска: ${item.getString("Year")}. Тип: ${item.getString("Type")}",
                        imageUrl = item.getString("Poster")
                    ))
                }
            }
        } catch (e: Exception) { e.printStackTrace() }
        return@withContext list
    }

    private fun filter(text: String) {
        val filteredList = ArrayList<Quests>()
        for (item in baseList) {
            if (item.title.lowercase().contains(text.lowercase())) {
                filteredList.add(item)
            }
        }
        adapter.updateList(filteredList)
    }

    /*override fun onItemClick(quest: Quests) {
        val fragment = MovieDetailFragment.newInstance(quest.title, quest.text, quest.imageUrl)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }*/
}