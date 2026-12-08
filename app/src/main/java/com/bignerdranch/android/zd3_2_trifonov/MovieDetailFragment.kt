package com.bignerdranch.android.zd3_2_trifonov

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment

class MovieDetailFragment : Fragment() {

    companion object {
        fun newInstance(title: String, info: String, posterUrl: String): MovieDetailFragment {
            val fragment = MovieDetailFragment()
            val args = Bundle().apply {
                putString("TITLE", title)
                putString("INFO", info)
                putString("POSTER", posterUrl)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_movie_detail, container, false)

        val tvTitle = view.findViewById<TextView>(R.id.tvDetailTitle)
        val tvInfo = view.findViewById<TextView>(R.id.tvDetailInfo)
        val btnClose = view.findViewById<Button>(R.id.btnCloseDetail)
        val ivPoster = view.findViewById<ImageView>(R.id.ivDetailPoster)

        tvTitle.text = arguments?.getString("TITLE")
        tvInfo.text = arguments?.getString("INFO")

        btnClose.setOnClickListener {
            parentFragmentManager.beginTransaction().remove(this).commit()
        }

        return view
    }
}