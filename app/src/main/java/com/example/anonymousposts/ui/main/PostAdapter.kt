package com.example.anonymousposts.ui.main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.anonymousposts.R
import com.example.anonymousposts.data.model.Post
import java.text.SimpleDateFormat
import java.util.*

class PostAdapter(
    private val onReportClick: (Post) -> Unit
) : ListAdapter<Post, PostAdapter.PostViewHolder>(PostDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = getItem(position)
        holder.bind(post)
    }

    inner class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvContent: TextView = itemView.findViewById(R.id.tvContent)
        private val tvTimestamp: TextView = itemView.findViewById(R.id.tvTimestamp)
        private val tvViews: TextView = itemView.findViewById(R.id.tvViews)
        private val btnReport: Button = itemView.findViewById(R.id.btnReport)

        fun bind(post: Post) {
            tvContent.text = post.content
            tvTimestamp.text = formatTimestamp(post.timestamp)
            tvViews.text = "👁 ${post.views} vues"

            btnReport.setOnClickListener {
                onReportClick(post)
            }
        }

        private fun formatTimestamp(timestamp: String): String {
            return try {
                val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
                sdf.timeZone = TimeZone.getTimeZone("UTC")
                val date = sdf.parse(timestamp)

                if (date != null) {
                    val now = System.currentTimeMillis()
                    val diff = now - date.time

                    val seconds = diff / 1000
                    val minutes = seconds / 60
                    val hours = minutes / 60
                    val days = hours / 24

                    when {
                        seconds < 60 -> "À l'instant"
                        minutes < 60 -> "Il y a ${minutes}m"
                        hours < 24 -> "Il y a ${hours}h"
                        days < 7 -> "Il y a ${days}j"
                        else -> {
                            val displayFormat = SimpleDateFormat("dd MMM", Locale.FRENCH)
                            displayFormat.format(date)
                        }
                    }
                } else {
                    "Date inconnue"
                }
            } catch (e: Exception) {
                "Date inconnue"
            }
        }
    }

    class PostDiffCallback : DiffUtil.ItemCallback<Post>() {
        override fun areItemsTheSame(oldItem: Post, newItem: Post): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Post, newItem: Post): Boolean {
            return oldItem == newItem
        }
    }
}