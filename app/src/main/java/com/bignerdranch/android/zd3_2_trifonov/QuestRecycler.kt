package com.bignerdranch.android.zd3_2_trifonov

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class QuestRecycler(
    val context: Context,
    var list: ArrayList<Quests>,
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<QuestRecycler.MyVH>() {

    interface OnItemClickListener {
        fun onItemClick(quest: Quests)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyVH {
        val root = LayoutInflater.from(context).inflate(R.layout.quests_adapter, parent, false)
        return MyVH(root)
    }

    class MyVH(val cardView: View) : RecyclerView.ViewHolder(cardView) {
        val imageView: ImageView = cardView.findViewById(R.id.image_quests)
        val title: TextView = cardView.findViewById(R.id.title_quests)
        val descr: TextView = cardView.findViewById(R.id.descr)
    }

    override fun onBindViewHolder(holder: QuestRecycler.MyVH, position: Int) {
        val currentItem = list[position]
        holder.title.text = currentItem.title
        holder.descr.text = currentItem.text
        holder.imageView.setImageResource(R.drawable.biglogo)

        if (currentItem.imageUrl.isNotEmpty() && currentItem.imageUrl.startsWith("http")) {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                val bitmap = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    try {
                        val url = java.net.URL(currentItem.imageUrl)
                        android.graphics.BitmapFactory.decodeStream(url.openConnection().getInputStream())
                    } catch (e: Exception) {
                        null
                    }
                }
                if (bitmap != null) {
                    holder.imageView.setImageBitmap(bitmap)
                }
            }
        }
        holder.cardView.setOnClickListener {
            listener.onItemClick(currentItem)
        }
    }

    override fun getItemCount(): Int = list.size

    fun updateList(newList: ArrayList<Quests>) {
        list = newList
        notifyDataSetChanged()
    }
}