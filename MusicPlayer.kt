package com.example.musicplayer


import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity


class MainActivity : AppCompatActivity() {


   private val tracks = listOf(
       "Morning Melody" to R.raw.morning,
       "Evening Waltz" to R.raw.evening,
       "Night Drive" to R.raw.night
   )
   private var player: MediaPlayer? = null
   private var index = 0
   private var resumePlayback = false


   private lateinit var audio: AudioManager
   private lateinit var seekBar: SeekBar
   private lateinit var volumeBar: SeekBar


   private val handler = Handler(Looper.getMainLooper())
   private val ticker = object : Runnable {
       override fun run() {
           updateProgress()
           handler.postDelayed(this, 500)
       }
   }


   override fun onCreate(savedInstanceState: Bundle?) {
       super.onCreate(savedInstanceState)
       setContentView(R.layout.activity_main)
       log("onCreate")


       audio = getSystemService(AUDIO_SERVICE) as AudioManager
       volumeControlStream = AudioManager.STREAM_MUSIC
       seekBar = findViewById(R.id.seekBar)
       volumeBar = findViewById(R.id.volumeBar)


       load(savedInstanceState?.getInt("index") ?: 0)
       player?.seekTo(savedInstanceState?.getInt("position") ?: 0)
       resumePlayback = savedInstanceState?.getBoolean("playing") ?: false


       onClick(R.id.btnPlay) { player?.start() }
       onClick(R.id.btnPause) { pause() }
       onClick(R.id.btnStop) { stop() }
       onClick(R.id.btnForward) { skip(10_000) }
       onClick(R.id.btnRewind) { skip(-10_000) }
       onClick(R.id.btnNext) { load(index + 1, true) }
       onClick(R.id.btnPrevious) { load(index - 1, true) }
       onClick(R.id.btnVolumeUp) { changeVolume(AudioManager.ADJUST_RAISE) }
       onClick(R.id.btnVolumeDown) { changeVolume(AudioManager.ADJUST_LOWER) }


       seekBar.setOnSeekBarChangeListener(onUserChange { player?.seekTo(it) })
       volumeBar.max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
       volumeBar.setOnSeekBarChangeListener(onUserChange {
           audio.setStreamVolume(AudioManager.STREAM_MUSIC, it, 0)
       })
   }


   private fun load(newIndex: Int, play: Boolean = false) {
       player?.release()
       index = (newIndex + tracks.size) % tracks.size
       val (title, resId) = tracks[index]
       player = MediaPlayer.create(this, resId).apply {
           setOnCompletionListener { load(index + 1, true) }
           if (play) start()
       }
       val duration = player?.duration ?: 0
       seekBar.max = duration
       findViewById<TextView>(R.id.txtTitle).text = title
       findViewById<TextView>(R.id.txtDuration).text = format(duration)
       updateProgress()
   }


   private fun pause() {
       player?.let { if (it.isPlaying) it.pause() }
   }


   private fun stop() {
       player?.apply {
           stop()
           prepare()
           seekTo(0)
       }
       updateProgress()
   }


   private fun skip(millis: Int) {
       player?.let { it.seekTo((it.currentPosition + millis).coerceIn(0, it.duration)) }
       updateProgress()
   }


   private fun changeVolume(direction: Int) {
       audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, 0)
       updateProgress()
   }


   private fun updateProgress() {
       val position = player?.currentPosition ?: 0
       seekBar.progress = position
       volumeBar.progress = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
       findViewById<TextView>(R.id.txtCurrent).text = format(position)
   }


   private fun format(millis: Int) = "%d:%02d".format(millis / 60000, millis / 1000 % 60)


   private fun onClick(id: Int, action: () -> Unit) {
       findViewById<Button>(id).setOnClickListener { action() }
   }


   private fun onUserChange(action: (Int) -> Unit) = object : SeekBar.OnSeekBarChangeListener {
       override fun onProgressChanged(bar: SeekBar, value: Int, fromUser: Boolean) {
           if (fromUser) action(value)
       }
       override fun onStartTrackingTouch(bar: SeekBar) {}
       override fun onStopTrackingTouch(bar: SeekBar) {}
   }


   private fun log(event: String) {
       Log.d("Lifecycle", event)
       findViewById<TextView>(R.id.txtLifecycle).append("$event  ")
   }


   override fun onStart() {
       super.onStart()
       log("onStart")
   }


   override fun onResume() {
       super.onResume()
       log("onResume")
       if (resumePlayback) player?.start()
       handler.post(ticker)
   }


   override fun onPause() {
       super.onPause()
       log("onPause")
       resumePlayback = player?.isPlaying == true
       pause()
       handler.removeCallbacks(ticker)
   }


   override fun onStop() {
       super.onStop()
       log("onStop")
   }


   override fun onRestart() {
       super.onRestart()
       log("onRestart")
   }


   override fun onSaveInstanceState(outState: Bundle) {
       super.onSaveInstanceState(outState)
       outState.putInt("index", index)
       outState.putInt("position", player?.currentPosition ?: 0)
       outState.putBoolean("playing", resumePlayback)
   }


   override fun onDestroy() {
       log("onDestroy")
       player?.release()
       player = null
       super.onDestroy()
   }
}
