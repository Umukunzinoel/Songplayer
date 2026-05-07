package com.example.noelssongplayer

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.net.HttpURLConnection
import java.net.URL

class PlaylistActivity : AppCompatActivity() {
    private lateinit var tvNowPlaying: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var seekBar: SeekBar
    private lateinit var tvTime: TextView

    private val songs = mutableListOf<Song>()
    private lateinit var adapter: SongAdapter
    private var mediaPlayer: MediaPlayer? = null
    private var currentPos = -1
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_playlist)
        tvNowPlaying = findViewById(R.id.tvNowPlaying)
        recyclerView = findViewById(R.id.recyclerView)
        seekBar      = findViewById(R.id.seekBar)
        tvTime       = findViewById(R.id.tvTime)

        adapter = SongAdapter(songs, ::onPlay, ::onPause)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        fetchPlaylist()
        setupSeekBar()
    }

    private fun fetchPlaylist() {
        Thread {
            try {
                val url = URL("http://mad.mywork.gr/get_playlist.php?t=1546")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                val fetched = parseXML(conn.inputStream)
                runOnUiThread {
                    songs.addAll(fetched)
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }

    private fun parseXML(inputStream: java.io.InputStream): List<Song> {
        val list = mutableListOf<Song>()
        val factory = XmlPullParserFactory.newInstance()
        val parser  = factory.newPullParser()
        parser.setInput(inputStream, "utf-8")

        var title = ""; var artist = ""; var songUrl = ""; var duration = ""
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            val tag = parser.name
            if (event == XmlPullParser.START_TAG) {
                when (tag) {
                    "title"    -> title    = parser.nextText()
                    "artist"   -> artist   = parser.nextText()
                    "url"      -> songUrl  = parser.nextText()
                    "duration" -> duration = parser.nextText()
                }
            } else if (event == XmlPullParser.END_TAG && tag == "song") {
                list.add(Song(title, artist, songUrl, duration))
            }
            event = parser.next()
        }
        return list
    }
    private fun onPlay(position: Int) {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        currentPos = position

        mediaPlayer = MediaPlayer().apply {
            setDataSource(songs[position].url)
            prepareAsync()
            setOnPreparedListener { mp ->
                mp.start()
                seekBar.max = mp.duration
                updateSeekBar()
            }
            setOnCompletionListener {
                val next = (currentPos + 1) % songs.size
                onPlay(next)
            }
        }
        updateButtons(position, isPlaying = true)
        tvNowPlaying.text = "▶  ${songs[position].title} — ${songs[position].artist}"
    }

    private fun onPause(position: Int) {
        if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause()
        updateButtons(position, isPlaying = false)
        tvNowPlaying.text = "⏸  ${songs[position].title} — ${songs[position].artist}"
    }

    private fun updateButtons(pos: Int, isPlaying: Boolean) {
        val vh = recyclerView.findViewHolderForAdapterPosition(pos)
        if (vh is SongAdapter.SongViewHolder) {
            vh.btnPlay.visibility  = if (isPlaying) View.GONE    else View.VISIBLE
            vh.btnPause.visibility = if (isPlaying) View.VISIBLE else View.GONE
        }
    }

    private fun setupSeekBar() {
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser) mediaPlayer?.seekTo(progress)
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })
    }

    private fun updateSeekBar() {
        handler.postDelayed({
            val mp = mediaPlayer ?: return@postDelayed
            if (mp.isPlaying) {
                seekBar.progress = mp.currentPosition
                tvTime.text = "${formatTime(mp.currentPosition)}/${formatTime(mp.duration)}"
                updateSeekBar()
            }
        }, 500)
    }

    private fun formatTime(ms: Int): String {
        val s = ms / 1000
        return "%02d:%02d".format(s / 60, s % 60)
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
        handler.removeCallbacksAndMessages(null)
    }
}