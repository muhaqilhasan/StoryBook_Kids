package id.akaruuu.storybook_kids

import android.content.Context
import android.content.res.AssetFileDescriptor
import android.graphics.BitmapFactory
import android.graphics.Color
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import java.io.IOException
import java.util.Locale

class ReaderActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private var mediaPlayer: MediaPlayer? = null
    private var textToSpeech: TextToSpeech? = null
    private var isMusicPlaying = true
    private var isTTSEnabled = true
    private var currentStory: Story? = null

    // UI Elements
    private lateinit var btnMusic: ImageButton
    private lateinit var btnTTS: ImageButton
    private lateinit var viewPager: ViewPager2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reader)

        currentStory = intent.getParcelableExtra("EXTRA_STORY")
        if (currentStory == null) {
            finish()
            return
        }

        viewPager = findViewById(R.id.viewPager)
        val tvTitleHeader = findViewById<TextView>(R.id.tvTitleHeader)
        btnMusic = findViewById(R.id.btnMusic)
        btnTTS = findViewById(R.id.btnTTS)

        tvTitleHeader.text = currentStory?.title

        // 1. Setup ViewPager & Adapter
        val adapter = PageAdapter(this, currentStory!!.pages)
        viewPager.adapter = adapter

        // 2. Setup TextToSpeech
        textToSpeech = TextToSpeech(this, this)

        // 3. Setup Musik (Background Music)
        setupMusic(currentStory!!.audioFile)

        // 4. Listeners untuk Tombol
        btnMusic.setOnClickListener { toggleMusic() }
        btnTTS.setOnClickListener { toggleTTS() }

        // 5. Listener Halaman Berubah (Untuk Auto-Read)
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                if (isTTSEnabled) {
                    speakText(currentStory!!.pages[position].text)
                }
            }
        })
    }

    // --- LOGIKA MUSIK ---
    private fun setupMusic(filename: String) {
        try {
            val afd: AssetFileDescriptor = assets.openFd("audio/$filename")
            mediaPlayer = MediaPlayer()
            mediaPlayer?.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            mediaPlayer?.prepare()
            mediaPlayer?.isLooping = true // Musik berulang

            // UPDATE: Set volume musik ke 50% (0.5f) untuk kiri dan kanan
            // Agar suara TTS (yang default 1.0f) terdengar lebih jelas
            mediaPlayer?.setVolume(0.5f, 0.5f)

            mediaPlayer?.start() // Mulai mainkan
            updateMusicIcon()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Musik tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun toggleMusic() {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
            isMusicPlaying = false
        } else {
            mediaPlayer?.start()
            isMusicPlaying = true
        }
        updateMusicIcon()
    }

    private fun updateMusicIcon() {
        if (isMusicPlaying) {
            btnMusic.setImageResource(android.R.drawable.ic_lock_silent_mode_off)
            btnMusic.alpha = 1.0f
        } else {
            btnMusic.setImageResource(android.R.drawable.ic_lock_silent_mode)
            btnMusic.alpha = 0.5f
        }
    }

    // --- LOGIKA TEXT TO SPEECH ---
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            // Coba set Bahasa Indonesia, fallback ke Inggris
            val result = textToSpeech?.setLanguage(Locale("id", "ID"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                textToSpeech?.setLanguage(Locale.US)
                Log.e("TTS", "Bahasa Indonesia tidak didukung device ini")
            }
            // Baca halaman pertama saat load selesai
            if (isTTSEnabled) {
                speakText(currentStory!!.pages[viewPager.currentItem].text)
            }
        } else {
            Log.e("TTS", "Inisialisasi Gagal")
        }
    }

    private fun speakText(text: String) {
        textToSpeech?.stop() // Stop suara sebelumnya
        // Gunakan QUEUE_FLUSH agar langsung membaca teks baru
        textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    private fun toggleTTS() {
        isTTSEnabled = !isTTSEnabled
        if (!isTTSEnabled) {
            textToSpeech?.stop()
            btnTTS.alpha = 0.5f
        } else {
            // Baca ulang halaman aktif
            speakText(currentStory!!.pages[viewPager.currentItem].text)
            btnTTS.alpha = 1.0f
        }
    }

    // --- LIFECYCLE MANAGEMENT ---
    override fun onDestroy() {
        // Hentikan dan hapus resource agar tidak membebani memori
        if (textToSpeech != null) {
            textToSpeech?.stop()
            textToSpeech?.shutdown()
        }
        if (mediaPlayer != null) {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        super.onDestroy()
    }

    override fun onPause() {
        super.onPause()
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
        }
        textToSpeech?.stop()
    }

    override fun onResume() {
        super.onResume()
        if (isMusicPlaying && mediaPlayer != null) {
            mediaPlayer?.start()
        }
    }
}

// --- ADAPTER HALAMAN ---
class PageAdapter(
    private val context: Context,
    private val pages: List<Page>
) : RecyclerView.Adapter<PageAdapter.PageViewHolder>() {

    class PageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val container: LinearLayout = view.findViewById(R.id.pageContainer)
        val tvText: TextView = view.findViewById(R.id.tvPageText)
        val imgPage: ImageView = view.findViewById(R.id.imgPage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_page, parent, false)
        return PageViewHolder(view)
    }

    override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
        val page = pages[position]
        holder.tvText.text = page.text

        // Load Gambar Halaman dari Assets
        try {
            val ims = context.assets.open("images/${page.imageFile}")
            val d = BitmapFactory.decodeStream(ims)
            holder.imgPage.setImageBitmap(d)
            ims.close()
        } catch (e: Exception) {
            // Jika gagal, set gambar kosong atau default
            holder.imgPage.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        try {
            holder.container.setBackgroundColor(Color.parseColor(page.bgColor))
        } catch (e: Exception) {
            holder.container.setBackgroundColor(Color.WHITE)
        }
    }

    override fun getItemCount() = pages.size
}