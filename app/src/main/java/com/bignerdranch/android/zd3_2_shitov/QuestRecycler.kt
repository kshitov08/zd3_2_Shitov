package com.bignerdranch.android.zd3_2_shitov

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class QuestRecycler(
    val context: Context,
    val list: ArrayList<Quests>,
    val onDetailsClick: (Quests) -> Unit
) : RecyclerView.Adapter<QuestRecycler.MyVH>() {

    class MyVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.image_quests)
        val title: TextView = itemView.findViewById(R.id.title_quests)
        val descr: TextView = itemView.findViewById(R.id.descr)
        val btDetails: TextView = itemView.findViewById(R.id.bt_details)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyVH {
        val root = LayoutInflater.from(context).inflate(R.layout.quests_adapter, parent, false)
        return MyVH(root)
    }

    override fun onBindViewHolder(holder: MyVH, position: Int) {
        val item = list[position]
        holder.title.text = item.title
        holder.descr.text = item.text

        Glide.with(context)
            .load(item.imageUrl)
            .placeholder(R.drawable.big_logo)
            .into(holder.imageView)

        holder.btDetails.setOnClickListener {
            onDetailsClick(item)
        }
        holder.itemView.setOnClickListener {
            onDetailsClick(item)
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }
}