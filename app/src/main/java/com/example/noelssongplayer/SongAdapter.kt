package com.example.noelssongplayer

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SongAdapter(
    private val songs: List<Song>,
    private val onPlay: (Int) -> Unit,
    private val onPause: (Int) -> Unit
) : RecyclerView.Adapter<SongAdapter.SongViewHolder>() {

    inner class SongViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView     = view.findViewById(R.id.tvTitle)
        val tvArtist: TextView    = view.findViewById(R.id.tvArtist)
        val tvUrl: TextView       = view.findViewById(R.id.tvUrl)
        val btnPlay: ImageButton  = view.findViewById(R.id.btnPlay)
        val btnPause: ImageButton = view.findViewById(R.id.btnPause)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_song, parent, false)
        return SongViewHolder(view)
    }

    override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
        val song = songs[position]
        holder.tvTitle.text  = song.title
        holder.tvArtist.text = song.artist
        holder.tvUrl.text    = song.url
        holder.btnPlay.setOnClickListener  { onPlay(position) }
        holder.btnPause.setOnClickListener { onPause(position) }
    }

    override fun getItemCount() = songs.size
}